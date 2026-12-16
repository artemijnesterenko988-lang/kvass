package gg.kvas.client;

import net.minecraft.client.MinecraftClient;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class KvasConfig {
    private static final String DIRECTORY = "config/kvas";
    private static final String FILE_NAME = "modules.properties";
    private KvasConfig() {}

    private static Path file() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve(DIRECTORY).resolve(FILE_NAME);
    }

    public static void load() {
        Path path = file();
        if (!Files.isRegularFile(path)) return;
        Properties values = new Properties();
        try (Reader reader = Files.newBufferedReader(path)) {
            values.load(reader);
            KvasLanguage.setLanguage(values.getProperty("language", "en"));
            for (KvasModule module : KvasModules.all()) {
                if (!module.implemented()) continue;
                String value = values.getProperty(module.configKey());
                if (value != null) module.setEnabled(Boolean.parseBoolean(value));
            }
        } catch (IOException exception) {
            System.err.println("[KVAS] Could not load module config: " + exception.getMessage());
        }
    }

    public static void save() {
        Path path = file();
        Properties values = new Properties();
        values.setProperty("language", KvasLanguage.isRussian() ? "ru" : "en");
        for (KvasModule module : KvasModules.all()) {
            if (module.implemented()) values.setProperty(module.configKey(), Boolean.toString(module.enabled()));
        }
        try {
            Files.createDirectories(path.getParent());
            Path temporary = path.resolveSibling(FILE_NAME + ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporary)) {
                values.store(writer, "KVAS Android Edition module states");
            }
            try {
                Files.move(temporary, path, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException unsupported) {
                Files.move(temporary, path, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            System.err.println("[KVAS] Could not save module config: " + exception.getMessage());
        }
    }
}
