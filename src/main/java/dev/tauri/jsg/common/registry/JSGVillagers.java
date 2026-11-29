package dev.tauri.jsg.common.registry;

import com.google.common.collect.ImmutableSet;
import dev.tauri.jsg.JSG;
import dev.tauri.jsg.api.JSGApi;
import dev.tauri.jsg.common.entity.VillagerTradesBuilder;
import dev.tauri.jsg.common.registry.tags.JSGBiomeTags;
import dev.tauri.jsg.common.registry.tags.JSGStructureTags;
import dev.tauri.jsgcore.common.definition.crystal.CrystalType;
import dev.tauri.jsgcore.common.definition.material.MaterialItemType;
import dev.tauri.jsgcore.common.definition.material.MaterialOreVariant;
import dev.tauri.jsgcore.common.definition.material.MaterialType;
import dev.tauri.jsgcore.common.registry.CoreBlocks;
import dev.tauri.jsgcore.common.registry.CoreItems;
import dev.tauri.jsgcore.common.registry.helper.DeferredRegisterWrapper;
import dev.tauri.jsgcore.common.registry.helper.RegistryObjectWrapper;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.LocationPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.storage.loot.functions.DiscardItem;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.functions.FilteredFunction;
import net.minecraft.world.level.storage.loot.functions.SetNameFunction;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

public class JSGVillagers {
    private static final DeferredRegisterWrapper<VillagerProfession> PROFESSION_REGISTER = JSGApi.REGISTRY_HELPER.villagerProfession();
    private static final DeferredRegisterWrapper<VillagerType> TYPE_REGISTER = JSGApi.REGISTRY_HELPER.villagerType();
    private static final DeferredRegisterWrapper<PoiType> POI_REGISTER = JSGApi.REGISTRY_HELPER.poi();

    public static final RegistryObjectWrapper<PoiType> NAQUADAH_CAULDRON_POI = POI_REGISTER.register("naquadah_cauldron", () -> new PoiType(ImmutableSet.copyOf(CoreBlocks.CAULDRON.get().getStateDefinition().getPossibleStates()), 4, 1));

    public static final RegistryObjectWrapper<VillagerProfession> PRIEST_DESERT = PROFESSION_REGISTER.register("desert_priest", () -> createProfession("desert_priest", _ -> false, _ -> false, ImmutableSet.of(), ImmutableSet.of(), null));
    public static final RegistryObjectWrapper<VillagerProfession> PRIEST_JUNGLE = PROFESSION_REGISTER.register("jungle_priest", () -> createProfession("jungle_priest", _ -> false, _ -> false, ImmutableSet.of(), ImmutableSet.of(), null));
    public static final RegistryObjectWrapper<VillagerProfession> PRIEST_PLAINS = PROFESSION_REGISTER.register("plains_priest", () -> createProfession("plains_priest", _ -> false, _ -> false, ImmutableSet.of(), ImmutableSet.of(), null));
    public static final RegistryObjectWrapper<VillagerProfession> PRIEST_SAVANNA = PROFESSION_REGISTER.register("savanna_priest", () -> createProfession("savanna_priest", _ -> false, _ -> false, ImmutableSet.of(), ImmutableSet.of(), null));
    public static final RegistryObjectWrapper<VillagerProfession> PRIEST_SNOW = PROFESSION_REGISTER.register("snow_priest", () -> createProfession("snow_priest", _ -> false, _ -> false, ImmutableSet.of(), ImmutableSet.of(), null));
    public static final RegistryObjectWrapper<VillagerProfession> PRIEST_SWAMP = PROFESSION_REGISTER.register("swamp_priest", () -> createProfession("swamp_priest", _ -> false, _ -> false, ImmutableSet.of(), ImmutableSet.of(), null));
    public static final RegistryObjectWrapper<VillagerProfession> PRIEST_TAIGA = PROFESSION_REGISTER.register("taiga_priest", () -> createProfession("taiga_priest", _ -> false, _ -> false, ImmutableSet.of(), ImmutableSet.of(), null));

    public static final RegistryObjectWrapper<VillagerProfession> SLAVE_MINER = PROFESSION_REGISTER.register("slave_miner", () -> createProfession("slave_miner", holder -> holder.is(Objects.requireNonNull(NAQUADAH_CAULDRON_POI.getKey())), holder ->
            holder.is(Objects.requireNonNull(NAQUADAH_CAULDRON_POI.getKey())),
            ImmutableSet.of(Items.IRON_PICKAXE, MaterialType.NAQUADAH.getItem(MaterialItemType.RAW).get()),
            ImmutableSet.copyOf(Arrays.stream(MaterialOreVariant.values()).map(v -> MaterialType.NAQUADAH.getOre(v).get()).toList()), null));

    public static final ResourceKey<VillagerTrade> ABYDOS_MAP_TRADE = ResourceKey.create(Registries.VILLAGER_TRADE, JSG.rl("abydos_map"));
    public static final ResourceKey<VillagerTrade> OVERWORLD_MAP_TRADE = ResourceKey.create(Registries.VILLAGER_TRADE, JSG.rl("overworld_map"));

    public static final RegistryObjectWrapper<VillagerType> ABYDOS_TYPE = TYPE_REGISTER.register("abydonian", VillagerType::new);

    private static VillagerProfession createProfession(String name, Predicate<Holder<PoiType>> heldJobSite, Predicate<Holder<PoiType>> acquirableJobSite, ImmutableSet<Item> requestedItems, ImmutableSet<Block> secondaryPoi, @Nullable SoundEvent workSound) {
        return new VillagerProfession(Component.translatable(EntityType.VILLAGER.getDescriptionId() + "." + JSG.MOD_ID + "." + name), heldJobSite, acquirableJobSite, requestedItems, secondaryPoi, workSound, VillagerTradesBuilder.getTradeSets(name));
    }


    public static void init() {
    }

    @NotNull
    public static Optional<VillagerType> checkAndGetCustomType(Villager villager) {
        var biome = villager.level().getBiome(villager.blockPosition());
        if (biome.is(JSGBiomeTags.IS_ABYDOS)) {
            return Optional.of(ABYDOS_TYPE.get());
        }
        return Optional.empty();
    }


    public static boolean isPriest(VillagerProfession profession) {
        return profession == PRIEST_DESERT.get() || profession == PRIEST_JUNGLE.get() || profession == PRIEST_PLAINS.get()
                || profession == PRIEST_SAVANNA.get() || profession == PRIEST_SNOW.get() || profession == PRIEST_SWAMP.get() || profession == PRIEST_TAIGA.get();
    }

    private static VillagerTrade createMapTrade(BootstrapContext<VillagerTrade> context, ResourceKey<Level> dimension, TradeCost input1, TradeCost input2, TagKey<Structure> target, String name) {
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

    public static void registerTrades(BootstrapContext<VillagerTrade> context, Map<ResourceKey<TradeSet>, List<ResourceKey<VillagerTrade>>> sets) {
        context.register(ABYDOS_MAP_TRADE, createMapTrade(context, JSGDimensions.ABYDOS, new TradeCost(Items.FLINT_AND_STEEL, 1), new TradeCost(JSGItems.FOOD_CHOCOLATE_BAR.get(), 24), JSGStructureTags.ABYDOS_MARKED_ON_MAP, "filled_map.abydos_treasure"));
        context.register(OVERWORLD_MAP_TRADE, createMapTrade(context, Level.OVERWORLD, new TradeCost(Items.BOOKSHELF, 16), new TradeCost(Items.GOLDEN_APPLE, 8), JSGStructureTags.OVERWORLD_MARKED_ON_MAP, "filled_map.burried_stargate"));

        VillagerTradesBuilder.create(context, sets)

                .setInput1(new ItemStackTemplate(MaterialType.TRINIUM.getItem(MaterialItemType.INGOT).get(), 20))
                .setOutput(new ItemStackTemplate(Items.EMERALD, 1))
                .setMaxUses(12)
                .setXpPerTrade(1)
                .setPriceMul(0.02f)
                .setForLevels(1)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD, 1))
                .setInput2(new ItemStackTemplate(Items.COCOA_BEANS, 3))
                .setOutput(new ItemStackTemplate(JSGItems.FOOD_CHOCOLATE_BAR.get(), 6))
                .setMaxUses(12)
                .setXpPerTrade(1)
                .setPriceMul(0.02f)
                .setForLevels(1)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(MaterialType.NAQUADAH.getItem(MaterialItemType.RAW).get(), 24))
                .setOutput(new ItemStackTemplate(Items.EMERALD, 1))
                .setMaxUses(12)
                .setXpPerTrade(1)
                .setPriceMul(0.02f)
                .setForLevels(1)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setInput2(new ItemStackTemplate(Items.PAPER,4))
                .setOutput(new ItemStackTemplate(CoreItems.NOTEBOOK_PAGE_EMPTY.get(), 8))
                .setMaxUses(12)
                .setXpPerTrade(1)
                .setPriceMul(0.02f)
                .setForLevels(1)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD, 2))
                .setOutput(new ItemStackTemplate(Items.CALCITE,12))
                .setMaxUses(12)
                .setXpPerTrade(1)
                .setPriceMul(0.02f)
                .setForLevels(1)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD, 1))
                .setOutput(new ItemStackTemplate(Items.APPLE,4))
                .setMaxUses(12)
                .setXpPerTrade(1)
                .setPriceMul(0.02f)
                .setForLevels(1)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD, 1))
                .setInput2(new ItemStackTemplate(CoreItems.SLICE_LEMON.get(),6))
                .setOutput(new ItemStackTemplate(Items.MUSHROOM_STEW,1))
                .setMaxUses(5)
                .setXpPerTrade(15)
                .setPriceMul(0.05f)
                .setForLevels(2)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.CALCITE,4))
                .setInput2(new ItemStackTemplate(Items.EMERALD,1))
                .setOutput(new ItemStackTemplate(CoreItems.BLACK_CHALK.get(),1))
                .setMaxUses(12)
                .setXpPerTrade(10)
                .setPriceMul(0.02f)
                .setForLevels(3)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,6))
                .setInput2(new ItemStackTemplate(CrystalType.PEGASUS.getCrystalItem().get(),4))
                .setOutput(new ItemStackTemplate(JSGItems.PEGASUS_DHD_MAIN_CRYSTAL.get(),1))
                .setMaxUses(6)
                .setXpPerTrade(20)
                .setPriceMul(0.02f)
                .setForLevels(3)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setOutput(new ItemStackTemplate(Items.BREAD,6))
                .setMaxUses(12)
                .setXpPerTrade(10)
                .setPriceMul(0.02f)
                .setForLevels(3)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.IRON_INGOT, 8))
                .setInput2(new ItemStackTemplate(Items.EMERALD,1))
                .setOutput(new ItemStackTemplate(Items.CAULDRON,1))
                .setMaxUses(12)
                .setXpPerTrade(15)
                .setPriceMul(0.02f)
                .setForLevels(4)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,4))
                .setInput2(new ItemStackTemplate(MaterialType.TRINIUM.getItem(MaterialItemType.INGOT).get(),2))
                .setOutput(new ItemStackTemplate(CoreItems.CIRCUIT_CONTROL_CRYSTAL.get(),1))
                .setMaxUses(12)
                .setXpPerTrade(15)
                .setPriceMul(0.02f)
                .setForLevels(4)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD, 4))
                .setInput2(new ItemStackTemplate(MaterialType.NAQUADAH_ALLOY.getItem(MaterialItemType.INGOT).get(),3))
                .setOutput(new ItemStackTemplate(CoreItems.CIRCUIT_CONTROL_NAQUADAH.get(),1))
                .setMaxUses(12)
                .setXpPerTrade(15)
                .setPriceMul(0.02f)
                .setForLevels(4)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,4))
                .setOutput(new ItemStackTemplate(MaterialType.NAQUADAH_ALLOY.getItem(MaterialItemType.INGOT).get(),3))
                .setMaxUses(10)
                .setXpPerTrade(10)
                .setPriceMul(0.02f)
                .setForLevels(4)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD, 4))
                .setOutput(new ItemStackTemplate(CrystalType.RED.getCrystalItem().get(),1))
                .setMaxUses(10)
                .setXpPerTrade(30)
                .setPriceMul(0.02f)
                .setForLevels(5)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,2))
                .setInput2(new ItemStackTemplate(CrystalType.RED.getCrystalItem().get(),1))
                .setOutput(new ItemStackTemplate(CrystalType.RED.getSmallCrystalItem().get(),2))
                .setMaxUses(12)
                .setXpPerTrade(30)
                .setPriceMul(0.02f)
                .setForLevels(5)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD, 3))
                .setOutput(new ItemStackTemplate(CrystalType.PEGASUS.getCrystalItem().get(),2))
                .setMaxUses(4)
                .setXpPerTrade(30)
                .setPriceMul(0.02f)
                .setForLevels(5)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,2))
                .setInput2(new ItemStackTemplate(CrystalType.PEGASUS.getCrystalItem().get(),1))
                .setOutput(new ItemStackTemplate(CrystalType.PEGASUS.getSmallCrystalItem().get(),1))
                .setMaxUses(8)
                .setXpPerTrade(30)
                .setPriceMul(0.02f)
                .setForLevels(5)
                .setPriestOnly()
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setOutput(new ItemStackTemplate(CrystalType.ENDER.getCrystalItem().get(),2))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_PLAINS.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setOutput(new ItemStackTemplate(MaterialType.TRINIUM.getItem(MaterialItemType.NUGGET).get(),8))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_PLAINS.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,3))
                .setInput2(new ItemStackTemplate(CrystalType.ENDER.getCrystalItem().get(),1))
                .setOutput(new ItemStackTemplate(CrystalType.ENDER.getSmallCrystalItem().get(),2))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.2f)
                .setForLevels(2)
                .setForProfessions(PRIEST_PLAINS.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setOutput(new ItemStackTemplate(CrystalType.YELLOW.getCrystalItem().get(),3))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_DESERT.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setInput2(new ItemStackTemplate(CrystalType.YELLOW.getCrystalItem().get(),1))
                .setOutput(new ItemStackTemplate(CrystalType.YELLOW.getSmallCrystalItem().get(),2))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_DESERT.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.IRON_INGOT, 6))
                .setInput2(new ItemStackTemplate(MaterialType.TITANIUM.getItem(MaterialItemType.NUGGET).get(),1))
                .setOutput(new ItemStackTemplate(CoreItems.JSG_WRENCH.get(),1))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_DESERT.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD, 2))
                .setOutput(new ItemStackTemplate(CrystalType.WHITE.getCrystalItem().get(),3))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_SAVANNA.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,2))
                .setInput2(new ItemStackTemplate(CrystalType.WHITE.getCrystalItem().get(),1))
                .setOutput(new ItemStackTemplate(CrystalType.WHITE.getSmallCrystalItem().get(),3))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_SAVANNA.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD, 1))
                .setInput2(new ItemStackTemplate(Items.WHEAT,48))
                .setOutput(new ItemStackTemplate(CoreItems.SLICE_LEMON.get(),1))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_SAVANNA.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setOutput(new ItemStackTemplate(CrystalType.BLUE.getCrystalItem().get(),4))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_TAIGA.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setInput2(new ItemStackTemplate(CrystalType.BLUE.getCrystalItem().get(),1))
                .setOutput(new ItemStackTemplate(CrystalType.BLUE.getSmallCrystalItem().get(),2))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_TAIGA.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setInput2(new ItemStackTemplate(Items.COPPER_INGOT,16))
                .setOutput(new ItemStackTemplate(CoreItems.COPPER_INGOT_WEATHERED.get(),8))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_TAIGA.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,2))
                .setOutput(new ItemStackTemplate(CrystalType.BLUE.getCrystalItem().get(),3))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_SNOW.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setInput2(new ItemStackTemplate(CrystalType.BLUE.getCrystalItem().get(),1))
                .setOutput(new ItemStackTemplate(CrystalType.BLUE.getSmallCrystalItem().get(),2))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_SNOW.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.COPPER_INGOT,16))
                .setInput2(new ItemStackTemplate(Items.EMERALD,1))
                .setOutput(new ItemStackTemplate(CoreItems.COPPER_INGOT_OXIDIZED.get(),12))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_SNOW.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,2))
                .setOutput(new ItemStackTemplate(CrystalType.ENDER.getCrystalItem().get(),4))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_JUNGLE.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setInput2(new ItemStackTemplate(CrystalType.ENDER.getCrystalItem().get(),2))
                .setOutput(new ItemStackTemplate(CrystalType.ENDER.getSmallCrystalItem().get(),4))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_JUNGLE.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.IRON_INGOT,32))
                .setOutput(new ItemStackTemplate(CoreItems.MORTAR_AND_PESTLE.get(),1))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_JUNGLE.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setInput2(new ItemStackTemplate(Items.WHEAT,8))
                .setOutput(new ItemStackTemplate(Items.COCOA_BEANS,2))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_JUNGLE.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setInput2(new ItemStackTemplate(Items.COPPER_INGOT,4))
                .setOutput(new ItemStackTemplate(CoreItems.COPPER_INGOT_OXIDIZED.get(),8))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_SWAMP.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.EMERALD,1))
                .setOutput(new ItemStackTemplate(CoreItems.JSG_HAMMER.get(),1))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_SWAMP.get())
                .register()

                .setInput1(new ItemStackTemplate(CrystalType.RED.getCrystalItem().get(),4))
                .setInput2(new ItemStackTemplate(Items.EMERALD,3))
                .setOutput(new ItemStackTemplate(JSGItems.MILKYWAY_DHD_MAIN_CRYSTAL.get(),1))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(PRIEST_SWAMP.get())
                .register()

                //Slave Miner
                .setInput1(new ItemStackTemplate(Items.CARROT,4))
                .setOutput(new ItemStackTemplate(MaterialType.NAQUADAH.getItem(MaterialItemType.NUGGET).get(), 1))
                .setMaxUses(8)
                .setXpPerTrade(1)
                .setPriceMul(0.02f)
                .setForLevels(1)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.SWEET_BERRIES, 6))
                .setOutput(new ItemStackTemplate(MaterialType.NAQUADAH.getItem(MaterialItemType.INGOT).get(),2))
                .setMaxUses(6)
                .setXpPerTrade(1)
                .setPriceMul(0.02f)
                .setForLevels(1)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.APPLE, 8))
                .setOutput(new ItemStackTemplate(MaterialType.NAQUADAH.getItem(MaterialItemType.RAW).get(), 3))
                .setMaxUses(10)
                .setXpPerTrade(1)
                .setPriceMul(0.02f)
                .setForLevels(1)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.COOKIE, 3))
                .setOutput(new ItemStackTemplate(Items.STONE_SHOVEL,1))
                .setMaxUses(5)
                .setXpPerTrade(15)
                .setPriceMul(0.05f)
                .setForLevels(2)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.BEETROOT,20))
                .setOutput(new ItemStackTemplate(MaterialType.NAQUADAH.getItem(MaterialItemType.DUST).get(),2))
                .setMaxUses(5)
                .setXpPerTrade(12)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.POTATO,16))
                .setOutput(new ItemStackTemplate(MaterialType.NAQUADAH.getItem(MaterialItemType.NUGGET).get(),2))
                .setMaxUses(6)
                .setXpPerTrade(8)
                .setPriceMul(0.02f)
                .setForLevels(2)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.BREAD,3))
                .setOutput(new ItemStackTemplate(Items.STONE_PICKAXE,1))
                .setMaxUses(12)
                .setXpPerTrade(10)
                .setPriceMul(0.02f)
                .setForLevels(3)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.COOKED_CHICKEN,4))
                .setOutput(new ItemStackTemplate(MaterialType.NAQUADAH.getItem(MaterialItemType.RAW).get(),2))
                .setMaxUses(6)
                .setXpPerTrade(20)
                .setPriceMul(0.02f)
                .setForLevels(3)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.COOKED_RABBIT,6))
                .setOutput(new ItemStackTemplate(MaterialType.NAQUADAH.getItem(MaterialItemType.NUGGET).get(),27))
                .setMaxUses(12)
                .setXpPerTrade(10)
                .setPriceMul(0.02f)
                .setForLevels(3)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.COOKED_MUTTON,12))
                .setOutput(new ItemStackTemplate(MaterialType.NAQUADAH.getItem(MaterialItemType.DUST).get(),4))
                .setMaxUses(12)
                .setXpPerTrade(15)
                .setPriceMul(0.02f)
                .setForLevels(4)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.COOKED_BEEF, 6))
                .setOutput(new ItemStackTemplate(Items.IRON_SHOVEL,1))
                .setMaxUses(8)
                .setXpPerTrade(15)
                .setPriceMul(0.02f)
                .setForLevels(4)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.COOKED_PORKCHOP,8))
                .setOutput(new ItemStackTemplate(MaterialType.NAQUADAH.getItem(MaterialItemType.DUST).get(),3))
                .setMaxUses(10)
                .setXpPerTrade(10)
                .setPriceMul(0.02f)
                .setForLevels(4)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.CAKE,1))
                .setOutput(new ItemStackTemplate(MaterialType.NAQUADAH.getRaw().get().asItem(), 1))
                .setMaxUses(10)
                .setXpPerTrade(20)
                .setPriceMul(0.02f)
                .setForLevels(5)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(Items.PUMPKIN_PIE, 16))
                .setOutput(new ItemStackTemplate(Items.IRON_PICKAXE,1))
                .setMaxUses(4)
                .setXpPerTrade(32)
                .setPriceMul(0.02f)
                .setForLevels(5)
                .setForProfessions(SLAVE_MINER.get())
                .register()

                .setInput1(new ItemStackTemplate(JSGItems.FOOD_CHOCOLATE_BAR.get(),4))
                .setOutput(new ItemStackTemplate(MaterialType.NAQUADAH.getItem(MaterialItemType.RAW).get(),2))
                .setMaxUses(8)
                .setXpPerTrade(30)
                .setPriceMul(0.02f)
                .setForLevels(5)
                .setForProfessions(SLAVE_MINER.get())
                .register();
    }
}
