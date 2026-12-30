package pl.fioletvisuals;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Config {
    public boolean target = true, particles = true, lyrics = true;
    public int targetX = 20, targetY = 60, lyricsX = 20, lyricsY = 120, amount = 60;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("fioletvisuals.json");
    }
    public static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(file()), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) {}
        return new Config();
    }
    public void save() {
        try { Files.writeString(file(), new Gson().toJson(this)); } catch (Exception ignored) {}
    }
}
