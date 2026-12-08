package com.syl.fachwerk.registry;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.items.BeamMaterial;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;

public final class FachwerkCreativeTab {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FachwerkMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BEAMS_TAB = TABS.register(
            "beams_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.fachwerk"))
                    .icon(() -> new ItemStack(FachwerkItems.getBeamItem(new BeamMaterial("oak", false))))
                    .displayItems((params, output) -> FachwerkItems.addToCreativeTab(output))
                    .build()
    );

    private FachwerkCreativeTab() {}
}
