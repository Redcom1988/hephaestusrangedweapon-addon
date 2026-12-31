package com.titammods.hephaestus_ranged_weapons.item;

import com.titammods.hephaestus_ranged_weapons.entity.ThrownShuriken;
import com.titammods.hephaestus_ranged_weapons.ranged.RangedUpgrades;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ModularShurikenItem extends ModularRangedItem {

    public ModularShurikenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!ToolStack.isUsable(stack)) return InteractionResultHolder.fail(stack);

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW,
                SoundSource.NEUTRAL, 0.5f, 0.7f / (level.getRandom().nextFloat() * 0.4f + 0.8f));
        player.getCooldowns().addCooldown(this, 10);

        if (level instanceof ServerLevel serverLevel) {
            ThrownShuriken shuriken = new ThrownShuriken(serverLevel, player, stack.copyWithCount(1));
            float speed = 1.5f * Math.max(0.5f, Math.min(1.8f, ToolStack.getProperties(stack).getAttackSpeed()));
            shuriken.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, speed, 1.0f);
            if (RangedUpgrades.flameLevel(stack) > 0) shuriken.setRemainingFireTicks(1000);
            serverLevel.addFreshEntity(shuriken);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
