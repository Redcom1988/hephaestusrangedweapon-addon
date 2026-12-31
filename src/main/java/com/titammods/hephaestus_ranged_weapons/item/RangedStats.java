package com.titammods.hephaestus_ranged_weapons.item;

import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.materials.MaterialStats;
import com.titammods.hephaestus_tools.registry.ModComponents;
import com.titammods.hephaestus_tools.tools.helper.ToolBuildHandler;
import com.titammods.hephaestus_tools.tools.modifier.ModifierEffect;
import com.titammods.hephaestus_tools.tools.modifier.ModifierEffects;
import com.titammods.hephaestus_tools.tools.modifier.ModifierStatContext;
import com.titammods.hephaestus_tools.tools.nbt.ToolConstructionData;
import com.titammods.hephaestus_tools.tools.nbt.ToolPropertiesData;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class RangedStats {

    private RangedStats() {}

    public static void recalculateArrow(ModularArrowItem item, ItemStack stack, ToolConstructionData construction, int hash) {
        MaterialManager mm = MaterialManager.getInstance();
        MaterialId headId = construction.getMaterial(0);
        MaterialStats head = mm.getStatsForSlot(headId, 0);
        ToolBuildHandler.SupportStats shaft = ToolBuildHandler.supportStats(construction.getMaterial(1), 1);

        ToolPropertiesData.Builder builder = ToolPropertiesData.builder()
                .durability(1)
                .miningSpeed(1f)
                .attackDamage(Math.max(0f, head.attackDamage() + shaft.attackDamage() * 0.5f))
                .attackSpeed(1f)
                .harvestTier(head.tier())
                .enchantability(Math.max(1, head.enchantability()));

        ModifierStatContext ctx = new ModifierStatContext(1, 1, Math.max(0f, head.attackDamage() + shaft.attackDamage() * 0.5f),
                1f, Math.max(1, head.enchantability()), head.tier(), 1);
        List<String> traits = new ArrayList<>();
        for (ToolConstructionData.ModifierEntry entry : construction.modifiers()) {
            traits.add(entry.id().toString());
            ModifierEffect effect = ModifierEffects.get(entry.id());
            if (effect != null) effect.apply(ctx, entry.level());
        }
        builder.attackDamage(Math.max(0f, ctx.attackDamage)).enchantability(Math.max(1, ctx.enchantability)).traits(traits);

        ToolPropertiesData properties = builder.build().withMaterialsHash(hash);
        stack.set(ModComponents.TOOL_PROPERTIES.get(), properties);
        stack.set(ModComponents.TOOL_CONSTRUCTION.get(), construction.withDamage(0).withBroken(false));
    }
}
