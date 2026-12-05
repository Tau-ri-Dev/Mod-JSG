package dev.tauri.jsg.common.worldgen.feature;

import com.mojang.serialization.Codec;
import dev.tauri.jsg.common.worldgen.feature.config.OreSpireConfig;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

public class OreSpireFeature extends Feature<OreSpireConfig> {
    public OreSpireFeature(Codec<OreSpireConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<OreSpireConfig> ctx) {
        return OreSpireGenerator.place(ctx.config(), ctx.level(), ctx.random(), ctx.origin());
    }
}
