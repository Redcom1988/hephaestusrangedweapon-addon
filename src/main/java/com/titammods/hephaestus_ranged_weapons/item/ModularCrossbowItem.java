package com.titammods.hephaestus_ranged_weapons.item;

import com.titammods.hephaestus_ranged_weapons.ranged.QuiverStorage;
import com.titammods.hephaestus_ranged_weapons.ranged.RangedUpgrades;
import com.titammods.hephaestus_tools.effect.WearCause;
import com.titammods.hephaestus_tools.tools.helper.ToolDurability;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class ModularCrossbowItem extends ModularRangedItem {

    public static final int BASE_CHARGE_TICKS = 25;

    public ModularCrossbowItem(Properties properties) {
        super(properties);
    }

    public static int chargeTicks(ItemStack stack) {
        float speed = 1f;
        if (ToolStack.isInitialized(stack)) speed = Math.max(0.25f, ToolStack.getProperties(stack).getAttackSpeed());
        return Math.max(5, Math.round(BASE_CHARGE_TICKS / speed));
    }

    public static boolean isCharged(ItemStack stack) {
        ChargedProjectiles charged = stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        return !charged.isEmpty();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!ToolStack.isUsable(stack)) return InteractionResultHolder.fail(stack);
        if (player.isCrouching() && QuiverStorage.hasQuiver(stack)) {
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                com.titammods.hephaestus_ranged_weapons.ranged.QuiverMenu.open(serverPlayer, stack);
            }
            return InteractionResultHolder.success(stack);
        }
        if (isCharged(stack)) {
            if (level instanceof ServerLevel serverLevel) fire(serverLevel, player, hand, stack);
            return InteractionResultHolder.consume(stack);
        }
        if (!QuiverStorage.hasAmmo(player, stack, player.hasInfiniteMaterials())) return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);
        if (!level.isClientSide) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CROSSBOW_LOADING_START,
                    SoundSource.PLAYERS, 0.75f, 1.0f);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.CROSSBOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (level.isClientSide || isCharged(stack)) return;
        int held = getUseDuration(stack, entity) - remaining;
        int total = chargeTicks(stack);
        if (held == Math.max(1, total / 2)) {
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.CROSSBOW_LOADING_MIDDLE,
                    SoundSource.PLAYERS, 0.75f, 1.0f);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof Player player) || !ToolStack.isUsable(stack) || isCharged(stack)) return;
        int held = getUseDuration(stack, entity) - remainingTime;
        if (held < chargeTicks(stack)) return;

        int count = RangedUpgrades.level(stack, RangedUpgrades.MULTISHOT) > 0 ? 3 : 1;
        List<QuiverStorage.AmmoShot> shots = QuiverStorage.takeAmmo(player, stack, count, player.hasInfiniteMaterials());
        if (shots.isEmpty()) return;
        List<ItemStack> loaded = new ArrayList<>();
        for (QuiverStorage.AmmoShot shot : shots) loaded.add(shot.stack());
        stack.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(loaded));
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CROSSBOW_LOADING_END,
                SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    private static void fire(ServerLevel level, Player player, InteractionHand hand, ItemStack weapon) {
        ChargedProjectiles charged = weapon.get(DataComponents.CHARGED_PROJECTILES);
        weapon.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        if (charged == null || charged.isEmpty()) return;

        List<ItemStack> projectiles = charged.getItems();
        float weaponDamage = Math.max(0f, ToolStack.getAttackDamage(weapon)) * ToolStack.efficiency(weapon);
        float powerBonus = 0.5f * RangedUpgrades.level(weapon, RangedUpgrades.POWER);
        boolean flame = RangedUpgrades.flameLevel(weapon) > 0;
        float step = projectiles.size() > 1 ? 10.0f : 0.0f;
        float angle = -step * (projectiles.size() - 1) / 2.0f;

        for (int i = 0; i < projectiles.size(); i++) {
            ItemStack projectile = projectiles.get(i);
            AbstractArrow arrow = RangedAmmo.arrowItem(projectile).createArrow(level, projectile, player, weapon);
            arrow.setBaseDamage(2.0 + 0.75f * weaponDamage + RangedAmmo.arrowBonus(projectile) + powerBonus);
            arrow.setCritArrow(true);
            arrow.setSoundEvent(SoundEvents.CROSSBOW_HIT);
            if (flame) arrow.setRemainingFireTicks(1000);
            aimAndShoot(arrow, player, angle);
            level.addFreshEntity(arrow);
            angle += step;
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CROSSBOW_SHOOT,
                SoundSource.PLAYERS, 1.0f, 1.0f / (player.getRandom().nextFloat() * 0.5f + 1.8f) + 0.53f);
        ToolDurability.hurt(weapon, projectiles.size(), level, player, WearCause.USE);
        CriteriaTriggers.SHOT_CROSSBOW.trigger((ServerPlayer) player, weapon);
        player.awardStat(Stats.ITEM_USED.get(weapon.getItem()));
    }

    private static void aimAndShoot(AbstractArrow arrow, Player player, float angleDegrees) {
        Vec3 up = player.getUpVector(1.0f);
        Quaternionf rotation = new Quaternionf().setAngleAxis(angleDegrees * (float) (Math.PI / 180.0), up.x, up.y, up.z);
        Vector3f direction = player.getViewVector(1.0f).toVector3f().rotate(rotation);
        arrow.shoot(direction.x(), direction.y(), direction.z(), 3.15f, 1.0f);
    }
}
