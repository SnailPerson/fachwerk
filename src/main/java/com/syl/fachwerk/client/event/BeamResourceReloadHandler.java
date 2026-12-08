package com.syl.fachwerk.client.event;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.client.renderer.beam.BeamBlockEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;

@EventBusSubscriber(modid = FachwerkMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BeamResourceReloadHandler {

    private BeamResourceReloadHandler() {}

    @SubscribeEvent
    public static void onAtlasStitched(TextureAtlasStitchedEvent event) {
        if (!event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) return;
        BeamBlockEntityRenderer.invalidateAllCaches();
    }
}