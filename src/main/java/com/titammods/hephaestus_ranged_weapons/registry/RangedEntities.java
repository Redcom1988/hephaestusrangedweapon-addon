package com.titammods.hephaestus_ranged_weapons.registry;

import com.titammods.hephaestus_ranged_weapons.HephaestusRangedWeapons;
import com.titammods.hephaestus_ranged_weapons.entity.ModularArrow;
import com.titammods.hephaestus_ranged_weapons.entity.ThrownShuriken;
import com.titammods.hephaestus_ranged_weapons.entity.ThrownTool;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RangedEntities {

    private RangedEntities() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, HephaestusRangedWeapons.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ThrownShuriken>> THROWN_SHURIKEN =
            ENTITIES.register("thrown_shuriken", () -> EntityType.Builder
                    .<ThrownShuriken>of(ThrownShuriken::new, MobCategory.MISC)
                    .sized(0.3f, 0.3f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("thrown_shuriken"));

    public static final DeferredHolder<EntityType<?>, EntityType<ThrownTool>> THROWN_TOOL =
            ENTITIES.register("thrown_tool", () -> EntityType.Builder
                    .<ThrownTool>of(ThrownTool::new, MobCategory.MISC)
                    .sized(0.4f, 0.4f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("thrown_tool"));

    public static final DeferredHolder<EntityType<?>, EntityType<ModularArrow>> MODULAR_ARROW =
            ENTITIES.register("modular_arrow", () -> EntityType.Builder
                    .<ModularArrow>of(ModularArrow::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("modular_arrow"));
}
