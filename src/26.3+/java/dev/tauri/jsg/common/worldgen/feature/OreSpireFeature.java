package dev.tauri.jsg.common.worldgen.feature;

import com.mojang.serialization.MapCodec;
import dev.tauri.jsg.common.worldgen.feature.config.OreSpireConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public record OreSpireFeature(OreSpireConfig config) implements Feature {
    public static final MapCodec<OreSpireFeature> CODEC = OreSpireConfig.CODEC.xmap(OreSpireFeature::new, OreSpireFeature::config);

    @Override
    public MapCodec<OreSpireFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        return OreSpireGenerator.place(config, level, random, origin);
    }
}
