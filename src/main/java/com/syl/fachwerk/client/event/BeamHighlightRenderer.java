package com.syl.fachwerk.client.event;

import com.syl.fachwerk.blockentities.BeamBlockEntity;
import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import com.syl.fachwerk.client.renderer.beam.BeamGeometry;
import com.syl.fachwerk.compat.sable.SableCompat;
import com.syl.fachwerk.compat.sable.SableRayCompat;
import com.syl.fachwerk.targeting.BeamTargeting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.syl.fachwerk.platform.BeamRuntime;
import com.syl.fachwerk.platform.BeamVertices;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class BeamHighlightRenderer {

    private BeamHighlightRenderer() {}

    private static final int OUTLINE_R = 0, OUTLINE_G = 0, OUTLINE_B = 0, OUTLINE_A = 102;

    private static final float OUTLINE_SCALE = 1.001f;

    public static boolean suppressOutline(BlockPos pos, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return false;
        return mc.level.getBlockState(pos).getBlock() instanceof BeamAnchorBlock
                || beamTargetedByOwnRaycast(mc.level, mc.player, partialTick);
    }

    private static boolean beamTargetedByOwnRaycast(Level level, Player player, float partialTick) {
        Vec3 rayOrigin = player.getEyePosition(partialTick);
        Vec3 rayLook = player.getViewVector(partialTick);
        double reach = BeamRuntime.reach(player);
        Vec3 rayEnd = rayOrigin.add(rayLook.scale(reach));
        return BeamTargeting.findClient(level, rayOrigin, rayEnd).isPresent();
    }

    public static void updateCrosshair(float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        Player player = mc.player;
        if (level == null || player == null) return;

        Vec3 rayOrigin = player.getEyePosition(partialTick);
        Vec3 rayLook = player.getViewVector(partialTick);
        double reach = BeamRuntime.reach(player);
        Vec3 rayEnd = rayOrigin.add(rayLook.scale(reach));

        Optional<BeamTargeting.Result> found = BeamTargeting.findClient(level, rayOrigin, rayEnd);
        if (found.isEmpty()) return;

        Direction face = Direction.getNearest((float) -rayLook.x, (float) -rayLook.y, (float) -rayLook.z);
        mc.hitResult = new BlockHitResult(found.get().hitPoint(), face, found.get().pos(), false);
    }

    public static void render(PoseStack poseStack, Camera camera, float partialTick) {

        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null || mc.player == null) return;
        if (mc.options.hideGui || mc.player.isSpectator()) return;


        Vec3 rayOrigin = mc.player.getEyePosition(partialTick);
        Vec3 rayLook = mc.player.getViewVector(partialTick);
        double reach = BeamRuntime.reach(mc.player);
        Vec3 rayEnd = rayOrigin.add(rayLook.scale(reach));

        Optional<BeamTargeting.Result> found = BeamTargeting.findClient(level, rayOrigin, rayEnd);
        if (found.isEmpty()) return;

        BeamBlockEntity.BeamLink targeted = found.get().link();
        if (targeted.otherVec == null) return;

        Vec3 start = targeted.isStart ? targeted.selfVec : targeted.otherVec;
        Vec3 end = targeted.isStart ? targeted.otherVec : targeted.selfVec;

        if (SableCompat.isLoaded()) {
            BlockPos beamPos = found.get().pos();
            start = SableRayCompat.toRenderSpace(level, beamPos, partialTick, start);
            end = SableRayCompat.toRenderSpace(level, beamPos, partialTick, end);
        }

        BeamGeometry.Corners corners = BeamGeometry.computeCorners(start, end, targeted.material.width(), OUTLINE_SCALE);
        if (corners == null) return;

        Vec3 cam = camera.getPosition();

        poseStack.pushPose();
        poseStack.translate(-cam.x, -cam.y, -cam.z);

        RenderType renderType = RenderType.lines();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(renderType);

        renderOutlineBox(poseStack, consumer, corners);

        buffers.endBatch(renderType);
        poseStack.popPose();
    }

    private static void renderOutlineBox(PoseStack poseStack, VertexConsumer consumer, BeamGeometry.Corners c) {
        PoseStack.Pose pose = poseStack.last();

        edge(consumer, pose, c.startBL(), c.startBR());
        edge(consumer, pose, c.startBR(), c.startTR());
        edge(consumer, pose, c.startTR(), c.startTL());
        edge(consumer, pose, c.startTL(), c.startBL());

        edge(consumer, pose, c.endBL(), c.endBR());
        edge(consumer, pose, c.endBR(), c.endTR());
        edge(consumer, pose, c.endTR(), c.endTL());
        edge(consumer, pose, c.endTL(), c.endBL());

        edge(consumer, pose, c.startBL(), c.endBL());
        edge(consumer, pose, c.startBR(), c.endBR());
        edge(consumer, pose, c.startTR(), c.endTR());
        edge(consumer, pose, c.startTL(), c.endTL());
    }

    private static void edge(VertexConsumer consumer, PoseStack.Pose pose, Vec3 a, Vec3 b) {
        float dx = (float) (b.x - a.x);
        float dy = (float) (b.y - a.y);
        float dz = (float) (b.z - a.z);
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len > 1.0e-6f) {
            dx /= len; dy /= len; dz /= len;
        }

        BeamVertices.line(consumer, pose, a, OUTLINE_R, OUTLINE_G, OUTLINE_B, OUTLINE_A, dx, dy, dz);
        BeamVertices.line(consumer, pose, b, OUTLINE_R, OUTLINE_G, OUTLINE_B, OUTLINE_A, dx, dy, dz);
    }
}
