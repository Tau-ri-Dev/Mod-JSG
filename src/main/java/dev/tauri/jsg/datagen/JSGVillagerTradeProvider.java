package dev.tauri.jsg.datagen;

import dev.tauri.jsg.common.entity.VillagerTradesBuilder;
import dev.tauri.jsg.common.registry.JSGVillagers;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;

import java.util.HashMap;
import java.util.List;

public class JSGVillagerTradeProvider {
    public static RegistrySetBuilder createBuilder() {
        var sets = new HashMap<ResourceKey<TradeSet>, List<ResourceKey<VillagerTrade>>>();
        return new RegistrySetBuilder()
                .add(Registries.VILLAGER_TRADE, context -> JSGVillagers.registerTrades(context, sets))
                .add(Registries.TRADE_SET, context -> VillagerTradesBuilder.registerSets(context, sets));
    }
}
