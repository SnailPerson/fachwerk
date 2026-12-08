package com.syl.fachwerk.client;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.client.renderer.beam.BeamBlockEntityRenderer;
import com.syl.fachwerk.registry.FachwerkBlockEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = FachwerkMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FachwerkClientSetup {

    private FachwerkClientSetup() {}

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(FachwerkBlockEntities.BEAM_ANCHOR.get(), BeamBlockEntityRenderer::new);
    }
}
