package com.leclowndu93150.libertyvillagers.gametest.fabric;

import com.leclowndu93150.libertyvillagers.gametest.LibertyVillagersGameTests;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;

import java.util.Collection;

public class LibertyVillagersFabricGameTests {
    @GameTestGenerator
    public Collection<TestFunction> tests() {
        return LibertyVillagersGameTests.all();
    }
}
