package com.titammods.hephaestus_ranged_weapons.ranged;

import com.titammods.hephaestus_ranged_weapons.HephaestusRangedWeapons;
import com.titammods.hephaestus_tools.table.ToolRole;
import com.titammods.hephaestus_tools.table.ToolUpgrade;
import com.titammods.hephaestus_tools.tools.nbt.ToolConstructionData;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import com.titammods.hephaestus_tools.tools.stat.ToolStats;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumSet;
import java.util.List;

public final class RangedUpgrades {

    private RangedUpgrades() {}

    public static final ResourceLocation POWER = id("power");
    public static final ResourceLocation QUICK_DRAW = id("quick_draw");
    public static final ResourceLocation MULTISHOT = id("multishot");
    public static final ResourceLocation BULK_QUIVER = id("bulk_quiver");
    public static final ResourceLocation TRICK_QUIVER = id("trick_quiver");
    public static final ResourceLocation BALLISTA = id("ballista");
    public static final ResourceLocation RECLAIM = id("reclaim");

    public static final List<ResourceLocation> ALL = List.of(
            POWER, QUICK_DRAW, MULTISHOT, BULK_QUIVER, TRICK_QUIVER, BALLISTA, RECLAIM);

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(HephaestusRangedWeapons.MOD_ID, path);
    }

    private static ResourceLocation icon(String name) {
        return ResourceLocation.fromNamespaceAndPath(HephaestusRangedWeapons.MOD_ID,
                "textures/gui/modifier_icon/" + name + ".png");
    }

    public static void addUpgrades(List<ToolUpgrade> registry) {
        add(registry, POWER, 5, Items.FLINT, 4, icon("power"));
        add(registry, QUICK_DRAW, 3, Items.SUGAR, 4, icon("quick_charge"));
        add(registry, MULTISHOT, 1, Items.FIREWORK_ROCKET, 8, icon("multishot"));
        add(registry, BULK_QUIVER, 3, Items.LEATHER, 2, icon("bulk_quiver"));
        add(registry, TRICK_QUIVER, 1, Items.ARROW, 8, icon("trick_quiver"));
        add(registry, BALLISTA, 1, Items.CHAIN, 4, icon("ballista"));
        add(registry, RECLAIM, 1, Items.SHULKER_SHELL, 2, icon("returning"));
    }

    private static void add(List<ToolUpgrade> registry, ResourceLocation id, int maxLevel, net.minecraft.world.item.Item costItem,
                            int baseCost, ResourceLocation icon) {
        registry.add(new ToolUpgrade(id, "modifier." + id.getNamespace() + "." + id.getPath(),
                EnumSet.of(ToolRole.COMBAT), maxLevel, costItem, baseCost, icon));
    }

    public static int level(ItemStack stack, ResourceLocation id) {
        for (ToolConstructionData.ModifierEntry entry : ToolStack.getModifiers(stack)) {
            if (entry.id().equals(id)) return Math.max(0, entry.level());
        }
        return 0;
    }

    /** True if the item has Reclaim or an indestructible stat (such as the Netherite upgrade). */
    public static boolean hasReclaim(ItemStack stack) {
        if (!ToolStack.isInitialized(stack)) return false;
        if (level(stack, RECLAIM) > 0) return true;
        return ToolStack.getProperties(stack).getStat(ToolStats.INDESTRUCTIBLE, 0f) > 0f;
    }

    public static int flameLevel(ItemStack stack) {
        return level(stack, com.titammods.hephaestus_tools.tools.modifier.ModifierEffects.FLAME);
    }
}
