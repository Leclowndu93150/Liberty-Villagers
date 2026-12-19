package com.leclowndu93150.libertyvillagers.client;

import com.leclowndu93150.libertyvillagers.config.LibertyVillagersConfig;
import com.leclowndu93150.libertyvillagers.entity.VillagerStaticData;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.DoubleFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LibertyVillagersConfigScreen {
    private static final String PREFIX = "text.autoconfig.LibertyVillagers.";
    private static final Map<String, String> CATEGORIES = new LinkedHashMap<>();

    static {
        CATEGORIES.put("villagersGeneralConfig", "VillagersGeneral");
        CATEGORIES.put("villagerPathfindingConfig", "VillagerPathfinding");
        CATEGORIES.put("villagersProfessionConfig", "VillagersProfession");
        CATEGORIES.put("golemsConfig", "Golems");
        CATEGORIES.put("catsConfig", "Cats");
        CATEGORIES.put("animalsConfig", "Animals");
        CATEGORIES.put("debugConfig", "Debug");
    }

    public static Screen create(Screen parent) {
        YetAnotherConfigLib.Builder builder = YetAnotherConfigLib.createBuilder()
                .title(Component.translatable(PREFIX + "title"))
                .save(() -> {
                    LibertyVillagersConfig.save();
                    VillagerStaticData.apply();
                });
        LibertyVillagersConfig config = LibertyVillagersConfig.get();
        LibertyVillagersConfig defaults = new LibertyVillagersConfig();
        for (Map.Entry<String, String> entry : CATEGORIES.entrySet()) {
            builder.category(category(entry.getKey(), entry.getValue(), config, defaults));
        }
        return builder.build().generateScreen(parent);
    }

    private static ConfigCategory category(String fieldName, String categoryName, LibertyVillagersConfig config, LibertyVillagersConfig defaults) {
        ConfigCategory.Builder builder = ConfigCategory.createBuilder()
                .name(Component.translatable(PREFIX + "category." + categoryName));
        try {
            Field categoryField = LibertyVillagersConfig.class.getField(fieldName);
            Object current = categoryField.get(config);
            Object fallback = categoryField.get(defaults);
            for (Field field : categoryField.getType().getFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                if (field.getType() == List.class) {
                    builder.group(listOption(fieldName, field, current, fallback));
                    continue;
                }
                Option<?> option = option(fieldName, field, current, fallback);
                if (option != null) builder.option(option);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        return builder.build();
    }

    private static Option<?> option(String categoryField, Field field, Object target, Object defaults) throws IllegalAccessException {
        String key = PREFIX + "option." + categoryField + "." + field.getName();
        Component name = Component.translatable(key);
        OptionDescription description = OptionDescription.of(tooltip(key));
        Class<?> type = field.getType();
        if (type == boolean.class) {
            return Option.<Boolean>createBuilder()
                    .name(name)
                    .description(description)
                    .binding(field.getBoolean(defaults), () -> read(field, target), value -> write(field, target, value))
                    .controller(TickBoxControllerBuilder::create)
                    .build();
        }
        if (type == int.class) {
            return Option.<Integer>createBuilder()
                    .name(name)
                    .description(description)
                    .binding(field.getInt(defaults), () -> read(field, target), value -> write(field, target, value))
                    .controller(IntegerFieldControllerBuilder::create)
                    .build();
        }
        if (type == double.class) {
            return Option.<Double>createBuilder()
                    .name(name)
                    .description(description)
                    .binding(field.getDouble(defaults), () -> read(field, target), value -> write(field, target, value))
                    .controller(DoubleFieldControllerBuilder::create)
                    .build();
        }
        return null;
    }

    private static ListOption<String> listOption(String categoryField, Field field, Object target, Object defaults) {
        String key = PREFIX + "option." + categoryField + "." + field.getName();
        return ListOption.<String>createBuilder()
                .name(Component.translatable(key))
                .description(OptionDescription.of(tooltip(key)))
                .binding(strings(read(field, defaults)), () -> strings(read(field, target)), value -> write(field, target, strings(value)))
                .controller(StringControllerBuilder::create)
                .initial("")
                .build();
    }

    private static List<String> strings(List<String> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    private static Component[] tooltip(String key) {
        Language language = Language.getInstance();
        List<Component> lines = new ArrayList<>();
        if (language.has(key + ".@Tooltip")) lines.add(Component.translatable(key + ".@Tooltip"));
        for (int i = 0; language.has(key + ".@Tooltip[" + i + "]"); i++) {
            lines.add(Component.translatable(key + ".@Tooltip[" + i + "]"));
        }
        return lines.toArray(Component[]::new);
    }

    @SuppressWarnings("unchecked")
    private static <T> T read(Field field, Object target) {
        try {
            return (T) field.get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void write(Field field, Object target, Object value) {
        try {
            field.set(target, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
