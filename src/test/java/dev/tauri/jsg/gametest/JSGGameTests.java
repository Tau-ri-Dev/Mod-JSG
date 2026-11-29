package dev.tauri.jsg.gametest;

import dev.tauri.jsg.JSG;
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

@EventBusSubscriber(modid = JSG.MOD_ID)
public class JSGGameTests {
    public static final Identifier EMPTY_TEMPLATE = JSG.rl("empty");
    public static final Identifier MERGE_HELPER = JSG.rl("test_merge_helper");

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, MERGE_HELPER, () -> StargateTests::testMergeHelper);
    }

    @SubscribeEvent
    public static void onRegisterGameTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(JSG.rl("default"), new TestEnvironmentDefinition.AllOf());
        event.registerTest(MERGE_HELPER, data -> new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, MERGE_HELPER), data), new TestData<>(environment, EMPTY_TEMPLATE, 1000, 0, true));
        JSG.logger.info("Test registered");
    }
}
