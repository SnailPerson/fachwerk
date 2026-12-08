package com.syl.beams.forge;

import com.syl.beams.BeamsConfig;
import com.syl.beams.BeamsMod;
import com.syl.beams.attachment.BeamPlacementData;
import com.syl.beams.client.PortClient;
import com.syl.beams.client.event.BeamHighlightRenderer;
import com.syl.beams.client.event.BeamMiningHandler;
import com.syl.beams.client.renderer.beam.BeamBlockEntityRenderer;
import com.syl.beams.platform.BeamRuntime;
import com.syl.beams.registry.BeamsBlockEntities;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

import java.util.Optional;

@Mod.EventBusSubscriber(modid = BeamsMod.MOD_ID, value = Dist.CLIENT)
public final class BeamsForgeClient {
    private BeamsForgeClient() {}

    @Mod.EventBusSubscriber(modid = BeamsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Setup {
        private Setup() {}

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            BeamsConfig.loadClient(FMLPaths.CONFIGDIR.get());
            event.registerBlockEntityRenderer(BeamsBlockEntities.BEAM_ANCHOR.get(), BeamBlockEntityRenderer::new);
        }

        @SubscribeEvent
        public static void reload(TextureStitchEvent.Post event) {
            BeamBlockEntityRenderer.invalidateAllCaches();
        }
    }

    @SubscribeEvent
    public static void attack(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isAttack() && PortClient.attack()) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) BeamMiningHandler.tick();
    }

    @SubscribeEvent
    public static void outline(RenderHighlightEvent.Block event) {
        if (BeamHighlightRenderer.suppressOutline(event.getTarget().getBlockPos(), event.getPartialTick())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            PortClient.render(event.getPoseStack(), event.getCamera(), event.getPartialTick());
        }
    }

    public static void applyPlacement(Optional<BeamPlacementData> placement) {
        var player = Minecraft.getInstance().player;
        if (player != null) BeamRuntime.applyPending(player, placement);
    }
}
