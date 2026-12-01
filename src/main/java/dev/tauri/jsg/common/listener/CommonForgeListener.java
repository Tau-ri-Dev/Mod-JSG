package dev.tauri.jsg.common.listener;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import dev.tauri.jsg.JSG;
import dev.tauri.jsg.common.blockentity.dialhomedevice.DHDAbstractBE;
import dev.tauri.jsg.common.entity.behaviour.DialGateBehaviour;
import dev.tauri.jsg.common.recipes.PageAndUniverseDialerRecipe;
import dev.tauri.jsg.common.recipes.StargateOrlinBaseBlockRecipe;
import dev.tauri.jsg.common.recipes.UniverseDialerCloneRecipe;
import dev.tauri.jsg.common.registry.JSGVillagers;
import dev.tauri.jsg.common.registry.util.VillagerUtil;
import dev.tauri.jsg.common.stargate.network.StargateNetwork;
import dev.tauri.jsgcore.common.definition.material.MaterialOreVariant;
import dev.tauri.jsgcore.common.definition.material.MaterialType;
import dev.tauri.jsgcore.common.util.CreativeItemsChecker;
import dev.tauri.jsgcore.mapping.CommonMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.*;
import java.util.concurrent.Executor;


@EventBusSubscriber(modid = JSG.MOD_ID)
public class CommonForgeListener {
    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Pre e) {
        var p = e.getPlayer();
        var i = e.getItemEntity().getItem();
        if (CreativeItemsChecker.canInteractWith(i, p.isCreative())) return;
        e.setCanPickup(net.minecraft.util.TriState.FALSE);
    }

    @SubscribeEvent
    public static void onVillagerSpawn(net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent event) {
        if (!(event.getEntity() instanceof Villager villager)) return;
        if (JSGVillagers.isPriest(villager.getVillagerData().profession().value())) {
            villager.getBrain().addActivity(Activity.IDLE, ImmutableList.of(Pair.of(0, new DialGateBehaviour())), Set.of(), Set.of());
        }

        // todo: fix activity not being set after profession change
        if (villager.getVillagerData().profession().value() == JSGVillagers.SLAVE_MINER.get()) {
            villager.getBrain().addActivity(Activity.WORK, VillagerUtil.getWorkPackageForSlave((blockState) ->
                    Arrays.stream(MaterialOreVariant.values()).map(v -> MaterialType.NAQUADAH.getOre(v).get())
                            .anyMatch(block -> block == blockState.getBlock()), 0.5F), ImmutableSet.of(Pair.of(MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT)), Set.of());
            villager.getInventory().setItem(0, new ItemStack(Items.IRON_PICKAXE));
        }
        JSGVillagers.checkAndGetCustomType(villager).ifPresent(villagerType -> villager.setVillagerData(villager.getVillagerData().withType(BuiltInRegistries.VILLAGER_TYPE.wrapAsHolder(villagerType))));
    }

    @SubscribeEvent
    public static void onVillagerTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Villager villager && !villager.level().isClientSide()) {

            if ((villager.tickCount + villager.getId()) % 24000 == 0) {
                VillagerProfession profession = villager.getVillagerData().profession().value();

                if (JSGVillagers.isPriest(profession)) {
                    restockVillagerTrades(villager);
                }
            }
        }
    }

    private static void restockVillagerTrades(Villager villager) {
        MerchantOffers offers = villager.getOffers();
        boolean upgraded = false;

        for (MerchantOffer offer : offers) {
            if (offer.isOutOfStock() || offer.getUses() > 0) {
                offer.resetUses();
                upgraded = true;
            }
        }

        if (upgraded) {
            villager.setOffers(offers);
            villager.level().broadcastEntityEvent(villager, (byte) 14);
        }
    }

    @SubscribeEvent
    public static void onArrowHit(ProjectileImpactEvent event) {
        boolean isSnowball = event.getProjectile() instanceof Snowball;
        var result = event.getRayTraceResult();
        if (result.getType() != HitResult.Type.BLOCK) return;
        if (event.getEntity().level().isClientSide()) return;
        var be = event.getProjectile().level().getBlockEntity(BlockPos.containing(event.getRayTraceResult().getLocation()));
        var be2 = event.getProjectile().level().getBlockEntity(BlockPos.containing(event.getRayTraceResult().getLocation().add(0, -1, 0)));
        DHDAbstractBE dhdTile;
        if (!(be instanceof DHDAbstractBE dhdTile1)) {
            if (!(be2 instanceof DHDAbstractBE dhdTile2)) return;
            else dhdTile = dhdTile2;
        } else dhdTile = dhdTile1;
        if (!dhdTile.isLinked()) return;
        var gate = dhdTile.getLinkedDevice();
        if (gate != null) {
            if (gate.getDialingManager().getDialedAddress().size() == 6) {
                dhdTile.pushSymbolButton(dhdTile.getSymbolType().getOrigin(), null, false);
                return;
            }
            if (gate.getDialingManager().getDialedAddress().size() == 7 && dhdTile.getSymbolType().getBRB() != null) {
                dhdTile.pushSymbolButton(dhdTile.getSymbolType().getBRB(), null, false);
                return;
            }
        }

        int symbolsCount = isSnowball ? 3 : 1;
        var r = new Random();
        for (int i = 0; i < symbolsCount; i++)
            dhdTile.pushSymbolButton(dhdTile.getSymbolType().getRandomSymbol(r), null, false);
    }

    @SubscribeEvent
    public static void onServerResourceReload(AddServerReloadListenersEvent event) {
        event.addListener(JSG.rl("recipes"), (PreparableReloadListener.SharedState pSharedState,
                           Executor pBackgroundExecutor,
                           PreparableReloadListener.PreparationBarrier pPreparationBarrier,
                           Executor pGameExecutor) -> pPreparationBarrier.wait(Unit.INSTANCE).thenRunAsync(() -> {
            var recipesManager = event.getServerResources().getRecipeManager();
            // getRecipes() is an immutable view on 1.21 - copy before adding
            var recipes = new java.util.ArrayList<net.minecraft.world.item.crafting.RecipeHolder<?>>(recipesManager.getRecipes());

            recipes.add(new RecipeHolder<>(UniverseDialerCloneRecipe.ID, new UniverseDialerCloneRecipe()));
            recipes.add(new RecipeHolder<>(PageAndUniverseDialerRecipe.ID, new PageAndUniverseDialerRecipe()));
            recipes.add(new RecipeHolder<>(StargateOrlinBaseBlockRecipe.ID, new StargateOrlinBaseBlockRecipe()));

            ObfuscationReflectionHelper.setPrivateValue(RecipeManager.class, recipesManager, CommonMapping.createRecipeMap(recipes), "recipes");
            JSG.logger.info("Recipes successfully reloaded!");
        }, pGameExecutor));
    }

    private static final List<ResourceKey<LevelStem>> REMOVED_LEVELS = new ArrayList<>();

    @SubscribeEvent
    public static void checkSGNIntegrity(ServerAboutToStartEvent event) {
        var server = event.getServer();
        var registry = server.registryAccess().lookup(Registries.LEVEL_STEM);
        REMOVED_LEVELS.clear();
        if (registry.isEmpty()) return;
        if (!(registry.get() instanceof MappedRegistry<LevelStem> mappedRegistry)) return;
        mappedRegistry.registryKeySet().stream()
                .filter(registryEntry -> !DimensionType.getStorageFolder(ResourceKey.create(Registries.DIMENSION, registryEntry.identifier()), server.getWorldPath(LevelResource.ROOT)).toFile().exists())
                .forEach(REMOVED_LEVELS::add);
    }

    @SubscribeEvent
    public static void updateSGNIntegrity(ServerStartedEvent event) {
        REMOVED_LEVELS.forEach(registryEntry -> StargateNetwork.INSTANCE.removeStargatesCauseDimDeleted(registryEntry));
        REMOVED_LEVELS.clear();
        StargateNetwork.INSTANCE.checkForInvalidDims();
    }
}
