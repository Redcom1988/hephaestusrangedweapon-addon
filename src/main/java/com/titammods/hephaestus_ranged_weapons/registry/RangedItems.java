package com.titammods.hephaestus_ranged_weapons.registry;

import com.titammods.hephaestus_ranged_weapons.HephaestusRangedWeapons;
import com.titammods.hephaestus_ranged_weapons.item.ModularArrowItem;
import com.titammods.hephaestus_ranged_weapons.item.ModularCrossbowItem;
import com.titammods.hephaestus_ranged_weapons.item.ModularJavelinItem;
import com.titammods.hephaestus_ranged_weapons.item.ModularLongbowItem;
import com.titammods.hephaestus_ranged_weapons.item.ModularShortbowItem;
import com.titammods.hephaestus_ranged_weapons.item.ModularShurikenItem;
import com.titammods.hephaestus_ranged_weapons.item.RangedParts;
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

    private static <T extends ToolPartItem> DeferredItem<T> part(String name, java.util.function.Supplier<T> supplier) {
        return ITEMS.register(name, supplier);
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
            ITEMS.register("shuriken", () -> new ModularShurikenItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<ModularArrowItem> ARROW =
            ITEMS.register("arrow", () -> new ModularArrowItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<RangedParts.BowLimbPartItem> BOW_LIMB =
            part("bow_limb", () -> new RangedParts.BowLimbPartItem(new Item.Properties(), 0));
    public static final DeferredItem<RangedParts.BowstringPartItem> BOWSTRING =
            part("bowstring", () -> new RangedParts.BowstringPartItem(new Item.Properties(), 2));
    public static final DeferredItem<RangedParts.ArrowHeadPartItem> ARROW_HEAD =
            part("arrow_head", () -> new RangedParts.ArrowHeadPartItem(new Item.Properties(), 0));
    public static final DeferredItem<RangedParts.FletchingPartItem> FLETCHING =
            part("fletching", () -> new RangedParts.FletchingPartItem(new Item.Properties(), 2));

    public static final DeferredItem<Item> BOW_LIMB_CAST = plain("bow_limb_cast");
    public static final DeferredItem<Item> ARROW_HEAD_CAST = plain("arrow_head_cast");

    public static final List<DeferredItem<? extends ToolPartItem>> PARTS = List.of(BOW_LIMB, BOWSTRING, ARROW_HEAD, FLETCHING);
    public static final List<DeferredItem<Item>> CASTS = List.of(BOW_LIMB_CAST, ARROW_HEAD_CAST);
    public static final List<DeferredItem<? extends Item>> WEAPONS =
            List.of(SHORTBOW, LONGBOW, CROSSBOW, JAVELIN, SHURIKEN, ARROW);
}
