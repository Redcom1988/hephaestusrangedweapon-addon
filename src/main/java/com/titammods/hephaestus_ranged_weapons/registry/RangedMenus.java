package com.titammods.hephaestus_ranged_weapons.registry;

import com.titammods.hephaestus_ranged_weapons.HephaestusRangedWeapons;
import com.titammods.hephaestus_ranged_weapons.ranged.QuiverMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RangedMenus {

    private RangedMenus() {}

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, HephaestusRangedWeapons.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<QuiverMenu>> QUIVER =
            MENUS.register("quiver", () -> IMenuTypeExtension.create(QuiverMenu::fromNetwork));
}
