package com.syl.beams.registry;

import com.syl.beams.BeamsMod;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;

public final class BeamsCreativeTab {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BeamsMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BEAMS_TAB = TABS.register(
            "beams_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.beams"))
                    .icon(() -> new ItemStack(BeamsItems.getBeamItem("oak")))
                    .displayItems((params, output) -> {
                        for (String wood : BeamsItems.WOOD_TYPES) {
                            output.accept(BeamsItems.getBeamItem(wood));
                        }
                    })
                    .build()
    );

    private BeamsCreativeTab() {}
}
