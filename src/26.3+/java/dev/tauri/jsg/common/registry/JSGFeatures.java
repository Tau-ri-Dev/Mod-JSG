package dev.tauri.jsg.common.registry;

import com.mojang.serialization.MapCodec;
import dev.tauri.jsg.api.JSGApi;
import dev.tauri.jsg.common.worldgen.feature.OreSpireFeature;
import dev.tauri.jsgcore.common.registry.helper.DeferredRegisterWrapper;
import dev.tauri.jsgcore.common.registry.helper.RegistryObjectWrapper;
import net.minecraft.world.level.levelgen.feature.Feature;

public class JSGFeatures {
    private static final DeferredRegisterWrapper<MapCodec<? extends Feature>> REGISTER = JSGApi.REGISTRY_HELPER.feature();

    public static final RegistryObjectWrapper<MapCodec<? extends Feature>> ORE_SPIRE = register("ore_spire", OreSpireFeature.CODEC);

    protected static RegistryObjectWrapper<MapCodec<? extends Feature>> register(String name, MapCodec<? extends Feature> f) {
        return REGISTER.register(name, () -> f);
    }

    public static void init() {
    }
}
