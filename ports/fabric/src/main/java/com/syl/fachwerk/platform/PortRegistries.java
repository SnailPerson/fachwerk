package com.syl.fachwerk.platform;

import com.syl.fachwerk.FachwerkMod;
import net.minecraft.core.Registry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

public final class PortRegistries {
    private PortRegistries() {}

    public static boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    public static <T, I extends T> Supplier<I> register(Registry<T> registry, String name, Supplier<I> factory) {
        I value = Registry.register(registry, ResourceLocation.tryParse(FachwerkMod.CONTENT_NAMESPACE + ":" + name), factory.get());
        return () -> value;
    }
}
