package com.syl.beams.registry;

import com.syl.beams.blocks.beam.BeamAnchorBlock;
import com.syl.beams.compat.sable.SableCompat;
import com.syl.beams.platform.PortMinecraft;
import com.syl.beams.platform.PortRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Supplier;

public final class BeamsBlocks {
    public static final Supplier<BeamAnchorBlock> BEAM_ANCHOR =
            PortRegistries.register(BuiltInRegistries.BLOCK, "beam_anchor", BeamsBlocks::createAnchor);

    private BeamsBlocks() {}

    public static void register() {}

    private static BeamAnchorBlock createAnchor() {
        var properties = BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .sound(SoundType.WOOD)
                .strength(2, 3)
                .noOcclusion()
                .noCollission()
                .isValidSpawn((state, level, pos, type) -> false)
                .isRedstoneConductor((state, level, pos) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .pushReaction(PushReaction.DESTROY);
        return SableCompat.createAnchorBlock(PortMinecraft.disableTerrainParticles(properties));
    }
}
