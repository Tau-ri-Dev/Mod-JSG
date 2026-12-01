package dev.tauri.jsg.datagen.tag;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.common.registry.JSGBlocks;
import dev.tauri.jsg.common.registry.JSGItems;
import dev.tauri.jsg.common.registry.tags.JSGItemTags;
import dev.tauri.jsgcore.common.integration.Integrations;
import dev.tauri.jsgcore.common.registry.CoreItems;
import dev.tauri.jsgcore.datagen.tag.CoreItemTagGenerator;
import dev.tauri.jsgcore.mapping.JSGMapping;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Util;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.concurrent.CompletableFuture;

public class JSGItemTagGenerator extends CoreItemTagGenerator {
    public JSGItemTagGenerator(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pLookupProvider) {
        super(pOutput, pLookupProvider, JSG.MOD_ID);
    }

    @Override
    @ParametersAreNonnullByDefault
    protected void addTags(HolderLookup.Provider pProvider) {
        //Minecraft Tags

        // minecraft:music_discs item tag was removed in 1.21 (jukebox playability now comes
        // from the jukebox_song data attached to the item).

        Util.make(tag(ItemTags.CREEPER_DROP_MUSIC_DISCS), (tag) ->
                JSGItems.RECORDS.forEach((event, item) -> tag.add(key(item.get()))));

        tag(ItemTags.SMELTS_TO_GLASS).add(key(JSGBlocks.ABYDOS_SAND.get().asItem()));

        //JSG Tags
        //Iris blades
        tag(JSGItemTags.IRIS_BLADES)
                .add(key(JSGItems.IRIS_BLADE.get()))
                .add(key(JSGItems.IRIS_BLADE_TRINIUM.get()));
        getOrCreateRawBuilder(JSGItemTags.IRIS_BLADES)
                .addOptionalElement(JSGMapping.rl(JSG.MOD_ID, "stone_iris_blade"));

        // Stargate energy extenders
        tag(JSGItemTags.STARGATE_ENERGY_CRYSTALS)
                .add(key(CoreItems.CRYSTAL_ENERGY_BASIC.get()))
                .add(key(CoreItems.CRYSTAL_ENERGY_ADVANCED.get()))
                .add(key(CoreItems.CRYSTAL_ENERGY_ULTIMATE.get()))
                .add(key(CoreItems.CRYSTAL_ENERGY_CREATIVE.get()));

        //Tinkers Construct casts

        getOrCreateRawBuilder(ItemTags.create(JSGMapping.rl(Integrations.TCONSTRUCT.modNames.getFirst(), "parts")))
                .addOptionalElement(JSGMapping.rl(JSG.MOD_ID, "stone_iris_blade"));

        getOrCreateRawBuilder(ItemTags.create(JSGMapping.rl(Integrations.TCONSTRUCT.modNames.getFirst(), "casts/gold")))
                .addOptionalElement(JSGMapping.rl(JSG.MOD_ID, "iris_blade_golden_cast"));

        getOrCreateRawBuilder(ItemTags.create(JSGMapping.rl(Integrations.TCONSTRUCT.modNames.getFirst(), "casts/iris_blade")))
                .addOptionalElement(JSGMapping.rl(JSG.MOD_ID, "iris_blade_golden_cast"));

        getOrCreateRawBuilder(ItemTags.create(JSGMapping.rl(Integrations.TCONSTRUCT.modNames.getFirst(), "casts/iris_blade_sand")))
                .addOptionalElement(JSGMapping.rl(JSG.MOD_ID, "iris_blade_sand_cast"))
                .addOptionalElement(JSGMapping.rl(JSG.MOD_ID, "iris_blade_red_sand_cast"));

        getOrCreateRawBuilder(ItemTags.create(JSGMapping.rl(Integrations.TCONSTRUCT.modNames.getFirst(), "casts/multi_use")))
                .addOptionalElement(JSGMapping.rl(JSG.MOD_ID, "iris_blade_golden_cast"));

        getOrCreateRawBuilder(ItemTags.create(JSGMapping.rl(Integrations.TCONSTRUCT.modNames.getFirst(), "casts/red_sand")))
                .addOptionalElement(JSGMapping.rl(JSG.MOD_ID, "iris_blade_red_sand_cast"));

        getOrCreateRawBuilder(ItemTags.create(JSGMapping.rl(Integrations.TCONSTRUCT.modNames.getFirst(), "casts/sand")))
                .addOptionalElement(JSGMapping.rl(JSG.MOD_ID, "iris_blade_sand_cast"));

        getOrCreateRawBuilder(ItemTags.create(JSGMapping.rl(Integrations.TCONSTRUCT.modNames.getFirst(), "casts/single_use")))
                .addOptionalElement(JSGMapping.rl(JSG.MOD_ID, "iris_blade_sand_cast"))
                .addOptionalElement(JSGMapping.rl(JSG.MOD_ID, "iris_blade_red_sand_cast"));

        // Tools
        tag(JSGItemTags.DIALING_GLOVES)
                .add(key(JSGItems.DIALING_GLOVES.get()));
    }
}
