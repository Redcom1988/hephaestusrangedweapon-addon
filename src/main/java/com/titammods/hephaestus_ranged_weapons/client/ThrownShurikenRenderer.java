package com.titammods.hephaestus_ranged_weapons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.titammods.hephaestus_ranged_weapons.entity.ThrownShuriken;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;

/** Spinning shuriken renderer based on Tinkers Construct's ThrownShurikenRenderer. */
public class ThrownShurikenRenderer extends EntityRenderer<ThrownShuriken> {

    private final ItemRenderer itemRenderer;

    public ThrownShurikenRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ThrownShuriken entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.tickCount >= 2 || !(this.entityRenderDispatcher.camera.getEntity().distanceToSqr(entity) < 12.25D)) {
            poseStack.pushPose();
            // Lay the star flat, then spin it around its face like Tinkers' thrown shuriken.
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw + 90.0f + ((entity.tickCount + partialTicks) * 30.0f % 360.0f)));
            poseStack.translate(-0.03125, -0.09375, 0.0);
            this.itemRenderer.renderStatic(entity.getItem(), ItemDisplayContext.GROUND, packedLight,
                    OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
            poseStack.popPose();
            super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownShuriken entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
