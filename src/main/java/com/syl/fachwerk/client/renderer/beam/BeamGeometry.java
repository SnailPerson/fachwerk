package com.syl.fachwerk.client.renderer.beam;

import com.syl.fachwerk.items.BeamMaterial;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class BeamGeometry {
    private BeamGeometry() {}

    public record Quad(Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3,
                       float[] uv0, float[] uv1, float[] uv2, float[] uv3, boolean end) {}

    public record Corners(Vec3 startBL, Vec3 startBR, Vec3 startTR, Vec3 startTL,
                          Vec3 endBL, Vec3 endBR, Vec3 endTR, Vec3 endTL) {}

    public static Corners computeCorners(Vec3 start, Vec3 end, float width, float scale) {
        Vec3 delta = end.subtract(start);
        double length = delta.length();
        if (length < 1e-6) return null;
        return computeCorners(start, end, delta.scale(1.0 / length), width * scale / 2f);
    }

    private static Corners computeCorners(Vec3 start, Vec3 end, Vec3 axis, float halfWidth) {
        Vec3 worldUp = Math.abs(axis.y) > 0.99 ? new Vec3(0, 0, 1) : new Vec3(0, 1, 0);
        Vec3 right = axis.cross(worldUp).normalize().scale(halfWidth);
        Vec3 up = right.cross(axis).normalize().scale(halfWidth);

        Vec3 bl = right.add(up).scale(-1);
        Vec3 br = right.subtract(up);
        Vec3 tr = right.add(up);
        Vec3 tl = up.subtract(right);

        return new Corners(start.add(bl), start.add(br), start.add(tr), start.add(tl),
                end.add(bl), end.add(br), end.add(tr), end.add(tl));
    }

    public static List<Quad> buildQuads(Vec3 start, Vec3 end, BeamMaterial material) {
        Vec3 delta = end.subtract(start);
        double length = delta.length();
        if (length < 1e-6) return List.of();
        Vec3 axis = delta.scale(1.0 / length);
        Corners corners = computeCorners(start, end, axis, material.width() / 2f);
        List<Quad> quads = new ArrayList<>();

        float[] uv0 = endUv(material, 0, 1);
        float[] uv1 = endUv(material, 1, 1);
        float[] uv2 = endUv(material, 1, 0);
        float[] uv3 = endUv(material, 0, 0);

        quads.add(new Quad(corners.startBL(), corners.startBR(), corners.startTR(), corners.startTL(),
                uv0, uv1, uv2, uv3, true));
        quads.add(new Quad(corners.endTL(), corners.endTR(), corners.endBR(), corners.endBL(),
                uv0, uv1, uv2, uv3, true));

        for (int i = 0; i < length - 1e-4; i++) {
            double segmentLength = Math.min(1.0, length - i);
            Vec3 from = axis.scale(i);
            Vec3 to = axis.scale(i + segmentLength);
            addSides(quads, material, corners, from, to, (float) segmentLength);
        }
        return quads;
    }

    private static void addSides(List<Quad> quads, BeamMaterial material, Corners corners,
                                 Vec3 from, Vec3 to, float length) {
        Vec3 startBL = corners.startBL().add(from);
        Vec3 startBR = corners.startBR().add(from);
        Vec3 startTR = corners.startTR().add(from);
        Vec3 startTL = corners.startTL().add(from);
        Vec3 endBL = corners.startBL().add(to);
        Vec3 endBR = corners.startBR().add(to);
        Vec3 endTR = corners.startTR().add(to);
        Vec3 endTL = corners.startTL().add(to);

        quads.add(new Quad(endBL, endBR, startBR, startBL,
                sideUv(material, 0, length, 0), sideUv(material, 1, length, 0),
                sideUv(material, 1, 0, 0), sideUv(material, 0, 0, 0), false));
        quads.add(new Quad(startTL, startTR, endTR, endTL,
                sideUv(material, 0, 0, 1), sideUv(material, 1, 0, 1),
                sideUv(material, 1, length, 1), sideUv(material, 0, length, 1), false));
        quads.add(new Quad(startBL, startTL, endTL, endBL,
                sideUv(material, 0, 0, 2), sideUv(material, 1, 0, 2),
                sideUv(material, 1, length, 2), sideUv(material, 0, length, 2), false));
        quads.add(new Quad(endBR, endTR, startTR, startBR,
                sideUv(material, 0, length, 3), sideUv(material, 1, length, 3),
                sideUv(material, 1, 0, 3), sideUv(material, 0, 0, 3), false));
    }

    private static float[] sideUv(BeamMaterial material, float across, float along, int quarter) {
        if (material.log()) {
            return new float[]{0.25f + (1f - across) * 0.5f, along};
        }
        return new float[]{along, (quarter + 1f - across) * 0.25f};
    }

    private static float[] endUv(BeamMaterial material, float u, float v) {
        if (material.log()) {
            return new float[]{0.25f + u * 0.5f, 0.25f + v * 0.5f};
        }
        return new float[]{v * 0.25f, u * 0.25f};
    }
}
