package com.syl.fachwerk.client.event;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.client.renderer.beam.BeamGhostRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = FachwerkMod.MOD_ID, value = Dist.CLIENT)
public final class NeoBeamClientEvents {
    private NeoBeamClientEvents() {}

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        BeamMiningHandler.tick();
    }

    @SubscribeEvent
    public static void onOutline(RenderHighlightEvent.Block event) {
        if (BeamHighlightRenderer.suppressOutline(event.getTarget().getBlockPos(),
                event.getDeltaTracker().getGameTimeDeltaPartialTick(true))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHud(RenderGuiEvent.Pre event) {
        BeamHighlightRenderer.updateCrosshair(event.getPartialTick().getGameTimeDeltaPartialTick(true));
    }

    @SubscribeEvent
    public static void onWorldRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        BeamHighlightRenderer.render(event.getPoseStack(), event.getCamera(), partial);
        BeamGhostRenderer.render(event.getPoseStack(), event.getCamera(), partial);
    }
}
