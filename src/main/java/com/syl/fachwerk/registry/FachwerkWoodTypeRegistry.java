package com.syl.fachwerk.registry;

import com.syl.fachwerk.items.BeamItem;
import com.syl.fachwerk.items.BeamMaterial;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FachwerkWoodTypeRegistry {
    public record Textures(ResourceLocation side, ResourceLocation end) {}

    private record Entry(BeamItem beamItem, Block source, Textures textures) {}

    private static final Map<BeamMaterial, Entry> ENTRIES = new ConcurrentHashMap<>();

    public static void register(BeamItem item, Block source) {
        BeamMaterial material = item.material();
        ENTRIES.putIfAbsent(material, new Entry(item, source, defaultTextures(source, material.log())));
    }

    public static void registerResolved(BeamItem item, Block source, Textures textures) {
        ENTRIES.put(item.material(), new Entry(item, source, textures));
    }

    public static BeamItem getItem(BeamMaterial material) {
        Entry entry = ENTRIES.get(material);
        return entry == null ? null : entry.beamItem();
    }

    public static Block getSourceBlock(BeamMaterial material) {
        Entry entry = ENTRIES.get(material);
        return entry == null ? vanillaSource(material) : entry.source();
    }

    public static Textures getTextures(BeamMaterial material) {
        Entry entry = ENTRIES.get(material);
        return entry == null ? defaultTextures(vanillaSource(material), material.log()) : entry.textures();
    }

    public static Textures defaultTextures(Block source, boolean log) {
        ResourceLocation side = BuiltInRegistries.BLOCK.getKey(source).withPrefix("block/");
        return new Textures(side, log ? side.withSuffix("_top") : side);
    }

    private static Block vanillaSource(BeamMaterial material) {
        String wood = material.woodType();
        String path = material.log() ? switch (wood) {
            case "crimson", "warped" -> wood + "_stem";
            case "bamboo" -> "bamboo_block";
            default -> wood + "_log";
        } : wood + "_planks";

        if (material.stripped()) path = "stripped_" + path;
        Block fallback = material.stripped() ? Blocks.STRIPPED_OAK_LOG : material.log() ? Blocks.OAK_LOG : Blocks.OAK_PLANKS;
        ResourceLocation id = ResourceLocation.tryBuild(ResourceLocation.DEFAULT_NAMESPACE, path);
        return id == null ? fallback : BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    private FachwerkWoodTypeRegistry() {}
}
