package dev.tauri.jsg.common.worldgen.feature.config;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviders;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class OreSpireConfig {
    public static final MapCodec<OreSpireConfig> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockStateProvider.CODEC.fieldOf("filling_provider").forGetter((config) -> Holder.direct(config.fillingProvider)),
            BlockStateProvider.CODEC.fieldOf("ore_provider").forGetter((config) -> Holder.direct(config.oreProvider)),
            FloatProviders.CODEC.fieldOf("ore_spawn_chance").forGetter((config) -> config.oreSpawnChanceProvider),
            IntProviders.CODEC.fieldOf("level_count_provider").forGetter((config) -> config.levelsProvider),
            IntProviders.CODEC.fieldOf("level_height_provider").forGetter((config) -> config.levelHeightProvider),
            IntProviders.CODEC.fieldOf("deformation_provider").forGetter((config) -> config.deformationProvider),
            TagKey.hashedCodec(Registries.BLOCK).fieldOf("can_protrude_through").forGetter((config) -> config.canProtrudeThrough),
            TagKey.hashedCodec(Registries.BLOCK).fieldOf("can_grow_from").forGetter((config) -> config.canGrowFrom)
    ).apply(instance, OreSpireConfig::new));

    public BlockStateProvider fillingProvider;
    public BlockStateProvider oreProvider;
    public FloatProvider oreSpawnChanceProvider;
    public IntProvider levelsProvider;
    public IntProvider levelHeightProvider;
    public IntProvider deformationProvider;
    public TagKey<Block> canProtrudeThrough;
    public TagKey<Block> canGrowFrom;

    public OreSpireConfig(Holder<BlockStateProvider> fillingProvider,
                          Holder<BlockStateProvider> oreProvider,
                          FloatProvider oreSpawnChanceProvider,
                          IntProvider levelsProvider,
                          IntProvider levelHeightProvider,
                          IntProvider deformationProvider,
                          TagKey<Block> canProtrudeThrough,
                          TagKey<Block> canGrowFrom) {

        this.fillingProvider = fillingProvider.value();
        this.oreProvider = oreProvider.value();
        this.oreSpawnChanceProvider = oreSpawnChanceProvider;
        this.levelsProvider = levelsProvider;
        this.levelHeightProvider = levelHeightProvider;
        this.deformationProvider = deformationProvider;
        this.canProtrudeThrough = canProtrudeThrough;
        this.canGrowFrom = canGrowFrom;
    }
}