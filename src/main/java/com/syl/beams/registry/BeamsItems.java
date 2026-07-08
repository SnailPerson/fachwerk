package com.syl.beams.registry;

import com.syl.beams.BeamsMod;
import com.syl.beams.items.BeamItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BeamsItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(BeamsMod.MOD_ID);

    public static final String[] WOOD_TYPES = {
            "oak", "spruce", "birch", "jungle", "acacia",
            "dark_oak", "mangrove", "cherry", "crimson", "warped", "bamboo"
    };

    private static final Map<String, DeferredItem<BeamItem>> BEAM_ITEMS = new LinkedHashMap<>();

    static {
        for (String wood : WOOD_TYPES) {
            DeferredItem<BeamItem> item = ITEMS.register("beam_" + wood,
                    () -> new BeamItem(new Item.Properties().stacksTo(64), wood));
            BEAM_ITEMS.put(wood, item);
        }
    }

    public static Item getBeamItem(String woodType) {
        DeferredItem<BeamItem> item = BEAM_ITEMS.get(woodType);
        if (item != null) return item.get();

        Item modded = BeamsWoodTypeRegistry.getItem(woodType);
        if (modded != null) return modded;

        return BEAM_ITEMS.get("oak").get();
    }

    public static Item getOakBeamItem() {
        return BEAM_ITEMS.get("oak").get();
    }

    private BeamsItems() {}
}