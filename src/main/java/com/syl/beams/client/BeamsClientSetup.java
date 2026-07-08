package com.syl.beams.client;

import com.syl.beams.BeamsMod;
import com.syl.beams.client.renderer.beam.BeamBlockEntityRenderer;
import com.syl.beams.registry.BeamsBlockEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = BeamsMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BeamsClientSetup {

    private BeamsClientSetup() {}

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(BeamsBlockEntities.BEAM_ANCHOR.get(), BeamBlockEntityRenderer::new);
    }
}
