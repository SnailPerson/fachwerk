package com.syl.beams.client.event;

import com.syl.beams.BeamsMod;
import com.syl.beams.blockentities.BeamBlockEntity;
import com.syl.beams.blocks.beam.BeamAnchorBlock;
import com.syl.beams.client.renderer.beam.BeamGeometry;
import com.syl.beams.compat.sable.SableCompat;
import com.syl.beams.compat.sable.SableRayCompat;
import com.syl.beams.targeting.BeamTargeting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.Optional;

@EventBusSubscriber(modid = BeamsMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class BeamHighlightRenderer {

    private BeamHighlightRenderer() {}

    private static final int OUTLINE_R = 0, OUTLINE_G = 0, OUTLINE_B = 0, OUTLINE_A = 102;

    private static final float OUTLINE_SCALE = 1.001f;

    @SubscribeEvent
    public static void onRenderBlockHighlight(RenderHighlightEvent.Block event) {
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        Player player = mc.player;
        if (level == null || player == null) return;

        BlockPos pos = event.getTarget().getBlockPos();
        if (level.getBlockState(pos).getBlock() instanceof BeamAnchorBlock) {
            event.setCanceled(true);
            return;
        }

        if (beamTargetedByOwnRaycast(level, player, event.getDeltaTracker().getGameTimeDeltaPartialTick(true))) {
            event.setCanceled(true);
        }
    }

    private static boolean beamTargetedByOwnRaycast(Level level, Player player, float partialTick) {
        Vec3 rayOrigin = player.getEyePosition(partialTick);
        Vec3 rayLook = player.getViewVector(partialTick);
        double reach = player.blockInteractionRange();
        Vec3 rayEnd = rayOrigin.add(rayLook.scale(reach));
        return BeamTargeting.findClient(level, rayOrigin, rayEnd).isPresent();
    }

    @SubscribeEvent
    public static void onRenderGuiPre(net.neoforged.neoforge.client.event.RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        Player player = mc.player;
        if (level == null || player == null) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 rayOrigin = player.getEyePosition(partialTick);
        Vec3 rayLook = player.getViewVector(partialTick);
        double reach = player.blockInteractionRange();
        Vec3 rayEnd = rayOrigin.add(rayLook.scale(reach));

        Optional<BeamTargeting.Result> found = BeamTargeting.findClient(level, rayOrigin, rayEnd);
        if (found.isEmpty()) return;

        Direction face = Direction.getNearest(-rayLook.x, -rayLook.y, -rayLook.z);
        mc.hitResult = new BlockHitResult(found.get().hitPoint(), face, found.get().pos(), false);
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;

        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null || mc.player == null) return;
        if (mc.options.hideGui || mc.player.isSpectator()) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);

        Vec3 rayOrigin = mc.player.getEyePosition(partialTick);
        Vec3 rayLook = mc.player.getViewVector(partialTick);
        double reach = mc.player.blockInteractionRange();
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

        Vec3 cam = event.getCamera().getPosition();

        PoseStack poseStack = event.getPoseStack();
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

        consumer.addVertex(pose, (float) a.x, (float) a.y, (float) a.z)
                .setColor(OUTLINE_R, OUTLINE_G, OUTLINE_B, OUTLINE_A)
                .setNormal(pose, dx, dy, dz);
        consumer.addVertex(pose, (float) b.x, (float) b.y, (float) b.z)
                .setColor(OUTLINE_R, OUTLINE_G, OUTLINE_B, OUTLINE_A)
                .setNormal(pose, dx, dy, dz);
    }
}
