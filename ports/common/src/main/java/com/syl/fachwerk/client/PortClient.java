package com.syl.fachwerk.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.syl.fachwerk.client.event.BeamHighlightRenderer;
import com.syl.fachwerk.client.renderer.beam.BeamGhostRenderer;
import com.syl.fachwerk.network.PortNetwork;
import com.syl.fachwerk.platform.BeamRuntime;
import com.syl.fachwerk.targeting.BeamTargeting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

public final class PortClient {
    private PortClient() {}

    public static boolean attack() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.player.isSpectator()) return false;
        if (BeamRuntime.pending(client.player).isPresent()) {
            PortNetwork.requestCancel();
            return true;
        }
        if (!isTargetingBeam()) return false;
        if (client.player.isCreative()) {
            client.player.swing(InteractionHand.MAIN_HAND);
            PortNetwork.requestBreak();
        }
        return true;
    }

    public static boolean isTargetingBeam() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.player.isSpectator()) return false;
        Vec3 start = client.player.getEyePosition();
        Vec3 end = start.add(client.player.getViewVector(1).scale(BeamRuntime.reach(client.player)));
        return BeamTargeting.findClient(client.level, start, end).isPresent();
    }

    public static void render(PoseStack poseStack, Camera camera, float partialTick) {
        if (poseStack == null) return;
        BeamHighlightRenderer.render(poseStack, camera, partialTick);
        BeamGhostRenderer.render(poseStack, camera, partialTick);
    }
}
