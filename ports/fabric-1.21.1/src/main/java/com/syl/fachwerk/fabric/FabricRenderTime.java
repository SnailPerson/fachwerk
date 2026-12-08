package com.syl.fachwerk.fabric;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;

final class FabricRenderTime {
    private FabricRenderTime() {}

    static float partial(WorldRenderContext context) {
        return context.tickCounter().getGameTimeDeltaPartialTick(true);
    }
}
