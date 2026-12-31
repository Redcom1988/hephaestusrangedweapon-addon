package com.titammods.hephaestus_ranged_weapons.registry;

import com.titammods.hephaestus_ranged_weapons.HephaestusRangedWeapons;
import com.titammods.hephaestus_ranged_weapons.item.ModularArrowItem;
import com.titammods.hephaestus_ranged_weapons.item.ModularCrossbowItem;
import com.titammods.hephaestus_ranged_weapons.item.ModularJavelinItem;
import com.titammods.hephaestus_ranged_weapons.item.ModularLongbowItem;
import com.titammods.hephaestus_ranged_weapons.item.ModularShortbowItem;
import com.titammods.hephaestus_ranged_weapons.item.ModularShurikenItem;
import com.titammods.hephaestus_tools.tools.part.ToolPartItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Function;

public final class RangedItems {

    private RangedItems() {}

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(HephaestusRangedWeapons.MOD_ID);

    private static <T extends Item> DeferredItem<T> weapon(String name, Function<Item.Properties, T> factory) {
        return ITEMS.register(name, () -> factory.apply(new Item.Properties().stacksTo(1).durability(100)));
    }

    private static DeferredItem<ToolPartItem> part(String name, int slot) {
        return ITEMS.register(name, () -> new ToolPartItem(new Item.Properties(), slot));
    }

    private static DeferredItem<Item> plain(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    public static final DeferredItem<ModularShortbowItem> SHORTBOW =
            weapon("shortbow", ModularShortbowItem::new);
    public static final DeferredItem<ModularLongbowItem> LONGBOW =
            weapon("longbow", ModularLongbowItem::new);
    public static final DeferredItem<ModularCrossbowItem> CROSSBOW =
            weapon("crossbow", ModularCrossbowItem::new);
    public static final DeferredItem<ModularJavelinItem> JAVELIN =
            weapon("javelin", ModularJavelinItem::new);
    public static final DeferredItem<ModularShurikenItem> SHURIKEN =
            ITEMS.register("shuriken", () -> new ModularShurikenItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<ModularArrowItem> ARROW =
            ITEMS.register("arrow", () -> new ModularArrowItem(new Item.Properties().stacksTo(64)));

    public static final DeferredItem<ToolPartItem> BOW_LIMB = part("bow_limb", 0);
    public static final DeferredItem<ToolPartItem> BOWSTRING = part("bowstring", 2);
    public static final DeferredItem<ToolPartItem> ARROW_HEAD = part("arrow_head", 0);
    public static final DeferredItem<ToolPartItem> FLETCHING = part("fletching", 2);

    public static final DeferredItem<Item> BOW_LIMB_CAST = plain("bow_limb_cast");
    public static final DeferredItem<Item> BOWSTRING_CAST = plain("bowstring_cast");
    public static final DeferredItem<Item> ARROW_HEAD_CAST = plain("arrow_head_cast");
    public static final DeferredItem<Item> FLETCHING_CAST = plain("fletching_cast");

    public static final List<DeferredItem<ToolPartItem>> PARTS = List.of(BOW_LIMB, BOWSTRING, ARROW_HEAD, FLETCHING);
    public static final List<DeferredItem<Item>> CASTS = List.of(BOW_LIMB_CAST, BOWSTRING_CAST, ARROW_HEAD_CAST, FLETCHING_CAST);
    public static final List<DeferredItem<? extends Item>> WEAPONS =
            List.of(SHORTBOW, LONGBOW, CROSSBOW, JAVELIN, SHURIKEN, ARROW);
}
