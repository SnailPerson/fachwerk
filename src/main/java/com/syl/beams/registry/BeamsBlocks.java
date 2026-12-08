package com.syl.beams.registry;

import com.syl.beams.BeamsMod;
import com.syl.beams.blocks.beam.BeamAnchorBlock;
import com.syl.beams.compat.sable.SableCompat;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class BeamsBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(BeamsMod.MOD_ID);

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

    private BeamsBlocks() {}
}
