/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.renderer;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Baked 1.7.10 TMT train model. Geometry comes from {@code tools/convert_model.py},
 * which replicates {@code ModelRendererTurbo} quad-for-quad; this class only loads the
 * JSON and emits it. One instance per model asset, shared by all entities using it.
 */
public class TMTModel {

    private static final Map<ResourceLocation, TMTModel> CACHE = new ConcurrentHashMap<>();

    /** One texture group: null texture means the entity's active skin. */
    public record Group(String texture, List<Part> parts) {}

    public record Part(String name, List<float[]> verts, List<float[]> normals,
                       float[] pivot, float[][] basis, boolean glow) {
        boolean animated() {
            return pivot != null;
        }
    }

    private final List<Group> groups = new ArrayList<>();
    private float[] bounds;

    private TMTModel(JsonObject root) {
        for (var groupEl : root.getAsJsonArray("groups")) {
            var group = groupEl.getAsJsonObject();
            String texture = group.has("texture") && !group.get("texture").isJsonNull()
                ? group.get("texture").getAsString() : null;
            List<Part> parts = new ArrayList<>();
            for (var partEl : group.getAsJsonArray("parts")) {
                var part = partEl.getAsJsonObject();
                List<float[]> verts = new ArrayList<>();
                List<float[]> normals = new ArrayList<>();
                for (var quadEl : part.getAsJsonArray("quads")) {
                    var quad = quadEl.getAsJsonObject();
                    normals.add(toFloats(quad.getAsJsonArray("n"), 3));
                    var vertsEl = quad.getAsJsonArray("v");
                    if (vertsEl.size() != 4) throw new IllegalStateException("TMT quads must have exactly 4 verts, got " + vertsEl.size());
                    for (var vEl : vertsEl) {
                        verts.add(toFloats(vEl.getAsJsonArray(), 5));
                    }
                }
                float[] pivot = part.has("pivot") ? toFloats(part.getAsJsonArray("pivot"), 3) : null;
                float[][] basis = null;
                if (part.has("basis")) {
                    basis = new float[4][4];
                    var rows = part.getAsJsonArray("basis");
                    for (int r = 0; r < 4; r++) {
                        basis[r] = toFloats(rows.get(r).getAsJsonArray(), 4);
                    }
                }
                parts.add(new Part(part.get("name").getAsString(), verts, normals, pivot, basis,
                    part.has("glow") && part.get("glow").getAsBoolean()));
            }
            groups.add(new Group(texture, parts));
        }
        // Model-space AABB over all verts (animated parts at rest pose; pivots ignored).
        float minX = Float.POSITIVE_INFINITY, maxX = Float.NEGATIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
        float minZ = Float.POSITIVE_INFINITY, maxZ = Float.NEGATIVE_INFINITY;
        for (Group group : groups) {
            for (Part part : group.parts()) {
                for (float[] v : part.verts()) {
                    minX = Math.min(minX, v[0]); maxX = Math.max(maxX, v[0]);
                    minY = Math.min(minY, v[1]); maxY = Math.max(maxY, v[1]);
                    minZ = Math.min(minZ, v[2]); maxZ = Math.max(maxZ, v[2]);
                }
            }
        }
        this.bounds = new float[] {minX, maxX, minY, maxY, minZ, maxZ};
    }

    /** Lowest Y of the model AABB after scale then entity rotation (degrees {x,y,z}). */
    public float rotatedMinY(float[] rotDegrees, float[] scale) {
        var m = new org.joml.Matrix4f()
                .rotateX((float) Math.toRadians(rotDegrees[0]))
                .rotateY((float) Math.toRadians(rotDegrees[1]))
                .rotateZ((float) Math.toRadians(rotDegrees[2]));
        var v = new org.joml.Vector3f();
        float min = Float.POSITIVE_INFINITY;
        for (int i = 0; i < 8; i++) {
            v.set(((i & 1) == 0 ? bounds[0] : bounds[1]) * scale[0],
                    ((i & 2) == 0 ? bounds[2] : bounds[3]) * scale[1],
                    ((i & 4) == 0 ? bounds[4] : bounds[5]) * scale[2]);
            m.transformPosition(v);
            min = Math.min(min, v.y);
        }
        return min;
    }

    private static float[] toFloats(JsonArray arr, int n) {
        float[] out = new float[n];
        for (int i = 0; i < n; i++) {
            out[i] = arr.get(i).getAsFloat();
        }
        return out;
    }

    public static TMTModel get(ResourceLocation path) {
        return CACHE.computeIfAbsent(path, TMTModel::load);
    }

    private static TMTModel load(ResourceLocation path) {
        var manager = Minecraft.getInstance().getResourceManager();
        var found = manager.getResource(path);
        if (found.isEmpty()) {
            throw new IllegalStateException("missing TMT model asset: " + path);
        }
        try (var in = new InputStreamReader(found.get().open())) {
            return new TMTModel(JsonParser.parseReader(in).getAsJsonObject());
        } catch (Exception e) {
            throw new IllegalStateException("bad TMT model asset: " + path, e);
        }
    }

    public List<Group> groups() {
        return List.copyOf(groups);
    }

    /**
     * Emits one group. Animated parts (rotor, fans, valve gear) pose at runtime:
     * {@code angles} maps part name to degrees {x, y, z}; missing entries rest at 0.
     */
    public void renderGroup(Group group, PoseStack pose, VertexConsumer buf,
                            int packedLight, int packedOverlay,
                            Function<String, float[]> angles) {
        for (Part part : group.parts()) {
            if (part.animated()) {
                pose.pushPose();
                try {
                    if (part.basis() != null) {
                        pose.mulPose(new Matrix4f(
                            part.basis()[0][0], part.basis()[1][0], part.basis()[2][0], part.basis()[3][0],
                            part.basis()[0][1], part.basis()[1][1], part.basis()[2][1], part.basis()[3][1],
                            part.basis()[0][2], part.basis()[1][2], part.basis()[2][2], part.basis()[3][2],
                            part.basis()[0][3], part.basis()[1][3], part.basis()[2][3], part.basis()[3][3]));
                    }
                    pose.translate(part.pivot()[0], part.pivot()[1], part.pivot()[2]);
                    float[] a = angles.apply(part.name());
                    if (a != null && a.length >= 3) {
                        pose.mulPose(Axis.XP.rotationDegrees(a[0]));
                        pose.mulPose(Axis.YP.rotationDegrees(a[1]));
                        pose.mulPose(Axis.ZP.rotationDegrees(a[2]));
                    }
                    emit(part, pose, buf, packedLight, packedOverlay);
                } finally {
                    pose.popPose();
                }
            } else {
                emit(part, pose, buf, packedLight, packedOverlay);
            }
        }
    }

    private static void emit(Part part, PoseStack pose, VertexConsumer buf,
                             int packedLight, int packedOverlay) {
        int light = part.glow() ? 0xF000F0 : packedLight;
        Matrix4f m = pose.last().pose();
        var n = pose.last();
        for (int q = 0; q < part.normals().size(); q++) {
            float[] norm = part.normals().get(q);
            for (int k = 0; k < 4; k++) {
                float[] v = part.verts().get(q * 4 + k);
                buf.addVertex(m, v[0], v[1], v[2])
                    .setColor(0xFFFFFFFF).setUv(v[3], v[4])
                    .setOverlay(packedOverlay).setLight(light)
                    .setNormal(n, norm[0], norm[1], norm[2]);
            }
        }
    }
}
