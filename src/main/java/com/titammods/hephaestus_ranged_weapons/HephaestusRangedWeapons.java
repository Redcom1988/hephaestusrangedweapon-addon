package com.titammods.hephaestus_ranged_weapons;

import com.titammods.hephaestus_ranged_weapons.registry.RangedComponents;
import com.titammods.hephaestus_ranged_weapons.registry.RangedEntities;
import com.titammods.hephaestus_ranged_weapons.registry.RangedItems;
import com.titammods.hephaestus_ranged_weapons.registry.RangedMenus;
import com.titammods.hephaestus_ranged_weapons.ranged.RangedIntegration;
import com.titammods.hephaestus_tools.api.HephaestusToolsApi;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(HephaestusRangedWeapons.MOD_ID)
public class HephaestusRangedWeapons {

    public static final String MOD_ID = "hephaestus_ranged_weapons";

    public static net.minecraft.resources.ResourceLocation id(String path) {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public HephaestusRangedWeapons(IEventBus modBus) {
        RangedComponents.COMPONENTS.register(modBus);
        RangedItems.ITEMS.register(modBus);
        RangedEntities.ENTITIES.register(modBus);
        RangedMenus.MENUS.register(modBus);
        HephaestusToolsApi.register(new RangedIntegration());
    }
}
