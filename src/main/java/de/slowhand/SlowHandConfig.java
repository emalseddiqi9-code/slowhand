package de.slowhand;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Liest config/slowhand.properties (wird beim ersten Start automatisch angelegt). */
public final class SlowHandConfig {

    private static final float DEFAULT_FACTOR = 2.5f;
    private static volatile boolean loaded;
    private static volatile float factor = DEFAULT_FACTOR;

    private SlowHandConfig() {
    }

    public static float factor() {
        if (!loaded) {
            load();
        }
        return factor;
    }

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        Path file = FabricLoader.getInstance().getConfigDir().resolve("slowhand.properties");
        Properties props = new Properties();
        try {
            if (Files.exists(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    props.load(in);
                }
            } else {
                props.setProperty("factor", String.valueOf(DEFAULT_FACTOR));
                try (OutputStream out = Files.newOutputStream(file)) {
                    props.store(out, "SlowHand: Faktor 1.0 = normal, 2.0 = doppelt so langsam, 4.0 = sehr langsam");
                }
            }
            float f = Float.parseFloat(props.getProperty("factor", String.valueOf(DEFAULT_FACTOR)).trim());
            // Schutz vor unsinnigen Werten
            factor = Math.min(20.0f, Math.max(0.2f, f));
        } catch (IOException | NumberFormatException e) {
            factor = DEFAULT_FACTOR;
        }
        loaded = true;
    }
}
