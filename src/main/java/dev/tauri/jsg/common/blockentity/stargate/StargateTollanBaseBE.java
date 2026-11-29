package dev.tauri.jsg.common.blockentity.stargate;

import com.mojang.logging.annotations.MethodsReturnNonnullByDefault;
import dev.tauri.jsg.api.stargate.type.StargateType;
import dev.tauri.jsg.api.stargate.type.StargateTypes;
import dev.tauri.jsg.client.renderer.blockentity.stargate.StargateMilkyWayRendererState;
import dev.tauri.jsg.common.multistructure.mergehelper.StargateTollanMergeHelper;
import dev.tauri.jsg.common.registry.JSGBlockEntities;
import dev.tauri.jsg.common.stargate.manager.dialing.StargateAbstractDialingManager;
import dev.tauri.jsg.common.stargate.manager.dialing.StargateTollanDialingManager;
import dev.tauri.jsg.common.stargate.manager.state.StargateAbstractStateManager;
import dev.tauri.jsg.common.stargate.manager.state.StargateTollanStateManager;
import dev.tauri.jsgcore.common.symbol.pointoforigin.IPointOfOriginType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class StargateTollanBaseBE extends StargateMilkyWayBaseBE {
    public StargateTollanBaseBE(BlockPos pos, BlockState state) {
        super(JSGBlockEntities.STARGATE_TOLLAN_BASE_BE.get(), pos, state);
    }

    @Override
    public void generateMergeHelper() {
        // setup merge helper - client and server
        mergeHelper = new StargateTollanMergeHelper(this);
        mergeHelper.horizontalFacing = getBlockState().getValue(dev.tauri.jsgcore.common.blockstate.JSGProperties.FACING_HORIZONTAL_PROPERTY);
        mergeHelper.verticalFacing = dev.tauri.jsgcore.common.blockstate.JSGProperties.getDirectionByVerticalFacing(getBlockState().getValue(dev.tauri.jsgcore.common.blockstate.JSGProperties.FACING_VERTICAL_PROPERTY));
        mergeHelper.basePos = getBlockPos();
    }

    @Override
    public IPointOfOriginType getPointOfOriginType() {
        return StargateTypes.MILKYWAY.get();
    }

    @Override
    public StargateType<?> getStargateType() {
        return StargateTypes.TOLLAN.get();
    }

    @Override
    public StargateAbstractStateManager<StargateMilkyWayBaseBE, StargateMilkyWayRendererState> createStateManager() {
        return new StargateTollanStateManager(this);
    }

    @Override
    public StargateAbstractDialingManager<?> createDialingManager() {
        return new StargateTollanDialingManager(this);
    }
}
