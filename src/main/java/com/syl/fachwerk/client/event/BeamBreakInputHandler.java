package com.syl.fachwerk.client.event;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.attachment.FachwerkAttachments;
import com.syl.fachwerk.targeting.BeamTargeting;
import com.syl.fachwerk.network.beam.BeamBreakRequestPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = FachwerkMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class BeamBreakInputHandler {

    private BeamBreakInputHandler() {}

    @SubscribeEvent
    public static void onClickInput(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) return;

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        if (player.getData(FachwerkAttachments.BEAM_PLACEMENT).isPresent()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(true);
        Vec3 rayOrigin = player.getEyePosition(partialTick);
        Vec3 rayLook = player.getViewVector(partialTick);
        double reach = player.blockInteractionRange();
        Vec3 rayEnd = rayOrigin.add(rayLook.scale(reach));

        if (BeamTargeting.findClient(mc.level, rayOrigin, rayEnd).isEmpty()) return;

        event.setCanceled(true);
        event.setSwingHand(true);

        if (player.isCreative()) {
            PacketDistributor.sendToServer(new BeamBreakRequestPayload());
        }
    }
}