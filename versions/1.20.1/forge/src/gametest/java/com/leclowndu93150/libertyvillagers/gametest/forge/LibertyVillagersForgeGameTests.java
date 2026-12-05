package com.leclowndu93150.libertyvillagers.gametest.forge;

import com.leclowndu93150.libertyvillagers.LibertyVillagers;
import com.leclowndu93150.libertyvillagers.gametest.LibertyVillagersGameTests;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraftforge.gametest.GameTestHolder;

import java.util.Collection;

@GameTestHolder(LibertyVillagers.MOD_ID)
public class LibertyVillagersForgeGameTests {
    @GameTestGenerator
    public Collection<TestFunction> tests() {
        return LibertyVillagersGameTests.all();
    }
}
