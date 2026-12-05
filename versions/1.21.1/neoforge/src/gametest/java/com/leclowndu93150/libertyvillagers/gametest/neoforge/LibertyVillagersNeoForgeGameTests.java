package com.leclowndu93150.libertyvillagers.gametest.neoforge;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.gametest.LibertyVillagersGameTests;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.neoforge.gametest.GameTestHolder;

import java.util.Collection;

@GameTestHolder(LibertyVillagers.MOD_ID)
public class LibertyVillagersNeoForgeGameTests {
    @GameTestGenerator
    public Collection<TestFunction> tests() {
        return LibertyVillagersGameTests.all();
    }
}
