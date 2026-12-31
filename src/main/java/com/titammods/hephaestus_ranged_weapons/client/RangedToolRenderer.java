package com.titammods.hephaestus_ranged_weapons.client;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Transformation;
import com.titammods.hephaestus_ranged_weapons.HephaestusRangedWeapons;
import com.titammods.hephaestus_ranged_weapons.item.ModularBowItem;
import com.titammods.hephaestus_ranged_weapons.item.ModularCrossbowItem;
import com.titammods.hephaestus_ranged_weapons.item.ModularJavelinItem;
import com.titammods.hephaestus_ranged_weapons.ranged.QuiverStorage;
import com.titammods.hephaestus_ranged_weapons.ranged.RangedUpgrades;
import com.titammods.hephaestus_ranged_weapons.registry.RangedItems;
import com.titammods.hephaestus_tools.client.ToolColorHandler;
import com.titammods.hephaestus_tools.materials.Material;
import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.model.SimpleModelState;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * Hephaestus-style flat layer renderer for this addon's tools. It copies the Hephaestus Tools
 * layer drawing method and adds state layers for bow pull, bow ammo, and loaded crossbows.
 */
public class RangedToolRenderer extends BlockEntityWithoutLevelRenderer {

    private static final Cache<TextureAtlasSprite, List<BakedQuad>> QUAD_CACHE =
            CacheBuilder.newBuilder().maximumSize(256).expireAfterWrite(5, TimeUnit.MINUTES).build();

    private static final Map<Item, List<String>> LAYERS = new LinkedHashMap<>();

    private static String tex(String path) {
        return HephaestusRangedWeapons.MOD_ID + ":item/tool/" + path;
    }

    static {
        LAYERS.put(RangedItems.SHORTBOW.get(), List.of(tex("shortbow/limb"), tex("shortbow/handle"), tex("shortbow/string")));
        LAYERS.put(RangedItems.LONGBOW.get(), List.of(tex("longbow/limb"), tex("longbow/limb2"), tex("longbow/handle"), tex("longbow/string")));
        LAYERS.put(RangedItems.CROSSBOW.get(), List.of(tex("crossbow/limb"), tex("crossbow/handle"), tex("crossbow/string")));
        LAYERS.put(RangedItems.JAVELIN.get(), List.of(tex("javelin/head"), tex("javelin/handle"), tex("javelin/guard"), tex("javelin/grip")));
        LAYERS.put(RangedItems.SHURIKEN.get(), List.of(tex("shuriken/blade"), tex("shuriken/blade2"), tex("shuriken/blade3"), tex("shuriken/blade4")));
        LAYERS.put(RangedItems.ARROW.get(), List.of(tex("arrow/head"), tex("arrow/shaft"), tex("arrow/fletching")));
    }

    public RangedToolRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static List<String> layersFor(Item item) {
        return LAYERS.get(item);
    }

    private static final float DESATURATE = 0.35f;
    private static final float HANDLE_DARKEN = 0.85f;

    private static int adjustColor(int argb, boolean handle) {
        int a = argb >>> 24 & 255;
        int[] c = {argb >> 16 & 255, argb >> 8 & 255, argb & 255};
        float lum = 0.299f * c[0] + 0.587f * c[1] + 0.114f * c[2];
        for (int i = 0; i < 3; i++) {
            float v = c[i] + (lum - c[i]) * DESATURATE;
            if (handle) v *= HANDLE_DARKEN;
            c[i] = Math.max(0, Math.min(255, Math.round(v)));
        }
        return a << 24 | c[0] << 16 | c[1] << 8 | c[2];
    }

    private static ResourceLocation texture(String path) {
        int split = path.indexOf(':');
        if (split >= 0) return ResourceLocation.fromNamespaceAndPath(path.substring(0, split), path.substring(split + 1));
        return ResourceLocation.fromNamespaceAndPath(HephaestusRangedWeapons.MOD_ID, path);
    }

    private static List<BakedQuad> getQuads(TextureAtlasSprite sprite) {
        try {
            return QUAD_CACHE.get(sprite, () -> {
                var unbaked = UnbakedGeometryHelper.createUnbakedItemElements(0, sprite, null);
                return UnbakedGeometryHelper.bakeElements(unbaked, m -> sprite, new SimpleModelState(Transformation.identity()));
            });
        } catch (ExecutionException e) {
            return List.of();
        }
    }

    private static void renderSprite(TextureAtlasSprite sprite, VertexConsumer vc, PoseStack pose,
                                     int light, int overlay, int argb) {
        float a = ((argb >> 24) & 0xFF) / 255f;
        float r = ((argb >> 16) & 0xFF) / 255f;
        float g = ((argb >> 8) & 0xFF) / 255f;
        float b = (argb & 0xFF) / 255f;
        if (a <= 0f) a = 1f;
        for (BakedQuad quad : getQuads(sprite)) {
            vc.putBulkData(pose.last(), quad, r, g, b, a, light, overlay);
        }
    }

    private static void expandIfNotGui(ItemDisplayContext ctx, PoseStack pose) {
        if (ctx != ItemDisplayContext.GUI) {
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.scale(1.001f, 1.001f, 1.001f);
            pose.translate(-0.5f, -0.5f, -0.5f);
        }
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose,
                             MultiBufferSource buffer, int light, int overlay) {
        Item item = stack.getItem();
        List<String> baseLayers = layersFor(item);
        if (baseLayers == null) return;

        List<String> layers = new ArrayList<>(baseLayers);
        String arrowLayer = null;
        int arrowColor = 0xFFFFFFFF;

        if (item instanceof ModularBowItem) {
            Player player = Minecraft.getInstance().player;
            if (player != null && player.isUsingItem() && player.getUseItem() == stack) {
                float pull = Mth.clamp(player.getTicksUsingItem() * ModularBowItem.drawSpeed(stack) / 20.0f, 0.0f, 1.0f);
                int index = pull < 0.01f ? -1 : pull < 0.65f ? 0 : pull < 0.9f ? 1 : 2;
                if (index >= 0) {
                    for (int i = 0; i < layers.size(); i++) {
                        String layer = layers.get(i);
                        if (layer.contains("/limb") || layer.contains("/string")) layers.set(i, layer + "_pulling_" + index);
                    }
                    ItemStack offhand = player.getOffhandItem();
                    boolean ballista = item == RangedItems.LONGBOW.get()
                            && RangedUpgrades.level(stack, RangedUpgrades.BALLISTA) > 0
                            && ModularBowItem.isBallistaTool(offhand);
                    if (!ballista && (player.hasInfiniteMaterials() || QuiverStorage.hasAmmo(player, stack, false))) {
                        arrowLayer = tex("bow/arrow_" + (index + 1));
                        arrowColor = arrowColor(player, stack);
                    }
                }
            }
        } else if (item instanceof ModularCrossbowItem && ModularCrossbowItem.isCharged(stack)) {
            arrowLayer = tex("crossbow/arrow");
        }

        Function<ResourceLocation, TextureAtlasSprite> atlas =
                Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        var itemColors = Minecraft.getInstance().getItemColors();
        TextureAtlasSprite missing = atlas.apply(MissingTextureAtlasSprite.getLocation());

        pose.pushPose();
        // Tinkers treats the javelin as a large tool: double its geometry outside the GUI.
        if (item == RangedItems.JAVELIN.get() && ctx != ItemDisplayContext.GUI) {
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.scale(2.0f, 2.0f, 2.0f);
            pose.translate(-0.5f, -0.5f, -0.5f);
        }
        VertexConsumer vc = buffer.getBuffer(RenderType.cutout());
        for (int i = 0; i < layers.size(); i++) {
            String path = layers.get(i);
            TextureAtlasSprite sprite = atlas.apply(texture(path));
            if (sprite == missing) continue;
            int color = adjustColor(itemColors.getColor(stack, i), path.endsWith("/handle"));
            renderSprite(sprite, vc, pose, light, overlay, color);
        }
        if (arrowLayer != null) {
            TextureAtlasSprite sprite = atlas.apply(texture(arrowLayer));
            if (sprite != missing) renderSprite(sprite, vc, pose, light, overlay, arrowColor);
        }
        expandIfNotGui(ctx, pose);
        pose.popPose();
    }

    private static int arrowColor(Player player, ItemStack bow) {
        ItemStack ammo = QuiverStorage.peekAmmo(player, bow);
        if (ammo.isEmpty() || !ToolStack.isInitialized(ammo)) return 0xFFFFFFFF;
        MaterialId id = ToolStack.getMaterial(ammo, 0);
        Material material = MaterialManager.getInstance().getMaterial(id);
        if (material == null) return 0xFFFFFFFF;
        int color = material.color();
        return (color & 0xFF000000) == 0 ? color | 0xFF000000 : color;
    }
}
