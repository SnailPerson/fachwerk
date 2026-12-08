package com.syl.fachwerk.registry;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.items.BeamItem;
import com.syl.fachwerk.items.BeamMaterial;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FachwerkItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(FachwerkMod.CONTENT_NAMESPACE);

    public static final TagKey<Item> NORMAL_BEAMS =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(FachwerkMod.CONTENT_NAMESPACE, "beams"));

    public static final String[] WOOD_TYPES = {
            "oak", "spruce", "birch", "jungle", "acacia",
            "dark_oak", "mangrove", "cherry", "crimson", "warped", "bamboo"
    };

    private static final Map<BeamMaterial, DeferredItem<BeamItem>> BEAM_ITEMS = new LinkedHashMap<>();

    static {
        for (String wood : WOOD_TYPES) {
            register("beam_" + wood, new BeamMaterial(wood, false));
            register("log_beam_" + wood, new BeamMaterial(wood, true));
            register("stripped_log_beam_" + wood, new BeamMaterial(wood, true, true));
        }
    }

    private static void register(String id, BeamMaterial material) {
        BEAM_ITEMS.put(material, ITEMS.register(id, () -> new BeamItem(new Item.Properties(), material)));
    }

    public static BeamItem getBeamItem(BeamMaterial material) {
        DeferredItem<BeamItem> item = BEAM_ITEMS.get(material);
        if (item != null) return item.get();

        BeamItem modded = FachwerkWoodTypeRegistry.getItem(material);
        if (modded != null) return modded;

        return BEAM_ITEMS.get(new BeamMaterial("oak", material.log(), material.stripped())).get();
    }

    public static void addToCreativeTab(net.minecraft.world.item.CreativeModeTab.Output output) {
        BEAM_ITEMS.values().forEach(item -> output.accept(item.get()));
    }

    private FachwerkItems() {}
}
