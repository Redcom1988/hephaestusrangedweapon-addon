package com.titammods.hephaestus_ranged_weapons.client;

import com.titammods.hephaestus_ranged_weapons.HephaestusRangedWeapons;
import com.titammods.hephaestus_ranged_weapons.item.ModularBowItem;
import com.titammods.hephaestus_ranged_weapons.registry.RangedEntities;
import com.titammods.hephaestus_ranged_weapons.registry.RangedItems;
import com.titammods.hephaestus_tools.client.PartColorHandler;
import com.titammods.hephaestus_tools.client.ToolColorHandler;
import com.titammods.hephaestus_tools.client.renderer.ToolItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import java.util.List;

@EventBusSubscriber(modid = HephaestusRangedWeapons.MOD_ID, value = Dist.CLIENT)
public final class RangedClient {

    private RangedClient() {}

    private static final ResourceLocation PULL = ResourceLocation.fromNamespaceAndPath(HephaestusRangedWeapons.MOD_ID, "pull");
    private static final ResourceLocation CHARGED = ResourceLocation.fromNamespaceAndPath(HephaestusRangedWeapons.MOD_ID, "charged");
    private static final ResourceLocation HAS_AMMO = ResourceLocation.fromNamespaceAndPath(HephaestusRangedWeapons.MOD_ID, "has_ammo");
    private static final ResourceLocation THROWING = ResourceLocation.fromNamespaceAndPath(HephaestusRangedWeapons.MOD_ID, "throwing");

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(ToolColorHandler.INSTANCE,
                RangedItems.SHORTBOW.get(), RangedItems.LONGBOW.get(), RangedItems.CROSSBOW.get(),
                RangedItems.JAVELIN.get(), RangedItems.SHURIKEN.get(), RangedItems.ARROW.get());
        event.register(PartColorHandler.INSTANCE,
                RangedItems.BOW_LIMB.get(), RangedItems.BOWSTRING.get(),
                RangedItems.ARROW_HEAD.get(), RangedItems.FLETCHING.get());
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(RangedEntities.THROWN_SHURIKEN.get(), ThrownShurikenRenderer::new);
        event.registerEntityRenderer(RangedEntities.THROWN_TOOL.get(), context -> new ThrownToolRenderer<>(context));
        event.registerEntityRenderer(RangedEntities.MODULAR_ARROW.get(), context -> new ThrownToolRenderer<>(context));
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(RangedItems.SHORTBOW.get(), PULL,
                    (stack, level, entity, seed) -> pull(stack, entity));
            ItemProperties.register(RangedItems.LONGBOW.get(), PULL,
                    (stack, level, entity, seed) -> pull(stack, entity));
            ItemProperties.register(RangedItems.SHORTBOW.get(), HAS_AMMO,
                    (stack, level, entity, seed) -> hasAmmo(stack, entity));
            ItemProperties.register(RangedItems.LONGBOW.get(), HAS_AMMO,
                    (stack, level, entity, seed) -> hasAmmo(stack, entity));
            ItemProperties.register(RangedItems.JAVELIN.get(), THROWING,
                    (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
            ItemProperties.register(RangedItems.CROSSBOW.get(), CHARGED,
                    (stack, level, entity, seed) -> com.titammods.hephaestus_ranged_weapons.item.ModularCrossbowItem.isCharged(stack) ? 1.0f : 0.0f);

            layers(RangedItems.SHORTBOW.get(), "shortbow", List.of("limb", "handle", "string"));
            layers(RangedItems.LONGBOW.get(), "longbow", List.of("limb", "limb2", "handle", "string"));
            layers(RangedItems.CROSSBOW.get(), "crossbow", List.of("limb", "handle", "string"));
            layers(RangedItems.JAVELIN.get(), "javelin", List.of("head", "handle", "guard", "grip"));
            layers(RangedItems.SHURIKEN.get(), "shuriken", List.of("blade", "blade2"));
            layers(RangedItems.ARROW.get(), "arrow", List.of("head", "shaft", "fletching"));
        });
    }

    private static float hasAmmo(ItemStack stack, LivingEntity entity) {
        if (!(entity instanceof Player player)) return 0.0f;
        return com.titammods.hephaestus_ranged_weapons.ranged.QuiverStorage.hasAmmo(player, stack, player.hasInfiniteMaterials()) ? 1.0f : 0.0f;
    }

    private static float pull(ItemStack stack, LivingEntity entity) {
        if (entity == null || !entity.isUsingItem() || entity.getUseItem() != stack) return 0.0f;
        if (!(stack.getItem() instanceof ModularBowItem)) return 0.0f;
        return Mth.clamp(entity.getTicksUsingItem() * ModularBowItem.drawSpeed(stack) / 20.0f, 0.0f, 1.0f);
    }

    private static void layers(Item item, String name, List<String> parts) {
        ToolItemRenderer.registerLayers(item, parts.stream()
                .map(part -> HephaestusRangedWeapons.MOD_ID + ":item/tool/" + name + "/" + part)
                .toList());
    }

    @SubscribeEvent
    public static void onFov(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        if (!player.isUsingItem()) return;
        ItemStack stack = player.getUseItem();
        if (!(stack.getItem() instanceof ModularBowItem)) return;
        float scale = pull(stack, player);
        if (scale <= 0.0f) return;
        float zoom = 1.0f - Mth.square(scale) * 0.15f;
        event.setNewFovModifier(event.getNewFovModifier() * zoom);
    }
}
