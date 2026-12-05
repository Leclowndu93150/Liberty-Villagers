package com.leclowndu93150.libertyvillagers.gametest.neoforge;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.gametest.LibertyVillagersGameTests;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = LibertyVillagers.MOD_ID)
public final class LibertyVillagersNeoForgeGameTests {
    private LibertyVillagersNeoForgeGameTests() {
    }

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry -> LibertyVillagersGameTests.all()
                .forEach(test -> registry.register(LibertyVillagers.id(test.name()), test.test())));
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> day = event.registerEnvironment(LibertyVillagers.id("day"));
        Holder<TestEnvironmentDefinition<?>> night = event.registerEnvironment(Identifier.parse(LibertyVillagersGameTests.NIGHT_ENVIRONMENT));
        Identifier structure = Identifier.parse(LibertyVillagersGameTests.STRUCTURE);
        for (LibertyVillagersGameTests.Case test : LibertyVillagersGameTests.all()) {
            Identifier id = LibertyVillagers.id(test.name());
            TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(test.night() ? night : day, structure, test.maxTicks(), 0, true);
            event.registerTest(id, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id), data));
        }
    }
}
