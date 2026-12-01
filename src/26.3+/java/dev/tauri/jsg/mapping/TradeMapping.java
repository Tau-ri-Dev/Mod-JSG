package dev.tauri.jsg.mapping;

import net.minecraft.core.Holder;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.storage.loot.functions.DiscardItem;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.functions.FilteredFunction;
import net.minecraft.world.level.storage.loot.functions.SetNameFunction;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * Trades of villagers.
 */
public class TradeMapping {
    public static VillagerTrade createTrade(TradeCost input1, @Nullable TradeCost input2, ItemStackTemplate output, int maxUses, int xp, float priceMultiplier) {
        var builder = VillagerTrade.builder(input1, output, maxUses, xp, priceMultiplier);
        if (input2 != null) builder.additionalWants(input2);
        return builder.build();
    }

    public static VillagerTrade createMapTrade(BootstrapContext<VillagerTrade> context, ResourceKey<Level> dimension, TradeCost input1, TradeCost input2, TagKey<Structure> target, String name) {
        return VillagerTrade.builder(input1, input2, new ItemStackTemplate(Items.MAP), 3, 2, 0.1F)
                .merchantPredicate(Holder.direct(LocationCheck.checkLocation(LocationPredicate.Builder.inDimension(dimension)).build()))
                .addModifier(ExplorationMapFunction.makeExplorationMap(context.lookup(Registries.STRUCTURE).getOrThrow(target)).setMapDecoration(MapDecorationTypes.RED_X).setSearchRadius(100).setSkipKnownStructures(true))
                .addModifier(SetNameFunction.setName(Component.translatable(name), SetNameFunction.Target.CUSTOM_NAME))
                .addModifier(FilteredFunction.filtered(new ItemPredicate.Builder()
                        .of(context.lookup(Registries.ITEM), Items.FILLED_MAP)
                        .withComponents(DataComponentMatchers.Builder.components().any(DataComponents.MAP_ID).build())
                        .build()
                ).onFail(DiscardItem.discardItem().build()))
                .build();
    }
}
