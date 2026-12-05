package dev.tauri.jsg.common.worldgen.generator;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.api.config.JSGConfig;
import dev.tauri.jsg.api.item.IDHDPartItem;
import dev.tauri.jsg.api.stargate.network.address.StargateAddress;
import dev.tauri.jsg.api.util.GeneratedStargate;
import dev.tauri.jsg.api.util.IStargateGenerator;
import dev.tauri.jsg.common.block.dialhomedevice.DHDAbstractBlock;
import dev.tauri.jsg.common.blockentity.dialhomedevice.DHDAbstractBE;
import dev.tauri.jsg.common.blockentity.stargate.StargateAbstractBaseBE;
import dev.tauri.jsg.common.blockentity.stargate.StargateClassicBaseBE;
import dev.tauri.jsg.common.helpers.StargateLinkingHelper;
import dev.tauri.jsg.common.registry.JSGItems;
import dev.tauri.jsgcore.common.blockentity.CamouflageBE;
import dev.tauri.jsgcore.common.blockentity.IUpgradable;
import dev.tauri.jsgcore.common.config.ingame.IConfigurable;
import dev.tauri.jsgcore.common.definition.material.MaterialType;
import dev.tauri.jsgcore.common.helper.BlockHelper;
import dev.tauri.jsgcore.common.helper.BlockPosHelper;
import dev.tauri.jsgcore.common.helper.ItemEnergyHelper;
import dev.tauri.jsgcore.common.helper.ItemHandlerHelper;
import dev.tauri.jsgcore.common.power.JSGEnergyStorage;
import dev.tauri.jsgcore.common.registry.CoreItems;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Map;
import java.util.Objects;

@SuppressWarnings("unused")
public class StargateGenerator implements IStargateGenerator {
    @Override
    public void setStargateEnergyInternalSmart(IStargateGenerator.PlacementConfig config, long energy) {
        var stargateCapacity = (long) (JSGConfig.Stargate.stargateEnergyStorage.get() / 4f);
        config.stargateEnergyInternal = Math.min(stargateCapacity, energy);
        var toCaps = (energy - config.stargateEnergyInternal);
        while (toCaps > 0) {
            var capacity = Math.min(stargateCapacity, toCaps);
            config.crystals.add(Pair.of(capacity, false));
            toCaps -= stargateCapacity;
        }
    }


    @Nullable
    public GeneratedStargate generateStargate(@Nonnull IStargateGenerator.PlacementConfig conf) {
        return generateStargate(conf, true);
    }

    /**
     * Generates merged gate with base block at specified position in config
     *
     * @param conf - your placement configuration
     * @return generated gate
     */
    @Nullable
    public GeneratedStargate generateStargate(@Nonnull IStargateGenerator.PlacementConfig conf, boolean replaceMemberBlocks) {
        if (conf.world == null) return null;
        if (conf.gateBasePos == null) return null;

        Block dhdBlock = conf.gateType.getDHDBlock();
        BlockState gateBaseBlockState = conf.gateType.getBaseBlock().defaultBlockState();
        Item crystalGlyphUpgrade = conf.gateType.symbolType.get().getGlyphUpgrade();

        // Place base block
        if (!conf.baseInPlace)
            conf.world.setBlock(conf.gateBasePos, gateBaseBlockState.setValue(dev.tauri.jsgcore.common.blockstate.JSGProperties.FACING_HORIZONTAL_PROPERTY, conf.gateFacing).setValue(dev.tauri.jsgcore.common.blockstate.JSGProperties.FACING_VERTICAL_PROPERTY, dev.tauri.jsgcore.common.blockstate.JSGProperties.getVerticalFacingByDirection(conf.gateVerticalFacing)), 16 | 2);

        StargateAbstractBaseBE<?, ?> gateTile;
        try {
            gateTile = (StargateAbstractBaseBE<?, ?>) conf.world.getBlockEntity(conf.gateBasePos);
        } catch (Exception e) {
            JSG.logger.error("Error while generating gate at " + BlockHelper.blockPosToBetterString(conf.gateBasePos) + " in " + conf.world.dimension(), e);
            return null;
        }
        if (gateTile == null) return null;

        var mergeHelper = gateTile.getMergeHelper();

        // Place member blocks
        for (Map.Entry<BlockPos, BlockState> e : mergeHelper.getBlocks(true).entrySet()) {
            var currentState = conf.world.getBlockState(e.getKey());
            var isMemberBlock = (currentState.getBlock() == e.getValue().getBlock());
            if (replaceMemberBlocks || !isMemberBlock) {
                conf.world.setBlock(e.getKey(), e.getValue(), 16 | 2);
                if (!isMemberBlock && conf.world.getBlockEntity(e.getKey()) instanceof CamouflageBE camoBE) {
                    camoBE.setCamoBlock(currentState);
                }
            }
        }
        mergeHelper.updateMemberStateAndCheck(true);
        gateTile.refresh();

        if (conf.stargateConfig != null && gateTile instanceof IConfigurable configTile) {
            configTile.setConfig(conf.stargateConfig.apply(configTile.getConfig()));
        }

        gateTile.getEnergyManager().getStorage().setEnergy(conf.stargateEnergyInternal, true);

        if (gateTile instanceof IUpgradable upgradable) {
            int nextSlot = 0;
            boolean isTypeCrystalIn = false;
            ItemHandlerHelper.clearInventory(upgradable.getItemHandler());
            if (conf.upgrades.contains(IStargateGenerator.StargateUpgradesEnum.GLYPH_CRYSTAL_STARGATE))
                ItemUtil.insertItemReturnRemaining(upgradable.getItemHandler(), nextSlot++, new ItemStack(JSGItems.CRYSTAL_ADDRESS_EXTENDED.get(), 1), false, null);
            if (conf.upgrades.contains(IStargateGenerator.StargateUpgradesEnum.GLYPH_CRYSTAL_MW)) {
                ItemUtil.insertItemReturnRemaining(upgradable.getItemHandler(), nextSlot++, new ItemStack(JSGItems.CRYSTAL_GLYPH_MILKYWAY.get(), 1), false, null);
                if (conf.gateType.symbolType.get().getGlyphUpgrade() == JSGItems.CRYSTAL_GLYPH_MILKYWAY.get())
                    isTypeCrystalIn = true;
            }
            if (conf.upgrades.contains(IStargateGenerator.StargateUpgradesEnum.GLYPH_CRYSTAL_PEG)) {
                ItemUtil.insertItemReturnRemaining(upgradable.getItemHandler(), nextSlot++, new ItemStack(JSGItems.CRYSTAL_GLYPH_PEGASUS.get(), 1), false, null);
                if (conf.gateType.symbolType.get().getGlyphUpgrade() == JSGItems.CRYSTAL_GLYPH_PEGASUS.get())
                    isTypeCrystalIn = true;
            }
            if (conf.upgrades.contains(IStargateGenerator.StargateUpgradesEnum.GLYPH_CRYSTAL_UNI)) {
                ItemUtil.insertItemReturnRemaining(upgradable.getItemHandler(), nextSlot++, new ItemStack(JSGItems.CRYSTAL_GLYPH_UNIVERSE.get(), 1), false, null);
                if (conf.gateType.symbolType.get().getGlyphUpgrade() == JSGItems.CRYSTAL_GLYPH_UNIVERSE.get())
                    isTypeCrystalIn = true;
            }

            if (!isTypeCrystalIn && nextSlot < 4 && conf.upgrades.contains(IStargateGenerator.StargateUpgradesEnum.GLYPH_CRYSTAL_TYPE)) {
                ItemUtil.insertItemReturnRemaining(upgradable.getItemHandler(), nextSlot, new ItemStack(crystalGlyphUpgrade, 1), false, null);
            }

            if (conf.upgrades.contains(IStargateGenerator.StargateUpgradesEnum.UPGRADE_IRIS_TITANIUM))
                ItemUtil.insertItemReturnRemaining(upgradable.getItemHandler(), 8, new ItemStack(JSGItems.UPGRADE_IRIS.get(), 1), false, null);
            if (conf.upgrades.contains(IStargateGenerator.StargateUpgradesEnum.UPGRADE_IRIS_TRINIUM))
                ItemUtil.insertItemReturnRemaining(upgradable.getItemHandler(), 8, new ItemStack(JSGItems.UPGRADE_IRIS_TRINIUM.get(), 1), false, null);
            if (conf.upgrades.contains(IStargateGenerator.StargateUpgradesEnum.UPGRADE_SHIELD))
                ItemUtil.insertItemReturnRemaining(upgradable.getItemHandler(), 8, new ItemStack(JSGItems.UPGRADE_SHIELD.get(), 1), false, null);
            if (conf.upgrades.contains(IStargateGenerator.StargateUpgradesEnum.UPGRADE_IRIS_CREATIVE))
                ItemUtil.insertItemReturnRemaining(upgradable.getItemHandler(), 8, new ItemStack(JSGItems.UPGRADE_IRIS_CREATIVE.get(), 1), false, null);

            nextSlot = 4;
            for (Pair<Long, Boolean> e : conf.crystals) {
                if (nextSlot >= 7) break;
                ItemStack capacitor;
                if (e.second()) {
                    capacitor = new ItemStack(CoreItems.CRYSTAL_ENERGY_CREATIVE.get());
                } else {
                    if (e.first() < 0) continue;
                    capacitor = new ItemStack(CoreItems.CRYSTAL_ENERGY_BASIC.get());
                    var storage = java.util.Optional.ofNullable(ItemEnergyHelper.getStorage(capacitor)).orElseThrow();
                    if (storage instanceof JSGEnergyStorage jsgEnergyStorage)
                        jsgEnergyStorage.receiveLongEnergy(e.first(), false);
                    else try (var transaction = Transaction.openRoot()) {
                        storage.insert(JSGEnergyStorage.regularEnergy(e.first()), transaction);
                        transaction.commit();
                    }
                }
                ItemUtil.insertItemReturnRemaining(upgradable.getItemHandler(), nextSlot++, capacitor, false, null);
            }
        }

        if (gateTile instanceof StargateClassicBaseBE<?> classicTile) {
            classicTile.currentPowerTier = 0;
            classicTile.updatePowerTier();
            classicTile.getIrisManager().setIrisMode(conf.irisMode);
            classicTile.getIrisManager().setIrisCode(conf.irisCode);
        }


        // DHD
        if (conf.dhdPos != null && dhdBlock != null) {
            var dhdState = conf.world.getBlockState(conf.dhdPos);
            if (!(dhdState.getBlock() instanceof DHDAbstractBlock)) {
                int dhdRotation = conf.dhdRotation;
                if (dhdRotation < 0) {
                    dhdRotation = BlockPosHelper.getIntDHDRotationFromFacing(conf.gateFacing, (conf.gateFacing == Direction.WEST || conf.gateFacing == Direction.EAST));
                }
                BlockState dhdBlockState = dhdBlock.defaultBlockState().setValue(dev.tauri.jsgcore.common.blockstate.JSGProperties.ROTATION_PROPERTY, dhdRotation);
                conf.world.setBlock(conf.dhdPos, dhdBlockState, 16 | 2);
            }
            DHDAbstractBE dhdTile = ((DHDAbstractBE) Objects.requireNonNull(conf.world.getBlockEntity(conf.dhdPos)));

            dhdTile.getStateManager().assemblePart((IDHDPartItem) dhdTile.getControlCrystal(), new ItemStack(dhdTile.getControlCrystal()));
            var dhdInv = dhdTile.getItemHandler();

            if (conf.upgrades.contains(IStargateGenerator.StargateUpgradesEnum.DHD_DIALING_EXTENDED)) {
                for (var i = 0; i < dhdInv.size(); i++) {
                    if (!dhdInv.getResource(i).isEmpty()) continue;
                    ItemUtil.insertItemReturnRemaining(dhdTile.getItemHandler(), i, new ItemStack(JSGItems.CRYSTAL_ADDRESS_DIALING_EXTENDED.get()), false, null);
                    break;
                }
            }

            if (conf.dhdFluid >= 0) {
                var tank = dhdTile.getReactorManager().getTank();
                if (tank != null)
                    tank.setFluid(new FluidStack(MaterialType.REFINED_NAQUADAH.getFluid().get(), conf.dhdFluid));
            }

            StargateLinkingHelper.updateLinkedGate(conf.world, conf.gateBasePos, conf.dhdPos);
        }


        Identifier biomePath = conf.world.getBiome(conf.gateBasePos).unwrapKey().orElse(Biomes.FOREST).identifier();
        StargateAddress gateAddress = gateTile.getStargateAddress(conf.addressSymbolTypeToReturn);
        return new GeneratedStargate(gateAddress, biomePath.getPath(), true, gateTile.getPointOfOrigin());
    }
}
