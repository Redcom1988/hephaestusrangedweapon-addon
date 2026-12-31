package com.titammods.hephaestus_ranged_weapons.registry;

import com.titammods.hephaestus_ranged_weapons.HephaestusRangedWeapons;
import com.titammods.hephaestus_ranged_weapons.ranged.QuiverData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class RangedComponents {

    private RangedComponents() {}

    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, HephaestusRangedWeapons.MOD_ID);

    public static final Supplier<DataComponentType<QuiverData>> QUIVER =
            COMPONENTS.registerComponentType("quiver", builder -> builder
                    .persistent(QuiverData.CODEC)
                    .networkSynchronized(QuiverData.STREAM_CODEC));
}
