package dev.tauri.jsg.common.entity;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.common.registry.JSGVillagers;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class VillagerTradesBuilder {
    private ItemStackTemplate input1;
    @Nullable
    private ItemStackTemplate input2;
    private ItemStackTemplate output;
    private int maxUses = 10;
    private int xpPerTrade = 1;
    private float priceMultiplier = 0.2f;
    private int[] forLevels = {1, 2, 3, 4, 5};
    private List<VillagerProfession> forProfessions = null;
    private boolean priestOnly = false;
    @NotNull
    private final BootstrapContext<VillagerTrade> context;
    private final Map<ResourceKey<TradeSet>, List<ResourceKey<VillagerTrade>>> sets;
    private final int index;

    private VillagerTradesBuilder(@NotNull BootstrapContext<VillagerTrade> context, Map<ResourceKey<TradeSet>, List<ResourceKey<VillagerTrade>>> sets, int index) {
        this.context = context;
        this.sets = sets;
        this.index = index;
    }

    public VillagerTradesBuilder setInput1(ItemStackTemplate stack) {
        this.input1 = stack;
        return this;
    }

    public VillagerTradesBuilder setInput2(ItemStackTemplate stack) {
        this.input2 = stack;
        return this;
    }

    public VillagerTradesBuilder setOutput(ItemStackTemplate stack) {
        this.output = stack;
        return this;
    }

    public VillagerTradesBuilder setMaxUses(int maxUses) {
        this.maxUses = maxUses;
        return this;
    }

    public VillagerTradesBuilder setXpPerTrade(int xpPerTrade) {
        this.xpPerTrade = xpPerTrade;
        return this;
    }

    public VillagerTradesBuilder setPriceMul(float priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
        return this;
    }

    public VillagerTradesBuilder setForLevels(int... levels) {
        this.forLevels = levels;
        return this;
    }

    public VillagerTradesBuilder setForProfessions(VillagerProfession... professions) {
        this.forProfessions = List.of(professions);
        return this;
    }

    public VillagerTradesBuilder setPriestOnly() {
        this.priestOnly = true;
        return this;
    }

    public VillagerTradesBuilder register() {
        if (input1 == null || output == null) {
            throw new NullPointerException("Tried to register villager trade with null input/output!");
        }
        var key = ResourceKey.create(Registries.VILLAGER_TRADE, JSG.rl(index + "_" + BuiltInRegistries.ITEM.getKey(output.item().value()).getPath()));
        context.register(key, new VillagerTrade(toCost(input1), Optional.ofNullable(input2).map(VillagerTradesBuilder::toCost), output, maxUses, xpPerTrade, priceMultiplier, Optional.empty(), List.of()));
        for (var profession : BuiltInRegistries.VILLAGER_PROFESSION) {
            if (priestOnly && !JSGVillagers.isPriest(profession)) continue;
            if (forProfessions != null && !forProfessions.isEmpty() && !forProfessions.contains(profession)) continue;
            for (int level : forLevels) {
                sets.computeIfAbsent(profession.getTrades(level), k -> new ArrayList<>()).add(key);
            }
        }
        return new VillagerTradesBuilder(context, sets, index + 1);
    }

    private static TradeCost toCost(ItemStackTemplate stack) {
        return new TradeCost(stack.item().value(), stack.count());
    }

    public static Int2ObjectMap<ResourceKey<TradeSet>> getTradeSets(String profession) {
        var sets = new Int2ObjectOpenHashMap<ResourceKey<TradeSet>>();
        for (int level = 1; level <= 5; level++)
            sets.put(level, ResourceKey.create(Registries.TRADE_SET, JSG.rl(profession + "/level_" + level)));
        return sets;
    }

    /**
     * Registers sets with all the trades that were registered by the builder using the same map
     */
    public static void registerSets(BootstrapContext<TradeSet> context, Map<ResourceKey<TradeSet>, List<ResourceKey<VillagerTrade>>> sets) {
        var trades = context.lookup(Registries.VILLAGER_TRADE);
        sets.forEach((key, keys) -> context.register(key, new TradeSet(HolderSet.direct(trades::getOrThrow, keys), ConstantValue.exactly(2), false, Optional.empty())));
    }

    public static VillagerTradesBuilder create(@NotNull BootstrapContext<VillagerTrade> context, Map<ResourceKey<TradeSet>, List<ResourceKey<VillagerTrade>>> sets) {
        return new VillagerTradesBuilder(context, sets, 0);
    }
}
