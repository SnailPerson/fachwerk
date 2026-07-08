package com.syl.beams.client.event;

import com.syl.beams.BeamsMod;
import com.syl.beams.attachment.BeamsAttachments;
import com.syl.beams.network.beam.BeamBreakRequestPayload;
import com.syl.beams.targeting.BeamTargeting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = BeamsMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class BeamMiningHandler {

    private BeamMiningHandler() {}

    private static BlockPos targetPos = null;
    private static int targetLinkId = -1;
    private static float progress = 0.0F;
    private static int ticks = 0;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Level level = mc.level;

        if (player == null || level == null || player.isCreative()) {
            reset(level, player);
            return;
        }

        if (player.getData(BeamsAttachments.BEAM_PLACEMENT).isPresent()) {
            reset(level, player);
            return;
        }

        if (!mc.options.keyAttack.isDown()) {
            reset(level, player);
            return;
        }

        Vec3 rayOrigin = player.getEyePosition(1.0F);
        Vec3 rayLook = player.getViewVector(1.0F);
        double reach = player.blockInteractionRange();
        Vec3 rayEnd = rayOrigin.add(rayLook.scale(reach));

        var found = BeamTargeting.findClient(level, rayOrigin, rayEnd);
        if (found.isEmpty()) {
            reset(level, player);
            return;
        }

        BeamTargeting.Result result = found.get();
        if (!result.pos().equals(targetPos) || result.link().id != targetLinkId) {
            reset(level, player);
            targetPos = result.pos();
            targetLinkId = result.link().id;
        }

        BlockState state = level.getBlockState(targetPos);
        if (state.isAir()) {
            reset(level, player);
            return;
        }

        progress += state.getDestroyProgress(player, level, targetPos);

        if (ticks % 4 == 0) {
            SoundType soundType = state.getSoundType();
            mc.getSoundManager().play(new SimpleSoundInstance(
                    soundType.getHitSound(), SoundSource.BLOCKS,
                    (soundType.getVolume() + 1.0F) / 8.0F, soundType.getPitch() * 0.5F,
                    SoundInstance.createUnseededRandom(), targetPos));
        }
        ticks++;

        player.swing(InteractionHand.MAIN_HAND);

        level.destroyBlockProgress(player.getId(), targetPos, (int) (progress * 10.0F) - 1);

        if (progress >= 1.0F) {
            PacketDistributor.sendToServer(new BeamBreakRequestPayload());
            reset(level, player);
        }
    }

    private static void reset(Level level, LocalPlayer player) {
        if (targetPos != null && level != null && player != null) {
            level.destroyBlockProgress(player.getId(), targetPos, -1);
        }
        targetPos = null;
        targetLinkId = -1;
        progress = 0.0F;
        ticks = 0;
    }
}