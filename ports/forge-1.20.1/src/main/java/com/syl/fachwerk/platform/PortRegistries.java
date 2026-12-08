package com.syl.fachwerk.platform;

import com.syl.fachwerk.FachwerkMod;
import net.minecraft.core.Registry;
import net.minecraftforge.fml.ModList;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class PortRegistries {
    private static final Map<ResourceKey<?>, DeferredRegister<?>> REGISTERS = new LinkedHashMap<>();

    private PortRegistries() {}

    public static boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @SuppressWarnings("unchecked")
    public static <T, I extends T> Supplier<I> register(Registry<T> registry, String name, Supplier<I> factory) {
        var entries = (DeferredRegister<T>) REGISTERS.computeIfAbsent(registry.key(), ignored ->
                DeferredRegister.create(registry.key(), FachwerkMod.CONTENT_NAMESPACE));
        return entries.register(name, factory);
    }

    public static void attach(IEventBus bus) {
        REGISTERS.values().forEach(register -> register.register(bus));
    }
}
