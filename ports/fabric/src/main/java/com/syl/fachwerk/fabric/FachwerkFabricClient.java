package com.syl.fachwerk.fabric;

import com.syl.fachwerk.FachwerkConfig;
import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.client.PortClient;
import com.syl.fachwerk.client.event.BeamHighlightRenderer;
import com.syl.fachwerk.client.event.BeamMiningHandler;
import com.syl.fachwerk.client.renderer.beam.BeamBlockEntityRenderer;
import com.syl.fachwerk.network.PortNetwork;
import com.syl.fachwerk.registry.FachwerkBlockEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.BlockHitResult;

public final class FachwerkFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FachwerkConfig.loadClient(FabricLoader.getInstance().getConfigDir());
        PortNetwork.registerClient();
        BlockEntityRendererRegistry.register(FachwerkBlockEntities.BEAM_ANCHOR.get(), BeamBlockEntityRenderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(client -> BeamMiningHandler.tick());
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, hit) ->
                !(hit instanceof BlockHitResult block) || !BeamHighlightRenderer.suppressOutline(
                        block.getBlockPos(), FabricRenderTime.partial(context)));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context ->
                PortClient.render(context.matrixStack(), context.camera(), FabricRenderTime.partial(context)));
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() {
                return ResourceLocation.tryParse(FachwerkMod.MOD_ID + ":render_cache");
            }

            @Override
            public void onResourceManagerReload(ResourceManager manager) {
                Minecraft.getInstance().execute(BeamBlockEntityRenderer::invalidateAllCaches);
            }
        });
    }
}
