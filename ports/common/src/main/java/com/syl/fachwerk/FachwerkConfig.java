package com.syl.fachwerk;

import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.function.Supplier;

public final class FachwerkConfig {
    private static volatile boolean ghostPreview;
    private static volatile boolean beamPitchSound = true;
    public static final Supplier<Boolean> GHOST_PREVIEW = () -> ghostPreview;
    public static final Supplier<Boolean> BEAM_PITCH_SOUND = () -> beamPitchSound;

    private FachwerkConfig() {}

    public static void loadClient(Path configDir) {
        Path config = configDir.resolve("beams-client.properties");
        Properties values = new Properties();
        try {
            if (Files.exists(config)) {
                try (var reader = Files.newBufferedReader(config)) {
                    values.load(reader);
                }
            } else {
                Files.createDirectories(configDir);
                values.setProperty("ghostPreview", "false");
                values.setProperty("beamPitchSound", "true");
                try (var writer = Files.newBufferedWriter(config)) {
                    values.store(writer, "Fachwerk client settings");
                }
            }
            ghostPreview = Boolean.parseBoolean(values.getProperty("ghostPreview", "false"));
            beamPitchSound = Boolean.parseBoolean(values.getProperty("beamPitchSound", "true"));
        } catch (IOException e) {
            LoggerFactory.getLogger(FachwerkMod.MOD_ID).warn("Could not load client config {}", config, e);
        }
    }
}
