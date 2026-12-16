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
        BlockPos origin = master.getBlockPos();
        BlockPos cell = tile.getBlockPos();
        int facing = master.getFacing();
        int dist = facing == 2 || facing == 0
                ? Math.abs(cell.getZ() - origin.getZ())
                : Math.abs(cell.getX() - origin.getX());
        double angle = master.slopeAngle();
        double h0 = 0.0625 + Math.tan(angle * dist);
        double h1 = 0.0625 + Math.tan(angle * (dist + 1));
        double[] quad = TileTCRailSlopeRenderer.quadFor(facing, h0, h1);
        VertexConsumer buf = buffers.getBuffer(RenderType.entityCutout(TEXTURE));
        Matrix4f m = pose.last().pose();
        var n = pose.last();
        TileTCRailSlopeRenderer.emit(buf, m, n, quad[0], h0, quad[1], 0f, 0f,
                packedLight, packedOverlay);
        TileTCRailSlopeRenderer.emit(buf, m, n, quad[2], h1, quad[3], 0f, 1f,
                packedLight, packedOverlay);
        TileTCRailSlopeRenderer.emit(buf, m, n, quad[4], h1, quad[5], 1f, 1f,
                packedLight, packedOverlay);
        TileTCRailSlopeRenderer.emit(buf, m, n, quad[6], h0, quad[7], 1f, 0f,
                packedLight, packedOverlay);
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
