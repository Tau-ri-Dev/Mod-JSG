package dev.tauri.jsg.datagen;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.datagen.custom.JSGRIGWavesProvider;
import dev.tauri.jsg.datagen.custom.JSGReservedAddressesProvider;
import dev.tauri.jsg.datagen.loot.JSGBlockLootTables;
import dev.tauri.jsg.datagen.loot.JSGChestLootTableProvider;
import dev.tauri.jsg.datagen.loot.JSGEntityLootTableProvider;
import dev.tauri.jsg.datagen.tag.*;
import dev.tauri.jsg.mapping.JSGDatagenMapping;
import dev.tauri.jsgcore.mapping.datagen.DatagenMapping;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Map;

@EventBusSubscriber(modid = JSG.MOD_ID)
public class JSGDataGenerators {
    @SubscribeEvent
    public static void generate(GatherDataEvent.Client event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var lookupProvider = DatagenMapping.getLookupProvider(event);

        DatagenMapping.addProviders(event, JSG.MOD_ID, JSGDamageTypeProvider.BUILDER, JSGRecipeProvider::new, Map.of(
                LootContextParamSets.BLOCK, JSGBlockLootTables::new,
                LootContextParamSets.CHEST, JSGChestLootTableProvider::new,
                LootContextParamSets.ENTITY, JSGEntityLootTableProvider::new
        ), JSGAdvancementProvider::new);

        event.addProvider(new JSGBlockStateProvider(output));
        event.addProvider(new JSGItemModelProvider(output));

        event.addProvider(new JSGBlockTagGenerator(output, lookupProvider));
        event.addProvider(new JSGItemTagGenerator(output, lookupProvider));

        event.addProvider(new JSGBiomeTagGenerator(output, lookupProvider));
        event.addProvider(new JSGFluidTagGenerator(output, lookupProvider));
        event.addProvider(new JSGStructureTagGenerator(output, lookupProvider));
        event.addProvider(new JSGEntityTagGenerator(output, lookupProvider));

        //TODO: WE NEED TO FIX IT!!!
        event.addProvider(new JSGRIGWavesProvider(output));
        event.addProvider(new JSGReservedAddressesProvider(output));

        var trades = JSGDatagenMapping.addEntries(event, "Villager trades", JSG.MOD_ID, JSGVillagerTradeProvider.createBuilder());
        event.addProvider(new JSGVillagerTradeTagGenerator(output, trades));
        event.addProvider(new JSGLanguageProvider(output, "en_us"));
    }
}
