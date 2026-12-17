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
        renderStrip(tile, tile.getBlockPos(), pose, buffers, packedLight, packedOverlay);
    }

    /** Draws one cell's rail segment (slope ramp, turn arc, straight, or crossing). */
    static void renderStrip(TileTCRail master, BlockPos cell, PoseStack pose,
                            MultiBufferSource buffers, int packedLight, int packedOverlay) {
        VertexConsumer buf = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        Matrix4f m = pose.last().pose();
        var n = pose.last();
        if (master.isSlope()) {
            slopeStrip(master, cell, buf, m, n, packedLight, packedOverlay);
        } else if (master.isCrossing()) {
            straightStrip(master, buf, m, n, packedLight, packedOverlay);
            straightStrip(master, (master.getFacing() + 1) % 4, buf, m, n, packedLight, packedOverlay);
        } else if (master.isTurn() && master.arcR() > 1e-6) {
            arcStrip(master, cell, buf, m, n, packedLight, packedOverlay);
        } else if (master.isStraight() || master.isTurn()) {
            straightStrip(master, buf, m, n, packedLight, packedOverlay);
        }
    }

    private static void slopeStrip(TileTCRail master, BlockPos cell, VertexConsumer buf,
                                   Matrix4f m, PoseStack.Pose n, int packedLight, int packedOverlay) {
        BlockPos origin = master.getBlockPos();
        int facing = master.getFacing();
        int dist = facing == 2 || facing == 0
                ? Math.abs(cell.getZ() - origin.getZ())
                : Math.abs(cell.getX() - origin.getX());
        double angle = master.slopeAngle();
        double h0 = 0.0625 + Math.tan(angle * dist);
        double h1 = 0.0625 + Math.tan(angle * (dist + 1));
        double[] quad = quadFor(facing, h0, h1);
        emit(buf, m, n, quad[0], h0, quad[1], 0f, 0f, packedLight, packedOverlay);
        emit(buf, m, n, quad[2], h1, quad[3], 0f, 1f, packedLight, packedOverlay);
        emit(buf, m, n, quad[4], h1, quad[5], 1f, 1f, packedLight, packedOverlay);
        emit(buf, m, n, quad[6], h0, quad[7], 1f, 0f, packedLight, packedOverlay);
    }

    private static void straightStrip(TileTCRail master, VertexConsumer buf, Matrix4f m,
                                      PoseStack.Pose n, int packedLight, int packedOverlay) {
        straightStrip(master, master.getFacing(), buf, m, n, packedLight, packedOverlay);
    }

    private static void straightStrip(TileTCRail master, int facing, VertexConsumer buf, Matrix4f m,
                                      PoseStack.Pose n, int packedLight, int packedOverlay) {
        double[] quad = quadFor(facing, 0.0625, 0.0625);
        emit(buf, m, n, quad[0], 0.0625, quad[1], 0f, 0f, packedLight, packedOverlay);
        emit(buf, m, n, quad[2], 0.0625, quad[3], 0f, 1f, packedLight, packedOverlay);
        emit(buf, m, n, quad[4], 0.0625, quad[5], 1f, 1f, packedLight, packedOverlay);
        emit(buf, m, n, quad[6], 0.0625, quad[7], 1f, 0f, packedLight, packedOverlay);
    }

    /** Arc segment for this cell: samples the master's turn circle across the cell. */
    private static void arcStrip(TileTCRail master, BlockPos cell, VertexConsumer buf,
                                 Matrix4f m, PoseStack.Pose n, int packedLight, int packedOverlay) {
        double r = master.arcR();
        double cx = master.arcCx();
        double cz = master.arcCz();
        double a0 = Math.atan2(cell.getZ() + 0.5 - cz, cell.getX() + 0.5 - cx);
        double half = 0.75 / r;
        int seg = 4;
        for (int s = 0; s < seg; s++) {
            double t0 = a0 - half + 2 * half * s / seg;
            double t1 = a0 - half + 2 * half * (s + 1) / seg;
            arcQuad(buf, m, n, cell, cx, cz, r, t0, (float) s / seg, packedLight, packedOverlay);
            arcQuad(buf, m, n, cell, cx, cz, r, t1, (float) (s + 1) / seg, packedLight, packedOverlay);
        }
    }

    private static void arcQuad(VertexConsumer buf, Matrix4f m, PoseStack.Pose n, BlockPos cell,
                                double cx, double cz, double r, double t, float v,
                                int packedLight, int packedOverlay) {
        // Emits outer/inner edge verts at angle t; paired calls form one quad.
        double cos = Math.cos(t), sin = Math.sin(t);
        double ox = cx + (r + 0.45) * cos - cell.getX();
        double oz = cz + (r + 0.45) * sin - cell.getZ();
        double ix = cx + (r - 0.45) * cos - cell.getX();
        double iz = cz + (r - 0.45) * sin - cell.getZ();
        emit(buf, m, n, ox, 0.0625, oz, 0f, v, packedLight, packedOverlay);
        emit(buf, m, n, ix, 0.0625, iz, 1f, v, packedLight, packedOverlay);
    }

    static TileTCRail masterOf(TileTCRail tile) {
        return tile;
    }

    static TileTCRail masterOfGag(TileTCRailGag tile) {
        if (tile.getLevel() != null
                && tile.getLevel().getBlockEntity(tile.origin()) instanceof TileTCRail master) {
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
            case 3 -> new double[] {0, hi, 1, hi, 1, lo, 0, lo};
            default -> new double[] {hi, 1, hi, 0, lo, 0, lo, 1};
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
