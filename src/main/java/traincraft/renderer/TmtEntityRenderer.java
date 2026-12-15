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
import net.minecraft.world.entity.Entity;
import traincraft.Traincraft;

/** Baked-TMT renderer for non-stock entities (zeppelins, digger). */
public class TmtEntityRenderer<T extends Entity> extends EntityRenderer<T> {

    private final java.util.function.Function<T, ResourceLocation> modelPath;
    private final java.util.function.Function<T, ResourceLocation> texture;

    public TmtEntityRenderer(EntityRendererProvider.Context context,
                             java.util.function.Function<T, ResourceLocation> modelPath,
                             java.util.function.Function<T, ResourceLocation> texture) {
        super(context);
        this.modelPath = modelPath;
        this.texture = texture;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture.apply(entity);
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack pose,
                       MultiBufferSource buffers, int packedLight) {
        ResourceLocation path = this.modelPath.apply(entity);
        if (path == null) {
            return;
        }
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        TMTModel model = TMTModel.get(path);
        for (TMTModel.Group group : model.groups()) {
            ResourceLocation tex = group.texture() == null ? getTextureLocation(entity)
                    : ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, group.texture());
            model.renderGroup(group, pose, buffers.getBuffer(RenderType.entityCutout(tex)),
                    packedLight, OverlayTexture.NO_OVERLAY, part -> animatedAngle(entity, part));
        }
        pose.popPose();
        super.render(entity, entityYaw, partialTicks, pose, buffers, packedLight);
    }

    private static float[] animatedAngle(Entity entity, String part) {
        if (entity instanceof traincraft.entity.zeppelin.AbstractZeppelin zeppelin) {
            return zeppelin.getAnimatedAngle(part);
        }
        if (entity instanceof traincraft.entity.digger.EntityRotativeDigger digger) {
            return digger.getAnimatedAngle(part);
        }
        return new float[3];
    }
}
