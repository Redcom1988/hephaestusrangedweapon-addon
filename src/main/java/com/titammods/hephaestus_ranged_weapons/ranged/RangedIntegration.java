package com.titammods.hephaestus_ranged_weapons.ranged;

import com.titammods.hephaestus_ranged_weapons.HephaestusRangedWeapons;
import com.titammods.hephaestus_ranged_weapons.item.ModularArrowItem;
import com.titammods.hephaestus_ranged_weapons.registry.RangedItems;
import com.titammods.hephaestus_tools.api.ToolsExtension;
import com.titammods.hephaestus_tools.materials.Material;
import com.titammods.hephaestus_tools.table.ToolRole;
import com.titammods.hephaestus_tools.table.ToolUpgrade;
import com.titammods.hephaestus_tools.tables.layout.ToolLayout;
import com.titammods.hephaestus_tools.tables.layout.ToolLayouts;
import com.titammods.hephaestus_tools.tools.helper.ToolBuildHandler;
import com.titammods.hephaestus_tools.tools.item.ModifiableItem;
import com.titammods.hephaestus_tools.tools.modifier.ModifierEffect;
import com.titammods.hephaestus_tools.tools.part.ToolPartItem;
import com.titammods.hephaestus_tools.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class RangedIntegration implements ToolsExtension {

    private static final String NS = HephaestusRangedWeapons.MOD_ID;

    private static List<Item> tools() {
        return List.of(RangedItems.SHORTBOW.get(), RangedItems.LONGBOW.get(), RangedItems.CROSSBOW.get(),
                RangedItems.JAVELIN.get(), RangedItems.SHURIKEN.get(), RangedItems.ARROW.get());
    }

    private static List<ToolPartItem> parts() {
        return List.of(RangedItems.BOW_LIMB.get(), RangedItems.BOWSTRING.get(), RangedItems.ARROW_HEAD.get(), RangedItems.FLETCHING.get());
    }

    @Override
    public void layouts(Consumer<ToolLayout> out) {
        out.accept(ToolLayouts.layout(NS, "shortbow", RangedItems.SHORTBOW.get(), ToolLayouts.HIDDEN, List.of(
                ToolLayouts.in(53, 22, RangedItems.BOW_LIMB.get()),
                ToolLayouts.in(15, 60, ModItems.TOOL_HANDLE.get()),
                ToolLayouts.in(33, 42, RangedItems.BOWSTRING.get()))));
        out.accept(ToolLayouts.layout(NS, "longbow", RangedItems.LONGBOW.get(), ToolLayouts.HIDDEN, List.of(
                ToolLayouts.in(53, 22, RangedItems.BOW_LIMB.get()),
                ToolLayouts.in(25, 20, RangedItems.BOW_LIMB.get()),
                ToolLayouts.in(15, 60, ModItems.TOOL_HANDLE.get()),
                ToolLayouts.in(33, 42, RangedItems.BOWSTRING.get()))));
        out.accept(ToolLayouts.layout(NS, "crossbow", RangedItems.CROSSBOW.get(), ToolLayouts.HIDDEN, List.of(
                ToolLayouts.in(53, 22, RangedItems.BOW_LIMB.get()),
                ToolLayouts.in(15, 60, ModItems.TOOL_HANDLE.get()),
                ToolLayouts.in(33, 42, RangedItems.BOWSTRING.get()))));
        out.accept(ToolLayouts.layout(NS, "shuriken", RangedItems.SHURIKEN.get(), ToolLayouts.HIDDEN, List.of(
                ToolLayouts.in(35, 22, RangedItems.ARROW_HEAD.get()),
                ToolLayouts.in(12, 42, RangedItems.ARROW_HEAD.get()))));
        out.accept(ToolLayouts.layout(NS, "arrow", RangedItems.ARROW.get(), ToolLayouts.HIDDEN, List.of(
                ToolLayouts.in(53, 22, RangedItems.ARROW_HEAD.get()),
                ToolLayouts.in(15, 60, ModItems.TOOL_HANDLE.get()),
                ToolLayouts.in(33, 42, RangedItems.FLETCHING.get()))));
        out.accept(ToolLayouts.layout(NS, "javelin", RangedItems.JAVELIN.get(), ToolLayouts.HIDDEN, List.of(
                ToolLayouts.in(49, 20, ModItems.SMALL_BLADE.get()),
                ToolLayouts.in(16, 62, ModItems.TOOL_HANDLE.get()),
                ToolLayouts.in(30, 38, RangedItems.BOW_LIMB.get()),
                ToolLayouts.in(48, 46, ModItems.TOOL_BINDING.get()))));
    }

    @Override
    public void upgrades(List<ToolUpgrade> registry) {
        RangedUpgrades.addUpgrades(registry);
    }

    @Override
    public void roles(BiConsumer<Item, Set<ToolRole>> out) {
        for (Item tool : tools()) out.accept(tool, EnumSet.of(ToolRole.COMBAT));
    }

    @Override
    public void modifierEffects(BiConsumer<ResourceLocation, ModifierEffect> out) {
        out.accept(RangedUpgrades.POWER, (stats, level) -> {});
        out.accept(RangedUpgrades.QUICK_DRAW, (stats, level) -> stats.attackSpeed += 0.25f * level);
        // Quick draw uses attack speed directly. It is a draw speed stat for these weapons.
        out.accept(RangedUpgrades.MULTISHOT, (stats, level) -> {});
        out.accept(RangedUpgrades.BULK_QUIVER, (stats, level) -> {});
        out.accept(RangedUpgrades.TRICK_QUIVER, (stats, level) -> {});
        out.accept(RangedUpgrades.BALLISTA, (stats, level) -> {});
        out.accept(RangedUpgrades.RECLAIM, (stats, level) -> {});
    }

    @Override
    public void creativeTabItems(Collection<Material> materials, Consumer<ItemStack> out) {
        for (ToolPartItem part : parts()) {
            if (materials.isEmpty()) {
                out.accept(new ItemStack(part));
                continue;
            }
            for (Material material : materials) {
                if (material.headStats() != null && !material.headStats().equals(com.titammods.hephaestus_tools.materials.MaterialStats.EMPTY)) {
                    out.accept(part.withMaterial(material.id()));
                }
            }
        }
        for (Item tool : tools()) {
            if (materials.isEmpty()) {
                out.accept(new ItemStack(tool));
                continue;
            }
            for (Material material : materials) {
                if (material.headStats() == null || material.headStats().equals(com.titammods.hephaestus_tools.materials.MaterialStats.EMPTY)) continue;
                out.accept(ToolBuildHandler.buildSingleMaterial(tool, material.id()));
            }
        }
        for (var cast : RangedItems.CASTS) out.accept(new ItemStack(cast.get()));
    }

    @Override
    public void partItems(Consumer<Item> out) {
        for (ToolPartItem part : parts()) out.accept(part);
    }
}
