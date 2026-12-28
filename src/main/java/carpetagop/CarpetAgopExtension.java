package carpetagop;

import carpet.CarpetExtension;
import carpet.CarpetServer;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CarpetAgopExtension implements CarpetExtension {
    private static final Gson GSON = new Gson();
    private static final Type TRANSLATION_TYPE = new TypeToken<Map<String, String>>() { }.getType();

    @Override
    public void onGameStarted() {
        CarpetServer.settingsManager.parseSettingsClass(CarpetAgopSettings.class);
    }

    @Override
    public String version() {
        return FabricLoader.getInstance()
                .getModContainer(CarpetAgop.MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    @Override
    public Map<String, String> canHasTranslations(String lang) {
        String languageCode = lang.toLowerCase(Locale.ROOT);
        Map<String, String> translations = readLanguage(languageCode);
        if ("zh_cn".equals(languageCode)) return translations;

        // Carpet requires a description at registration, even before language selection.
        Map<String, String> result = new HashMap<>(translations);
        readLanguage("zh_cn").forEach((key, text) -> {
            if (key.startsWith("carpet.rule.pseudoPeacefulOptimization.")
                    || key.startsWith("carpet.rule.stationaryWither.")
                    || key.startsWith("carpet.rule.wardenNoAI.")
                    || key.startsWith("carpet.rule.piglinBarteringPlatform.")
                    || key.startsWith("carpet.rule.netherGuardianOptimization.")
                    || key.startsWith("carpet.rule.hopperPickupOptimization.")
                    || key.startsWith("carpet.rule.itemEntityPhysicsOptimization.")) {
                result.putIfAbsent(key, text);
            }
        });
        return result;
    }

    private static Map<String, String> readLanguage(String languageCode) {
        String path = "/assets/carpet-agop/lang/" + languageCode + ".json";

        try (InputStream stream = CarpetAgopExtension.class.getResourceAsStream(path)) {
            if (stream == null) {
                return Collections.emptyMap();
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                Map<String, String> translations = GSON.fromJson(reader, TRANSLATION_TYPE);
                return translations == null ? Collections.emptyMap() : translations;
            }
        } catch (Exception exception) {
            return Collections.emptyMap();
        }
    }
}
