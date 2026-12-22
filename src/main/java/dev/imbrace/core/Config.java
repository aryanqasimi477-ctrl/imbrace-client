package dev.imbrace.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.imbrace.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** JSON persistence: .minecraft/config/imbrace.json */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Config() {}

    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("imbrace.json"); }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled());
            o.addProperty("bind", m.bind.key());
            JsonObject s = new JsonObject();
            for (Setting<?> st : m.settings()) s.add(st.name, st.toJson());
            o.add("settings", s);
            root.add(m.name, o);
        }
        try (Writer w = Files.newBufferedWriter(path(), StandardCharsets.UTF_8)) {
            GSON.toJson(root, w);
        } catch (IOException ignored) {
            // config is best-effort
        }
    }

    public static void load() {
        Path p = path();
        if (!Files.exists(p)) return;
        try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
            JsonElement parsed = JsonParser.parseReader(r);
            if (!parsed.isJsonObject()) return;
            JsonObject root = parsed.getAsJsonObject();
            for (Module m : ModuleManager.all()) {
                JsonElement me = root.get(m.name);
                if (me == null || !me.isJsonObject()) continue;
                JsonObject o = me.getAsJsonObject();
                if (o.has("bind")) m.bind.fromJson(o.get("bind"));
                if (o.has("settings") && o.get("settings").isJsonObject()) {
                    JsonObject s = o.getAsJsonObject("settings");
                    for (Setting<?> st : m.settings()) {
                        JsonElement v = s.get(st.name);
                        if (v != null) {
                            try { st.fromJson(v); } catch (RuntimeException ignored) { /* keep default */ }
                        }
                    }
                }
                if (o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean(), false);
            }
        } catch (IOException | RuntimeException ignored) {
            // corrupt config: fall back to defaults
        }
    }
}
