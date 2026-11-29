package dev.tauri.jsg.datagen;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.common.entity.VillagerTradesBuilder;
import dev.tauri.jsg.common.registry.JSGVillagers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class JSGVillagerTradeProvider extends DatapackBuiltinEntriesProvider {
    public JSGVillagerTradeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, createBuilder(new HashMap<>()), Set.of(JSG.MOD_ID));
    }

    private static RegistrySetBuilder createBuilder(Map<ResourceKey<TradeSet>, List<ResourceKey<VillagerTrade>>> sets) {
        return new RegistrySetBuilder()
                .add(Registries.VILLAGER_TRADE, context -> JSGVillagers.registerTrades(context, sets))
                .add(Registries.TRADE_SET, context -> VillagerTradesBuilder.registerSets(context, sets));
    }

    @Override
    public @NonNull String getName() {
        return "Villager trades: " + JSG.MOD_ID;
    }
}
