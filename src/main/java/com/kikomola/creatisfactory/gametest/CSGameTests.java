package com.kikomola.creatisfactory.gametest;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.registry.CSCreativeTabs;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Pruebas automáticas: {@code ./gradlew runGameTestServer}.
 */
@GameTestHolder(Creatisfactory.ID)
@PrefixGameTestTemplate(false)
public class CSGameTests {
    static final String FLOOR = "floor_9x5x5";

    @GameTest(template = FLOOR)
    public static void modLoadsWithCreate(GameTestHelper helper) {
        helper.assertTrue(ModList.get().isLoaded("create"), "Create no está cargado");
        helper.assertTrue(CSCreativeTabs.MAIN.isBound(), "La pestaña de creativo no está registrada");
        helper.succeed();
    }
}
