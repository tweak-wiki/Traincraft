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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import traincraft.blocks.rail.TileTCCurvedRail;

/**
 * Renders {@link TileTCCurvedRail} as a stretched textured strip following the cubic-Bezier sub-arc
 * the block is responsible for. Each block subdivides its [tStart, tEnd] range into a handful of
 * micro-segments and emits a flat textured quad for each, so a chain of curved-rail blocks
 * collectively traces a smooth visual curve through the world.
 */
public class TileTCCurvedRailRenderer implements BlockEntityRenderer<TileTCCurvedRail> {

    /** How many sub-segments to draw per block. Higher = smoother visual curve at higher cost. */
    private static final int SEGMENTS_PER_BLOCK = 6;
    /** Half-width of the rendered rail strip in world units. */
    private static final double HALF_WIDTH = 0.45;
    /** Y offset above the curve's evaluated y so the strip clears the floor block. */
    private static final float Y_OFFSET = 0.0625f;
    /** Beyond this distance (blocks) the strip drops to 2 segments. */
    private static final double LOD_DISTANCE = 48.0;
    /** Point indices into the tile's 7-point cache for full and LOD detail. */
    private static final int[] FULL_DETAIL = {0, 1, 2, 3, 4, 5, 6};
    private static final int[] LOD_DETAIL = {0, 3, 6};

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("traincraft", "textures/block/rail_steel.png");
    /** Reused cutout state; NoCull so the strip is visible from below (slopes, underpasses). */
    private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(TEXTURE);

    public TileTCCurvedRailRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(TileTCCurvedRail tile, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        double tStart = tile.getTStart();
        double tEnd = tile.getTEnd();
        if (tile.getCurve() == null) return;
        if (tEnd - tStart < 1e-6) return;
        double[] pts = tile.stripPoints();

        // The PoseStack is already positioned at the block's lower corner. Curve points are in
        // world space; subtract the block origin to render in block-local coordinates.
        double ox = tile.getBlockPos().getX();
        double oy = tile.getBlockPos().getY();
        double oz = tile.getBlockPos().getZ();

        int[] idx = FULL_DETAIL;
        var cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double cx = cam.x - (ox + 0.5);
        double cy = cam.y - (oy + 0.5);
        double cz = cam.z - (oz + 0.5);
        if (cx * cx + cy * cy + cz * cz > LOD_DISTANCE * LOD_DISTANCE) {
            idx = LOD_DETAIL;
        }

        VertexConsumer buf = buffers.getBuffer(RENDER_TYPE);
        Matrix4f m = pose.last().pose();
        var n = pose.last();

        for (int s = 0; s < idx.length - 1; s++) {
            int a = idx[s] * 3;
            int b = idx[s + 1] * 3;
            double pAx = pts[a] - ox, pAy = pts[a + 1] - oy, pAz = pts[a + 2] - oz;
            double pBx = pts[b] - ox, pBy = pts[b + 1] - oy, pBz = pts[b + 2] - oz;

            // Right vector in the horizontal plane, perpendicular to the local tangent.
            double dx = pBx - pAx, dz = pBz - pAz;
            double dirLen = Math.sqrt(dx * dx + dz * dz);
            if (dirLen < 1e-6) continue;
            double rx = -dz / dirLen * HALF_WIDTH;
            double rz = dx / dirLen * HALF_WIDTH;

            float ay = (float) pAy + Y_OFFSET;
            float by = (float) pBy + Y_OFFSET;
            float v0 = (float) s / (idx.length - 1);
            float v1 = (float) (s + 1) / (idx.length - 1);

            // Tile the rail texture along the strip's length so connected segments line up.
            buf.addVertex(m, (float) (pAx + rx), ay, (float) (pAz + rz))
                .setColor(0xFFFFFFFF).setUv(0f, v0)
                .setOverlay(packedOverlay).setLight(packedLight)
                .setNormal(n, 0f, 1f, 0f);
            buf.addVertex(m, (float) (pBx + rx), by, (float) (pBz + rz))
                .setColor(0xFFFFFFFF).setUv(0f, v1)
                .setOverlay(packedOverlay).setLight(packedLight)
                .setNormal(n, 0f, 1f, 0f);
            buf.addVertex(m, (float) (pBx - rx), by, (float) (pBz - rz))
                .setColor(0xFFFFFFFF).setUv(1f, v1)
                .setOverlay(packedOverlay).setLight(packedLight)
                .setNormal(n, 0f, 1f, 0f);
            buf.addVertex(m, (float) (pAx - rx), ay, (float) (pAz - rz))
                .setColor(0xFFFFFFFF).setUv(1f, v0)
                .setOverlay(packedOverlay).setLight(packedLight)
                .setNormal(n, 0f, 1f, 0f);
        }
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
