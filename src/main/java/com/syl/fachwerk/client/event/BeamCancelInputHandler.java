package com.syl.fachwerk.client.event;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.attachment.FachwerkAttachments;
import com.syl.fachwerk.network.beam.BeamCancelPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = FachwerkMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class BeamCancelInputHandler {

    private BeamCancelInputHandler() {}

    @SubscribeEvent
    public static void onClickInput(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) return;

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        if (player.getData(FachwerkAttachments.BEAM_PLACEMENT).isEmpty()) return;

        event.setCanceled(true);
        event.setSwingHand(false);
        PacketDistributor.sendToServer(new BeamCancelPayload());
    }
}