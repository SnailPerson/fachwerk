package com.syl.fachwerk.registry;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import com.syl.fachwerk.compat.sable.SableCompat;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FachwerkBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(FachwerkMod.CONTENT_NAMESPACE);

    public static final DeferredBlock<BeamAnchorBlock> BEAM_ANCHOR = BLOCKS.register(
            "beam_anchor",
            () -> SableCompat.isLoaded()
                    ? SableCompat.createAnchorBlock(beamAnchorProperties())
                    : new BeamAnchorBlock(beamAnchorProperties())
    );

    private static BlockBehaviour.Properties beamAnchorProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .sound(SoundType.WOOD)
                .strength(2.0F, 3.0F)
                .noOcclusion()
                .noCollission()
                .noTerrainParticles()
                .isValidSpawn((state, level, pos, type) -> false)
                .isRedstoneConductor((state, level, pos) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY);
    }

    private FachwerkBlocks() {}
}
