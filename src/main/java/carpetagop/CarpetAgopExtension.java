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
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CarpetAgopExtension implements CarpetExtension {
    private static final Logger LOGGER = LoggerFactory.getLogger("carpet-agop");
    private static final Map<String, Map<String, String>> LANGUAGES = new ConcurrentHashMap<>();
    private static final Gson GSON = new Gson();
    private static final Type TRANSLATION_TYPE = new TypeToken<Map<String, String>>() { }.getType();

    @Override
    public void onGameStarted() {
        LithiumSupport.report();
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
        String code = lang.toLowerCase(Locale.ROOT);
        Map<String, String> chinese = LANGUAGES.computeIfAbsent("zh_cn", CarpetAgopExtension::readLanguage);
        if ("zh_cn".equals(code)) return new HashMap<>(chinese);

        Map<String, String> result = new HashMap<>(chinese);
        result.putAll(LANGUAGES.computeIfAbsent(code, CarpetAgopExtension::readLanguage));
        return result;
    }

    private static Map<String, String> readLanguage(String languageCode) {
        String path = "/assets/carpet-agop/lang/" + languageCode + ".json";

        try (InputStream stream = CarpetAgopExtension.class.getResourceAsStream(path)) {
            if (stream == null) {
                if ("zh_cn".equals(languageCode)) LOGGER.error("缺少中文语言文件 {}", path);
                return Map.of();
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                Map<String, String> translations = GSON.fromJson(reader, TRANSLATION_TYPE);
                if (translations == null) throw new IllegalArgumentException("语言文件为空");
                return Map.copyOf(translations);
            }
        } catch (java.io.IOException | RuntimeException exception) {
            LOGGER.error("无法读取语言文件 {}", path, exception);
            return Map.of();
        }
    }
}
