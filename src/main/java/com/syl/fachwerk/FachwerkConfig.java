package com.syl.fachwerk;

import net.neoforged.neoforge.common.ModConfigSpec;

public class FachwerkConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue GHOST_PREVIEW;
    public static final ModConfigSpec.BooleanValue BEAM_PITCH_SOUND;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        GHOST_PREVIEW = builder
                .comment(
                        "If true, the beam preview shown while placing the second endpoint is a " +
                        "translucent 'ghost'. If false, the preview instead renders fully solid"
                )
                .define("ghostPreview", false);

        BEAM_PITCH_SOUND = builder
                .comment(
                        "If true, a pitched placement sound plays whenever a new beam segment is " +
                        "added to or removed from the placement preview. If false, this sound is disabled."
                )
                .define("beamPitchSound", true);

        SPEC = builder.build();
    }
}