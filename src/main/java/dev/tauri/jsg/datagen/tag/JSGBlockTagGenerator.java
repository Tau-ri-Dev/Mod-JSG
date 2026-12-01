package dev.tauri.jsg.datagen.tag;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.common.registry.JSGBlocks;
import dev.tauri.jsg.common.registry.tags.JSGBlockTags;
import dev.tauri.jsgcore.common.registry.tag.CoreBlockTags;
import dev.tauri.jsgcore.datagen.tag.CoreBlockTagGenerator;
import dev.tauri.jsgcore.mapping.JSGMapping;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.concurrent.CompletableFuture;

public class JSGBlockTagGenerator extends CoreBlockTagGenerator {
    public JSGBlockTagGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, JSG.MOD_ID);
    }

    @Override
    @ParametersAreNonnullByDefault
    protected void addTags(HolderLookup.Provider pProvider) {

        // Minecraft
        // Mining tags
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(key(JSGBlocks.SG_REDSTONE_STATE_O_BLOCK.get()))
                .add(key(JSGBlocks.SG_REDSTONE_DIALER_I_BLOCK.get()))
                .add(key(JSGBlocks.TOASTER.get()))
                .add(key(JSGBlocks.PRINTER.get()))
                .addTag(JSGBlockTags.ALL_STARGATE_PARTS)
                .addTag(JSGBlockTags.DHD_ANY);

        tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(key(JSGBlocks.ABYDOS_SAND.get()));

        tag(BlockTags.NEEDS_STONE_TOOL)
                .add(key(JSGBlocks.TOASTER.get()))
                .add(key(JSGBlocks.PRINTER.get()));

        tag(BlockTags.NEEDS_IRON_TOOL)
                .addTag(JSGBlockTags.SINGLE_USE_STARGATE_PARTS);

        tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .addTag(JSGBlockTags.CLASSIC_STARGATE_PARTS)
                .addTag(JSGBlockTags.DHD_ANY);

        //"Worldgen" Tags
        tag(BlockTags.FEATURES_CANNOT_REPLACE).addTag(JSGBlockTags.ALL_STARGATE_PARTS);

        //Allow Entity Spawn Tags
        tag(JSGBlockTags.MASTADGE_SPAWNABLE_ON)
                .add(key(Blocks.SAND))
                .add(key(JSGBlocks.ABYDOS_SAND.get()));

        //Crafting Tags
        tag(BlockTags.create(Identifier.withDefaultNamespace("smelts_to_glass"))).add(key(JSGBlocks.ABYDOS_SAND.get()));

        //Mechanics Tags
        tag(BlockTags.INVALID_SPAWN_INSIDE)
                .add(key(JSGBlocks.IRIS_BLOCK.get()));

        tag(BlockTags.SAND).add(key(JSGBlocks.ABYDOS_SAND.get()));

        tag(BlockTags.DIRT).add(key(JSGBlocks.ABYDOS_SAND.get()));

        //JSG TAGS

        // kawoosh invincible blocks
        tag(JSGBlockTags.KAWOOSH_INVINCIBLE);

        tag(JSGBlockTags.BLACK_HOLE_INVINCIBLE);

        // camo blacklist
        tag(CoreBlockTags.CAMO_BLACKLISTED)
                .add(key(Blocks.BARRIER)).add(key(Blocks.STRUCTURE_BLOCK)).add(key(Blocks.STRUCTURE_VOID)).add(key(Blocks.COMMAND_BLOCK)).add(key(Blocks.CHAIN_COMMAND_BLOCK)).add(key(Blocks.REPEATING_COMMAND_BLOCK)).add(key(Blocks.CHORUS_FLOWER)).add(key(Blocks.CHORUS_PLANT));

        // boss immune
        tag(CoreBlockTags.BOSS_IMMUNE)
                .addTag(JSGBlockTags.ALL_STARGATE_PARTS)
                .addTag(JSGBlockTags.DHD_ANY)
                .add(key(JSGBlocks.IRIS_BLOCK.get()));

        // wrench rotatable
        tag(CoreBlockTags.WRENCH_ROTATABLE)
                .addTag(JSGBlockTags.ALL_STARGATE_PARTS)
                .addTag(JSGBlockTags.DHD_ANY);

        // dhd
        tag(JSGBlockTags.DHD_ANY)
                .add(key(JSGBlocks.DHD_MILKYWAY.get()))
                .add(key(JSGBlocks.DHD_PEGASUS.get()));
        tag(JSGBlockTags.DHD_MILKYWAY_LINKABLE_BLOCKS)
                .add(key(JSGBlocks.STARGATE_MILKYWAY_BASE_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_MOVIE_BASE_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_TOLLAN_BASE_BLOCK.get()));
        tag(JSGBlockTags.DHD_PEGASUS_LINKABLE_BLOCKS)
                .add(key(JSGBlocks.STARGATE_PEGASUS_BASE_BLOCK.get()));

        // stargate
        tag(JSGBlockTags.CLASSIC_STARGATE_BASES)
                .add(key(JSGBlocks.STARGATE_MILKYWAY_BASE_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_PEGASUS_BASE_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_UNIVERSE_BASE_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_TOLLAN_BASE_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_MOVIE_BASE_BLOCK.get()));
        tag(JSGBlockTags.CLASSIC_STARGATE_PARTS)
                .addTag(JSGBlockTags.CLASSIC_STARGATE_BASES)
                .add(key(JSGBlocks.STARGATE_MILKYWAY_CHEVRON_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_MILKYWAY_RING_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_PEGASUS_CHEVRON_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_PEGASUS_RING_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_UNIVERSE_CHEVRON_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_UNIVERSE_RING_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_TOLLAN_CHEVRON_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_TOLLAN_RING_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_MOVIE_CHEVRON_BLOCK.get()))
                .add(key(JSGBlocks.STARGATE_MOVIE_RING_BLOCK.get()));
        tag(JSGBlockTags.SINGLE_USE_STARGATE_BASES)
                .add(key(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get()));
        tag(JSGBlockTags.SINGLE_USE_STARGATE_PARTS)
                .addTag(JSGBlockTags.SINGLE_USE_STARGATE_BASES)
                .add(key(JSGBlocks.STARGATE_ORLIN_MEMBER_BLOCK.get()));
        tag(JSGBlockTags.ALL_STARGATE_BASES)
                .addTag(JSGBlockTags.CLASSIC_STARGATE_BASES)
                .addTag(JSGBlockTags.SINGLE_USE_STARGATE_BASES);
        tag(JSGBlockTags.ALL_STARGATE_PARTS)
                .addTag(JSGBlockTags.CLASSIC_STARGATE_PARTS)
                .addTag(JSGBlockTags.SINGLE_USE_STARGATE_PARTS);
        tag(JSGBlockTags.STARGATE_MILKYWAY_LINKABLE_BLOCKS)
                .add(key(JSGBlocks.DHD_MILKYWAY.get()));
        tag(JSGBlockTags.STARGATE_PEGASUS_LINKABLE_BLOCKS)
                .add(key(JSGBlocks.DHD_PEGASUS.get()));
        tag(JSGBlockTags.STARGATE_UNIVERSE_LINKABLE_BLOCKS);

        // dialer
        tag(JSGBlockTags.DIALER_MEMORY_LINKABLE)
                .add(key(JSGBlocks.STARGATE_UNIVERSE_BASE_BLOCK.get()));
        tag(JSGBlockTags.DIALER_NEARBY_LINKABLE)
                .add(key(JSGBlocks.STARGATE_UNIVERSE_BASE_BLOCK.get()));
        tag(JSGBlockTags.DIALER_MANUAL_DIALING_LINKABLE)
                .add(key(JSGBlocks.STARGATE_UNIVERSE_BASE_BLOCK.get()));

        // All tags related to ores
        tag(JSGBlockTags.DEEPSLATE_NAQUADAH_SPIRE_CAN_GROW_FROM)
                .addTag(BlockTags.BASE_STONE_OVERWORLD);
        tag(JSGBlockTags.DEEPSLATE_NAQUADAH_SPIRE_CAN_GROW_THROUGH)
                .addTag(BlockTags.BASE_STONE_OVERWORLD)
                .add(key(Blocks.SAND))
                .add(key(Blocks.SANDSTONE));

        //Ad Astra tags
        tag(BlockTags.create(JSGMapping.rl("ad_astra", "passes_flood_fill")))
                .add(key(JSGBlocks.IRIS_BLOCK.get()));
    }
}
