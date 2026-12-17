/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import traincraft.Traincraft;
import traincraft.api.AbstractRollingStock;

/**
 * Generic rolling-stock renderer. Applies the 1.7.10 entity transform
 * (yaw, pitch, model offset/rotation/scale) then emits the converted
 * {@link TMTModel} with the entity's active skin. One class serves all stock.
 */
public class TCStockRenderer<T extends AbstractRollingStock> extends EntityRenderer<T> {

    private static final ResourceLocation FALLBACK =
        ResourceLocation.withDefaultNamespace("textures/entity/minecart.png");

    public TCStockRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        var skin = entity.getActiveSkin();
        return skin != null ? (ResourceLocation) skin.getValue() : FALLBACK;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack pose,
                       MultiBufferSource buffers, int packedLight) {
        ResourceLocation modelPath = entity.getTmtModel();
        if (modelPath == null) {
            return;
        }
        pose.pushPose();
        try {
            pose.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
            pose.mulPose(Axis.ZP.rotationDegrees(net.minecraft.util.Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
            float[] rot = entity.getModelRotation();
            float[] scale = entity.getModelScale();
            TMTModel model = TMTModel.get(modelPath);
            float[] off = entity.getModelOffset();
            // Upstream offsets assume a bogie-center origin; ours is the bbox
            // bottom, so shift Y by the rotated model bottom to sit on the rail.
            pose.translate(off[0], off[1] - model.rotatedMinY(rot, scale), off[2]);
            pose.mulPose(Axis.XP.rotationDegrees(rot[0]));
            pose.mulPose(Axis.YP.rotationDegrees(rot[1]));
            pose.mulPose(Axis.ZP.rotationDegrees(rot[2]));
            pose.scale(scale[0], scale[1], scale[2]);
            ResourceLocation skinTex = getTextureLocation(entity);
            for (TMTModel.Group group : model.groups()) {
                ResourceLocation tex = group.texture() == null ? skinTex
                    : ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, group.texture());
                model.renderGroup(group, pose, buffers.getBuffer(RenderType.entityCutout(tex)),
                    packedLight, OverlayTexture.NO_OVERLAY, entity::getAnimatedAngle);
            }
        } finally {
            pose.popPose();
        }
        super.render(entity, entityYaw, partialTicks, pose, buffers, packedLight);
    }
}
