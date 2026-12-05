package com.leclowndu93150.libertyvillagers.util;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class Texts {
    private static final String FALLBACK_LANG = "/assets/libertyvillagers/lang/en_us.json";
    private static Map<String, String> fallback;

    private Texts() {
    }

    public static String get(String key, Object... args) {
        if (Language.getInstance().has(key)) {
            return Component.translatable(key, args).getString();
        }
        String pattern = fallback().get(key);
        if (pattern == null) return key;
        Object[] plain = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            plain[i] = args[i] instanceof Component component ? component.getString() : String.valueOf(args[i]);
        }
        return String.format(pattern.replace("%d", "%s"), plain);
    }

    private static Map<String, String> fallback() {
        if (fallback == null) {
            try (InputStream stream = Texts.class.getResourceAsStream(FALLBACK_LANG);
                 Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                fallback = new Gson().fromJson(reader, new TypeToken<Map<String, String>>() {}.getType());
            } catch (Exception e) {
                fallback = Map.of();
            }
        }
        return fallback;
    }
}
