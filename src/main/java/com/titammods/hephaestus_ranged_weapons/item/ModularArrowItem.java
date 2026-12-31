package com.titammods.hephaestus_ranged_weapons.item;

import com.titammods.hephaestus_ranged_weapons.entity.ModularArrow;
import com.titammods.hephaestus_ranged_weapons.ranged.RangedUpgrades;
import com.titammods.hephaestus_tools.api.item.IModifiable;
import com.titammods.hephaestus_tools.materials.Material;
import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.registry.ModComponents;
import com.titammods.hephaestus_tools.tools.nbt.ToolConstructionData;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;

import java.util.function.Consumer;

/**
 * A modular arrow. The head material sets its bonus damage; the shaft adds a small share.
 * Vanilla bows can fire it, and ranged weapons from this addon read its bonus damage.
 */
public class ModularArrowItem extends ArrowItem implements IModifiable {

    public ModularArrowItem(Properties properties) {
        super(properties);
    }

    public static float bonusDamage(ItemStack stack) {
        if (!(stack.getItem() instanceof ModularArrowItem) || !ToolStack.isInitialized(stack)) return 0f;
        return 0.5f * ToolStack.getAttackDamage(stack);
    }

    @Override
    public boolean recalculate(ItemStack stack, ToolConstructionData construction, int hash) {
        RangedStats.recalculateArrow(this, stack, construction, hash);
        return true;
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity owner, @Nullable ItemStack weapon) {
        return new ModularArrow(level, owner, ammo, weapon, 2.0 + bonusDamage(ammo), RangedUpgrades.hasReclaim(ammo));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> tooltip, TooltipFlag flag) {
        if (!ToolStack.isInitialized(stack)) {
            tooltip.add(Component.translatable("tooltip.hephaestus_tools.no_material").withStyle(ChatFormatting.GRAY));
            return;
        }
        MaterialManager mm = MaterialManager.getInstance();
        for (int i = 0; i < Math.min(3, ToolStack.getMaterials(stack).size()); i++) {
            MaterialId id = ToolStack.getMaterial(stack, i);
            if (id == null || id.isEmpty()) continue;
            Material material = mm.getMaterial(id);
            int color = material != null ? material.color() & 0xFFFFFF : 0xFFFFFF;
            Component part = Component.translatable(switch (i) {
                case 0 -> "item.hephaestus_ranged_weapons.arrow_head";
                case 1 -> "item.hephaestus_tools.tool_handle";
                default -> "item.hephaestus_ranged_weapons.fletching";
            });
            tooltip.add(part.copy().append(": ").append(Component.translatable(id.translationKey()))
                    .withStyle(style -> style.withColor(color)));
        }
        tooltip.add(Component.translatable("tooltip.hephaestus_ranged_weapons.arrow_damage",
                        String.format("%.1f", 2.0f + bonusDamage(stack)))
                .withStyle(ChatFormatting.GRAY));
    }
}
