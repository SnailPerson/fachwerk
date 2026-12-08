package com.syl.fachwerk.attachment;

import com.syl.fachwerk.FachwerkMod;
import com.mojang.serialization.Codec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Optional;
import java.util.function.Supplier;

public final class FachwerkAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, FachwerkMod.CONTENT_NAMESPACE);

    private static final Codec<Optional<BeamPlacementData>> OPTIONAL_CODEC =
            Codec.optionalField("data", BeamPlacementData.CODEC, true).codec();

    public static final Supplier<AttachmentType<Optional<BeamPlacementData>>> BEAM_PLACEMENT =
            ATTACHMENT_TYPES.register("beam_placement", () ->
                    AttachmentType.builder(() -> Optional.<BeamPlacementData>empty())
                            .serialize(OPTIONAL_CODEC)
                            .copyOnDeath()
                            .build()
            );

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    private FachwerkAttachments() {}
}
