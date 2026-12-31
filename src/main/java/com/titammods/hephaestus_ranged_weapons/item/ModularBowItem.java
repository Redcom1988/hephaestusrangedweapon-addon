package com.titammods.hephaestus_ranged_weapons.item;

import com.titammods.hephaestus_ranged_weapons.entity.ThrownTool;
import com.titammods.hephaestus_ranged_weapons.ranged.QuiverStorage;
import com.titammods.hephaestus_ranged_weapons.ranged.RangedUpgrades;
import com.titammods.hephaestus_tools.effect.WearCause;
import com.titammods.hephaestus_tools.tools.helper.ToolDurability;
import com.titammods.hephaestus_tools.tools.item.ModifiableItem;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.Level;

import java.util.List;

public abstract class ModularBowItem extends ModularRangedItem {

    protected ModularBowItem(Properties properties) {
        super(properties);
    }

    protected abstract float minDrawSpeed();

    protected abstract float damageFactor();

    protected abstract float velocity();

    /** Only the longbow supports the Ballista modifier. */
    protected boolean supportsBallista() {
        return false;
    }

    public static float drawSpeed(ItemStack stack) {
        if (!ToolStack.isInitialized(stack)) return 1f;
        return Math.max(0.25f, ToolStack.getProperties(stack).getAttackSpeed());
    }

    public static float powerForTime(int ticks) {
        float power = ticks / 20.0f;
        power = (power * power + power * 2.0f) / 3.0f;
        return Math.min(power, 1.0f);
    }

    public static boolean isBallistaTool(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ModifiableItem)) return false;
        if (stack.getItem() instanceof ModularRangedItem || stack.getItem() instanceof ModularJavelinItem) return false;
        return ToolStack.isUsable(stack);
    }

    private boolean ballistaActive(ItemStack stack, Player player) {
        if (!supportsBallista() || RangedUpgrades.level(stack, RangedUpgrades.BALLISTA) <= 0) return false;
        return !ballistaTool(player, player.getUsedItemHand()).isEmpty();
    }

    private static ItemStack ballistaTool(Player player, InteractionHand bowHand) {
        InteractionHand other = bowHand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack stack = player.getItemInHand(other);
        return isBallistaTool(stack) ? stack : ItemStack.EMPTY;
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
        boolean ballista = supportsBallista() && RangedUpgrades.level(stack, RangedUpgrades.BALLISTA) > 0
                && !ballistaTool(player, hand).isEmpty();
        if (!ballista && !QuiverStorage.hasAmmo(player, stack, player.hasInfiniteMaterials())) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof Player player) || !ToolStack.isUsable(stack)) return;
        boolean creative = player.hasInfiniteMaterials();

        int held = getUseDuration(stack, player) - remainingTime;
        int scaled = Math.round(held * Math.max(minDrawSpeed(), drawSpeed(stack)));
        float power = powerForTime(scaled);
        if (power < 0.1f) return;

        ItemStack otherTool = supportsBallista() && RangedUpgrades.level(stack, RangedUpgrades.BALLISTA) > 0
                ? ballistaTool(player, player.getUsedItemHand()) : ItemStack.EMPTY;
        if (!otherTool.isEmpty()) {
            if (level instanceof ServerLevel serverLevel) fireBallista(serverLevel, player, stack, otherTool, power, creative);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW,
                    SoundSource.PLAYERS, 1.0f, 1.0f);
            player.awardStat(Stats.ITEM_USED.get(this));
            return;
        }

        int arrows = RangedUpgrades.level(stack, RangedUpgrades.MULTISHOT) > 0 ? 3 : 1;
        List<QuiverStorage.AmmoShot> ammo = QuiverStorage.takeAmmo(player, stack, arrows, creative);
        if (ammo.isEmpty()) return;
        if (level instanceof ServerLevel serverLevel) {
            float start = arrows > 1 ? -10.0f : 0.0f;
            for (int i = 0; i < ammo.size(); i++) {
                float uncertainty = ammo.size() > 1 ? 2.0f : 1.0f;
                shootArrow(serverLevel, player, stack, ammo.get(i).stack(), power, start + i * (arrows > 1 ? 10.0f : 0.0f), uncertainty);
            }
            ToolDurability.hurt(stack, 1, serverLevel, player, WearCause.USE);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS, 1.0f, 1.0f / (level.getRandom().nextFloat() * 0.4f + 1.2f) + power * 0.5f);
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    public static void fireBallista(ServerLevel level, Player player, ItemStack bow, ItemStack tool, float power, boolean creative) {
        float weaponDamage = Math.max(0f, ToolStack.getAttackDamage(tool)) * ToolStack.efficiency(tool);
        float damage = (1.0f + weaponDamage) * (0.6f + 0.4f * power);
        ItemStack shot = tool.copyWithCount(1);
        if (!creative) {
            if (ToolStack.isInitialized(tool)) ToolDurability.hurt(tool, 3, level, player, WearCause.ATTACK);
            shot = tool.copyWithCount(1);
            tool.shrink(1);
        }
        ThrownTool thrown = new ThrownTool(level, player, shot, damage, !creative, bow);
        thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 3.0f * power, 1.0f);
        level.addFreshEntity(thrown);
    }

    private void shootArrow(ServerLevel level, Player player, ItemStack weapon, ItemStack projectile,
                            float power, float angleOffset, float uncertainty) {
        AbstractArrow arrow = RangedAmmo.arrowItem(projectile).createArrow(level, projectile, player, weapon);
        float weaponDamage = Math.max(0f, ToolStack.getAttackDamage(weapon)) * ToolStack.efficiency(weapon);
        float arrowBonus = RangedAmmo.arrowBonus(projectile);
        float powerBonus = 0.5f * RangedUpgrades.level(weapon, RangedUpgrades.POWER);
        arrow.setBaseDamage(2.0 + damageFactor() * weaponDamage + arrowBonus + powerBonus);
        arrow.setCritArrow(power >= 1.0f);
        if (RangedUpgrades.flameLevel(weapon) > 0) arrow.setRemainingFireTicks(1000);
        arrow.shootFromRotation(player, player.getXRot(), player.getYRot() + angleOffset, 0.0f,
                velocity() * power, uncertainty);
        level.addFreshEntity(arrow);
    }
}
