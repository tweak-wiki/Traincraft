/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import traincraft.tile.TileTCRail;
import traincraft.tile.TileTCRailGag;

/** Slope-strip rendering for gag cells; shares math with the master renderer. */
public class TileTCRailGagSlopeRenderer implements BlockEntityRenderer<TileTCRailGag> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/rail.png");

    public TileTCRailGagSlopeRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public void render(TileTCRailGag tile, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        TileTCRail master = TileTCRailSlopeRenderer.masterOfGag(tile);
        if (master == null) {
            return;
        }
        TileTCRailSlopeRenderer.renderStrip(master, tile.getBlockPos(), pose, buffers,
                packedLight, packedOverlay);
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
