package com.titammods.hephaestus_ranged_weapons.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import com.titammods.hephaestus_ranged_weapons.entity.ThrownTool;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;

/** Aligned projectile renderer based on Tinkers Construct's ThrownToolRenderer. */
public class ThrownToolRenderer<T extends Entity & ItemSupplier> extends EntityRenderer<T> {

    private final ItemRenderer itemRenderer;

    public ThrownToolRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(T entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        ThrownTool tool = entity instanceof ThrownTool t ? t : null;
        boolean stuck = tool != null && tool.isInGround();
        float yawAngle = stuck ? tool.getStuckYaw() : Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
        float pitchAngle = stuck ? tool.getStuckPitch() : Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(yawAngle - 90.0f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pitchAngle + 225.0f));
        poseStack.translate(0.2, -0.2, 0.0);
        this.itemRenderer.renderStatic(entity.getItem(), ItemDisplayContext.FIXED, packedLight,
                OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
