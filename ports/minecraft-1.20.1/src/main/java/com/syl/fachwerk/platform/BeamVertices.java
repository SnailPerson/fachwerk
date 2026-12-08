package com.syl.fachwerk.platform;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

public final class BeamVertices {
    private BeamVertices() {}

    public static void face(VertexConsumer consumer, PoseStack.Pose pose, Vec3 point,
                            int r, int g, int b, int a, float u, float v, int light,
                            float nx, float ny, float nz) {
        consumer.vertex(pose.pose(), (float) point.x, (float) point.y, (float) point.z)
                .color(r, g, b, a)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(pose.normal(), nx, ny, nz)
                .endVertex();
    }

    public static void line(VertexConsumer consumer, PoseStack.Pose pose, Vec3 point,
                            int r, int g, int b, int a, float nx, float ny, float nz) {
        consumer.vertex(pose.pose(), (float) point.x, (float) point.y, (float) point.z)
                .color(r, g, b, a)
                .normal(pose.normal(), nx, ny, nz)
                .endVertex();
    }
}
