package dev.tauri.jsg.datagen.loot;

import com.mojang.serialization.JavaOps;
import dev.tauri.jsg.api.JSGApi;
import dev.tauri.jsg.common.registry.JSGBlocks;
import dev.tauri.jsg.mapping.JSGLootMapping;
import dev.tauri.jsgcore.common.blockstate.JSGProperties;
import dev.tauri.jsgcore.common.registry.CoreItems;
import dev.tauri.jsgcore.common.registry.helper.RegistryObjectWrapper;
import dev.tauri.jsgcore.datagen.loot.CoreBlockLootTables;
import dev.tauri.jsgcore.mapping.datagen.JSGLootContext;
import dev.tauri.jsgcore.mapping.datagen.LootMapping;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyCustomDataFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.nbt.ContextNbtProvider;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProvider;
import org.jetbrains.annotations.NotNull;

public class JSGBlockLootTables extends CoreBlockLootTables {
    private static final NbtProvider BLOCK_ENTITY = ContextNbtProvider.INLINE_CODEC.parse(JavaOps.INSTANCE, LootContext.BlockEntityTarget.BLOCK_ENTITY.getSerializedName()).getOrThrow();

    public JSGBlockLootTables(JSGLootContext context) {
        super(context);
    }

    @Override
    protected void generate() {

        dropSelf(JSGBlocks.SG_REDSTONE_DIALER_I_BLOCK.get());
        dropSelf(JSGBlocks.SG_REDSTONE_STATE_O_BLOCK.get());

        dropSelf(JSGBlocks.ABYDOS_SAND.get());
        dropSelf(JSGBlocks.ABYDOS_SAND.get());
        dropAndCopyNBT(JSGBlocks.DHD_MILKYWAY.get(), CopyCustomDataFunction.copyData(BLOCK_ENTITY).copy("stateManager.parts", "parts").copy("itemStackHandler", "itemHandler"));
        dropAndCopyNBT(JSGBlocks.DHD_PEGASUS.get(), CopyCustomDataFunction.copyData(BLOCK_ENTITY).copy("stateManager.parts", "parts").copy("itemStackHandler", "itemHandler"));
        dropSelf(JSGBlocks.TOASTER.get());
        dropSelf(JSGBlocks.PRINTER.get());

        dropAndCopyNBT(JSGBlocks.STARGATE_MILKYWAY_BASE_BLOCK.get(), CopyCustomDataFunction.copyData(BLOCK_ENTITY).copy("itemHandler", "itemHandler").copy("config", "config").copy("stargateEnergyManager", "stargateEnergyManager").copy("stargateId", "stargateId").copy("staticAddresses", "staticAddresses"));
        dropSelf(JSGBlocks.STARGATE_MILKYWAY_CHEVRON_BLOCK.get());
        dropSelf(JSGBlocks.STARGATE_MILKYWAY_RING_BLOCK.get());

        dropAndCopyNBT(JSGBlocks.STARGATE_PEGASUS_BASE_BLOCK.get(), CopyCustomDataFunction.copyData(BLOCK_ENTITY).copy("itemHandler", "itemHandler").copy("config", "config").copy("stargateEnergyManager", "stargateEnergyManager").copy("stargateId", "stargateId").copy("staticAddresses", "staticAddresses"));
        dropSelf(JSGBlocks.STARGATE_PEGASUS_CHEVRON_BLOCK.get());
        dropSelf(JSGBlocks.STARGATE_PEGASUS_RING_BLOCK.get());

        dropAndCopyNBT(JSGBlocks.STARGATE_UNIVERSE_BASE_BLOCK.get(), CopyCustomDataFunction.copyData(BLOCK_ENTITY).copy("itemHandler", "itemHandler").copy("config", "config").copy("stargateEnergyManager", "stargateEnergyManager").copy("stargateId", "stargateId").copy("staticAddresses", "staticAddresses"));
        dropSelf(JSGBlocks.STARGATE_UNIVERSE_CHEVRON_BLOCK.get());
        dropSelf(JSGBlocks.STARGATE_UNIVERSE_RING_BLOCK.get());

        dropAndCopyNBT(JSGBlocks.STARGATE_MOVIE_BASE_BLOCK.get(), CopyCustomDataFunction.copyData(BLOCK_ENTITY).copy("itemHandler", "itemHandler").copy("config", "config").copy("stargateEnergyManager", "stargateEnergyManager").copy("stargateId", "stargateId").copy("staticAddresses", "staticAddresses"));
        dropSelf(JSGBlocks.STARGATE_MOVIE_CHEVRON_BLOCK.get());
        dropSelf(JSGBlocks.STARGATE_MOVIE_RING_BLOCK.get());

        dropAndCopyNBT(JSGBlocks.STARGATE_TOLLAN_BASE_BLOCK.get(), CopyCustomDataFunction.copyData(BLOCK_ENTITY).copy("itemHandler", "itemHandler").copy("config", "config").copy("stargateEnergyManager", "stargateEnergyManager").copy("stargateId", "stargateId").copy("staticAddresses", "staticAddresses"));
        dropSelf(JSGBlocks.STARGATE_TOLLAN_CHEVRON_BLOCK.get());
        dropSelf(JSGBlocks.STARGATE_TOLLAN_RING_BLOCK.get());

        add(JSGBlocks.STARGATE_ORLIN_MEMBER_BLOCK.get(), LootTable.lootTable()
                .withPool(applyExplosionCondition(JSGBlocks.STARGATE_ORLIN_MEMBER_BLOCK.get(), LootPool.lootPool()
                        .setRolls(LootMapping.exactly(1))
                        .setBonusRolls(LootMapping.bonusRolls(0))
                        .add(LootItem.lootTableItem(JSGBlocks.STARGATE_ORLIN_MEMBER_BLOCK.get()).apply(CopyCustomDataFunction.copyData(BLOCK_ENTITY).copy("openCount", "openCount")))
                        .when(JSGLootMapping.hasState(JSGBlocks.STARGATE_ORLIN_MEMBER_BLOCK.get(), JSGProperties.ORLIN_BROKEN, false))
                ))
                .withPool(applyExplosionCondition(JSGBlocks.STARGATE_ORLIN_MEMBER_BLOCK.get(), LootPool.lootPool()
                        .setRolls(LootMapping.exactly(1))
                        .setBonusRolls(LootMapping.bonusRolls(0))
                        .add(LootItem.lootTableItem(Items.COPPER_INGOT).apply(SetItemCountFunction.setCount(LootMapping.between(0, 2))))
                        .when(JSGLootMapping.hasState(JSGBlocks.STARGATE_ORLIN_MEMBER_BLOCK.get(), JSGProperties.ORLIN_BROKEN, true))
                ))
                .withPool(applyExplosionCondition(JSGBlocks.STARGATE_ORLIN_MEMBER_BLOCK.get(), LootPool.lootPool()
                        .setRolls(LootMapping.exactly(1))
                        .setBonusRolls(LootMapping.bonusRolls(0))
                        .add(LootItem.lootTableItem(Items.REDSTONE).apply(SetItemCountFunction.setCount(LootMapping.between(0, 3))))
                        .when(JSGLootMapping.hasState(JSGBlocks.STARGATE_ORLIN_MEMBER_BLOCK.get(), JSGProperties.ORLIN_BROKEN, true))
                ))
                .withPool(applyExplosionCondition(JSGBlocks.STARGATE_ORLIN_MEMBER_BLOCK.get(), LootPool.lootPool()
                        .setRolls(LootMapping.exactly(1))
                        .setBonusRolls(LootMapping.bonusRolls(0))
                        .add(LootItem.lootTableItem(Items.PAPER).apply(SetItemCountFunction.setCount(LootMapping.between(1, 2))))
                        .when(JSGLootMapping.hasState(JSGBlocks.STARGATE_ORLIN_MEMBER_BLOCK.get(), JSGProperties.ORLIN_BROKEN, true))
                ))
        );
        add(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get(), LootTable.lootTable()
                .withPool(applyExplosionCondition(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get(), LootPool.lootPool()
                        .setRolls(LootMapping.exactly(1))
                        .setBonusRolls(LootMapping.bonusRolls(0))
                        .add(LootItem.lootTableItem(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get()).apply(CopyCustomDataFunction.copyData(BLOCK_ENTITY).copy("openCount", "openCount").copy("notebook_page", "notebook_page").copy("stargateEnergyManager", "stargateEnergyManager").copy("stargateId", "stargateId").copy("staticAddresses", "staticAddresses")))
                        .when(JSGLootMapping.hasState(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get(), JSGProperties.ORLIN_BROKEN, false))
                ))
                .withPool(applyExplosionCondition(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get(), LootPool.lootPool()
                        .setRolls(LootMapping.exactly(1))
                        .setBonusRolls(LootMapping.bonusRolls(0))
                        .add(LootItem.lootTableItem(Items.COPPER_INGOT).apply(SetItemCountFunction.setCount(LootMapping.between(1, 3))))
                        .when(JSGLootMapping.hasState(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get(), JSGProperties.ORLIN_BROKEN, true))
                ))
                .withPool(applyExplosionCondition(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get(), LootPool.lootPool()
                        .setRolls(LootMapping.exactly(1))
                        .setBonusRolls(LootMapping.bonusRolls(0))
                        .add(LootItem.lootTableItem(Items.REDSTONE).apply(SetItemCountFunction.setCount(LootMapping.between(0, 2))))
                        .when(JSGLootMapping.hasState(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get(), JSGProperties.ORLIN_BROKEN, true))
                ))
                .withPool(applyExplosionCondition(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get(), LootPool.lootPool()
                        .setRolls(LootMapping.exactly(1))
                        .setBonusRolls(LootMapping.bonusRolls(0))
                        .add(LootItem.lootTableItem(CoreItems.NOTEBOOK_PAGE_EMPTY.get()).apply(SetItemCountFunction.setCount(LootMapping.between(0, 1))))
                        .when(JSGLootMapping.hasState(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get(), JSGProperties.ORLIN_BROKEN, true))
                ))
        );
    }

    @Override
    @NotNull
    protected Iterable<Block> getKnownBlocks() {
        return JSGApi.REGISTRY_HELPER.block().getEntries().stream().map(RegistryObjectWrapper::get)::iterator;
    }

    protected void dropAndCopyNBT(Block block, CopyCustomDataFunction.Builder copyNbtFunctionBuilder) {
        this.add(block, LootTable.lootTable().withPool((LootPool.Builder) this.applyExplosionCondition(block, LootPool.lootPool().setRolls(LootMapping.exactly(1)).setBonusRolls(LootMapping.bonusRolls(0)).add(LootItem.lootTableItem(block).apply(copyNbtFunctionBuilder)))));
    }
}
