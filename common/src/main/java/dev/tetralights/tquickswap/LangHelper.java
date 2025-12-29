package dev.tetralights.tquickswap;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class LangHelper {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<String, Map<String, String>> LANGUAGES = new ConcurrentHashMap<>();
    private static final String DEFAULT_LANG = "en_us";

    private LangHelper() {}

    static {
        // Pre-load English as it's the ultimate fallback
        LANGUAGES.put(DEFAULT_LANG, loadLanguageMap(DEFAULT_LANG));
    }

    public static MutableComponent tr(String key, Object... args) {
        return tr((String) null, key, args);
    }

    public static MutableComponent tr(ServerPlayer player, String key, Object... args) {
        String lang = (player != null) ? player.clientInformation().language() : null;
        return tr(lang, key, args);
    }

    public static MutableComponent tr(String languageCode, String key, Object... args) {
        String code = (languageCode == null || languageCode.isEmpty()) ? DEFAULT_LANG : normalize(languageCode);
        String fallback = getTranslation(code, key);
        return Component.translatableWithFallback(key, fallback, args);
    }

    public static void ensureLanguageAvailable(MinecraftServer server, String languageCode) {
        if (server == null || languageCode == null || languageCode.isEmpty()) return;
        String normalized = normalize(languageCode);
        if (LANGUAGES.containsKey(normalized)) return;

        Map<String, String> map = loadLanguageMap(server.getResourceManager(), normalized);
        if (!map.isEmpty()) {
            LANGUAGES.put(normalized, map);
        } else if (!normalized.equals(DEFAULT_LANG)) {
            // Mark as empty to avoid repeated lookups if it really doesn't exist
            LANGUAGES.put(normalized, Map.of());
        }
    }

    private static String getTranslation(String languageCode, String key) {
        Map<String, String> map = LANGUAGES.get(languageCode);
        if (map == null) {
            // Try to load it if we haven't yet (this might happen if ensureLanguageAvailable wasn't called)
            // But we need a ResourceManager. Since this is static, we can't easily get it without context.
            // However, we pre-load English. If a language isn't loaded, we fall back to English.
            // In a real scenario, we rely on ensureLanguageAvailable being called early (e.g. on join/command).
            map = LANGUAGES.get(DEFAULT_LANG);
        }
        if (map != null) {
            String val = map.get(key);
            if (val != null) return val;
        }
        // Fallback to English if the requested language didn't have the key
        if (!DEFAULT_LANG.equals(languageCode)) {
            Map<String, String> en = LANGUAGES.get(DEFAULT_LANG);
            if (en != null) {
                return en.getOrDefault(key, key);
            }
        }
        return key;
    }

    private static Map<String, String> loadLanguageMap(String languageCode) {
        // Load from classpath (for English default before server starts)
        Map<String, String> map = new ConcurrentHashMap<>();
        ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(TQuickSwap.MODID, "lang/" + languageCode + ".json");
        try (InputStream stream = LangHelper.class.getResourceAsStream("/assets/" + loc.getNamespace() + "/" + loc.getPath());
             InputStreamReader reader = stream == null ? null : new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            if (reader != null) {
                parseJson(reader, map);
            }
        } catch (Exception e) {
            LOGGER.warn("[TQuickSwap] Failed to load language {}", languageCode, e);
        }
        return map;
    }

    private static Map<String, String> loadLanguageMap(ResourceManager manager, String languageCode) {
        Map<String, String> map = new ConcurrentHashMap<>();
        ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(TQuickSwap.MODID, "lang/" + languageCode + ".json");
        Optional<Resource> resource = manager.getResource(loc);
        if (resource.isPresent()) {
            try (InputStream stream = resource.get().open();
                 InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                parseJson(reader, map);
            } catch (Exception e) {
                LOGGER.warn("[TQuickSwap] Failed to load language resource {}", loc, e);
            }
        } else {
             // checking if the fallback is available or warn
             LOGGER.debug("[TQuickSwap] Language resource {} not found", loc);
        }
        return map;
    }

    private static void parseJson(InputStreamReader reader, Map<String, String> map) {
        try {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                if (entry.getValue().isJsonPrimitive()) {
                    map.put(entry.getKey(), entry.getValue().getAsString());
                }
            }
        } catch (Exception e) {
            LOGGER.warn("[TQuickSwap] Failed to parse language json", e);
        }
    }

    private static String normalize(String languageCode) {
        return languageCode.toLowerCase(Locale.ROOT).replace('-', '_');
    }
}
