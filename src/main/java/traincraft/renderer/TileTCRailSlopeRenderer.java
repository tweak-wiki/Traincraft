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
import traincraft.blocks.rail.TrackType;
import traincraft.tile.TileTCRail;
import traincraft.tile.TileTCRailGag;

/**
 * Renders slope cells as tilted rail strips. Each cell draws its own
 * segment from the master's angle, so the chain forms an exact ramp.
 * (Chunk-baked models cannot tilt at slope angles or vary per cell.)
 */
public class TileTCRailSlopeRenderer implements BlockEntityRenderer<TileTCRail> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/rail.png");

    public TileTCRailSlopeRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public void render(TileTCRail tile, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (!tile.isSlope()) {
            return;
        }
        TileTCRail master = tile;
        BlockPos origin = master.getBlockPos();
        BlockPos cell = tile.getBlockPos();
        int facing = master.getFacing();
        int dist = facing == 2 || facing == 0
                ? Math.abs(cell.getZ() - origin.getZ())
                : Math.abs(cell.getX() - origin.getX());
        double angle = master.slopeAngle();
        double h0 = 0.0625 + Math.tan(angle * dist);
        double h1 = 0.0625 + Math.tan(angle * (dist + 1));
        // Near edge (toward master) is low, far edge is high.
        double[] quad = quadFor(facing, h0, h1);
        VertexConsumer buf = buffers.getBuffer(RenderType.entityCutout(TEXTURE));
        Matrix4f m = pose.last().pose();
        var n = pose.last();
        // quad: x0, z0, x1, z1 with heights h0 at near, h1 at far.
        emit(buf, m, n, quad[0], h0, quad[1], 0f, 0f, packedLight, packedOverlay);
        emit(buf, m, n, quad[2], h1, quad[3], 0f, 1f, packedLight, packedOverlay);
        emit(buf, m, n, quad[4], h1, quad[5], 1f, 1f, packedLight, packedOverlay);
        emit(buf, m, n, quad[6], h0, quad[7], 1f, 0f, packedLight, packedOverlay);
    }

    static TileTCRail masterOf(TileTCRail tile) {
        return tile;
    }

    static TileTCRail masterOfGag(TileTCRailGag tile) {
        if (tile.getLevel() != null
                && tile.getLevel().getBlockEntity(tile.origin()) instanceof TileTCRail master
                && TrackType.byLabel(tile.railType()).kind() == TrackType.Kind.SLOPE) {
            return master;
        }
        return null;
    }

    /** Strip corners {nearL, nearR, farL, farR} as x,z pairs. */
    static double[] quadFor(int facing, double h0, double h1) {
        double lo = 0.5 - 0.45;
        double hi = 0.5 + 0.45;
        return switch (facing) {
            case 0 -> new double[] {lo, 0, lo, 1, hi, 1, hi, 0};
            case 1 -> new double[] {1, lo, 0, lo, 0, hi, 1, hi};
            case 3 -> new double[] {0, lo, 1, lo, 1, hi, 0, hi};
            default -> new double[] {lo, 1, lo, 0, hi, 0, hi, 1};
        };
    }

    static void emit(VertexConsumer buf, Matrix4f m,
                             PoseStack.Pose n, double x, double y, double z,
                             float u, float v, int light, int overlay) {
        buf.addVertex(m, (float) x, (float) y, (float) z)
                .setColor(0xFFFFFFFF).setUv(u, v)
                .setOverlay(overlay).setLight(light)
                .setNormal(n, 0f, 1f, 0f);
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
