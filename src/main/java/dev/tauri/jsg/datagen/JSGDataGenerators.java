package dev.tauri.jsg.datagen;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.datagen.custom.JSGRIGWavesProvider;
import dev.tauri.jsg.datagen.custom.JSGReservedAddressesProvider;
import dev.tauri.jsg.datagen.loot.JSGLootTableProvider;
import dev.tauri.jsg.datagen.tag.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = JSG.MOD_ID)
public class JSGDataGenerators {
    @SubscribeEvent
    public static void generate(GatherDataEvent.Client event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var lookupProvider = event.getLookupProvider();

        event.addProvider(new JSGRecipeProvider.Runner(output, lookupProvider));
        event.addProvider(JSGLootTableProvider.create(output, lookupProvider));
        event.addProvider(JSGAdvancementProvider.create(output, lookupProvider));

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

        event.addProvider(new JSGDamageTypeProvider(output, lookupProvider));

        var tradeProvider = event.addProvider(new JSGVillagerTradeProvider(output, lookupProvider));
        event.addProvider(new JSGVillagerTradeTagGenerator(output, tradeProvider.getRegistryProvider()));
        event.addProvider(new JSGLanguageProvider(output, "en_us"));
    }
}
