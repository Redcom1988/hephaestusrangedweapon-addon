package com.titammods.hephaestus_ranged_weapons.item;

import com.titammods.hephaestus_ranged_weapons.entity.ThrownTool;
import com.titammods.hephaestus_ranged_weapons.ranged.RangedUpgrades;
import com.titammods.hephaestus_tools.effect.WearCause;
import com.titammods.hephaestus_tools.tools.helper.ToolDurability;
import com.titammods.hephaestus_tools.tools.item.ModifiableSwordItem;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** A hybrid melee and thrown weapon. Left click to stab, hold right click to throw. */
public class ModularJavelinItem extends ModifiableSwordItem {

    public ModularJavelinItem(Properties properties) {
        super(properties);
    }

    @Override
    public float getAttackDamageBonus() {
        return 3.0f;
    }

    @Override
    public float getBaseAttackSpeed() {
        return 1.1f;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!ToolStack.isUsable(stack)) return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof Player player) || !ToolStack.isUsable(stack)) return;
        int held = getUseDuration(stack, player) - remainingTime;
        float quickDraw = 1.0f + 0.25f * RangedUpgrades.level(stack, RangedUpgrades.QUICK_DRAW);
        int scaled = Math.round(held * quickDraw);
        if (scaled < 10) return;

        float charge = 0.5f + 0.5f * Math.min(1.0f, (scaled - 10) / 10.0f);
        float efficiency = ToolStack.efficiency(stack);
        float attackDamage = Math.max(0f, ToolStack.getAttackDamage(stack)) * efficiency;
        float damage = 4.0f + 0.75f * attackDamage + 0.5f * RangedUpgrades.level(stack, RangedUpgrades.POWER);

        if (level instanceof ServerLevel serverLevel) {
            boolean creative = player.hasInfiniteMaterials();
            if (!creative) ToolDurability.hurt(stack, 1, serverLevel, player, WearCause.USE);
            ItemStack shot = stack.copyWithCount(1);
            ThrownTool thrown = new ThrownTool(serverLevel, player, shot, damage, !creative, shot);
            if (RangedUpgrades.flameLevel(stack) > 0) thrown.setRemainingFireTicks(1000);
            thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 2.6f * charge, 1.0f);
            serverLevel.addFreshEntity(thrown);
            if (!creative) stack.shrink(1);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW,
                SoundSource.PLAYERS, 1.0f, 0.9f + charge * 0.2f);
        player.awardStat(Stats.ITEM_USED.get(this));
    }
}
