package dev.tauri.jsg.mapping;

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
import java.util.List;
import java.util.Optional;

/**
 * Trades of villagers.
 */
public class TradeMapping {
    public static VillagerTrade createTrade(TradeCost input1, @Nullable TradeCost input2, ItemStackTemplate output, int maxUses, int xp, float priceMultiplier) {
        return new VillagerTrade(input1, Optional.ofNullable(input2), output, maxUses, xp, priceMultiplier, Optional.empty(), List.of());
    }

    public static VillagerTrade createMapTrade(BootstrapContext<VillagerTrade> context, ResourceKey<Level> dimension, TradeCost input1, TradeCost input2, TagKey<Structure> target, String name) {
        return new VillagerTrade(input1, Optional.of(input2), new ItemStackTemplate(Items.MAP), 3, 2, 0.1F,
                Optional.of(LocationCheck.checkLocation(LocationPredicate.Builder.inDimension(dimension)).build()),
                List.of(
                        ExplorationMapFunction.makeExplorationMap().setDestination(target).setMapDecoration(MapDecorationTypes.RED_X).setSearchRadius(100).setSkipKnownStructures(true).build(),
                        SetNameFunction.setName(Component.translatable(name), SetNameFunction.Target.CUSTOM_NAME).build(),
                        FilteredFunction.filtered(new ItemPredicate.Builder()
                                .of(context.lookup(Registries.ITEM), Items.FILLED_MAP)
                                .withComponents(DataComponentMatchers.Builder.components().any(DataComponents.MAP_ID).build())
                                .build()
                        ).onFail(Optional.of(DiscardItem.discardItem().build())).build()
                ));
    }
}
