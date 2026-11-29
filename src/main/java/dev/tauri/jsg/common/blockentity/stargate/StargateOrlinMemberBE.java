package dev.tauri.jsg.common.blockentity.stargate;

import dev.tauri.jsg.api.config.JSGConfig;
import dev.tauri.jsg.common.registry.JSGBlockEntities;
import dev.tauri.jsg.common.registry.JSGBlocks;
import dev.tauri.jsgcore.common.util.ItemNBT;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;


public class StargateOrlinMemberBE extends StargateAbstractMemberBE {
    public StargateOrlinMemberBE(BlockPos pos, BlockState state) {
        super(JSGBlockEntities.STARGATE_ORLIN_MEMBER_BE.get(), pos, state);
    }

    @Override
    public Block getBaseBlock() {
        return JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get();
    }

    private int openCount = 0;

    public boolean isBroken() {
        return openCount >= JSGConfig.Stargate.stargateOrlinMaxOpenCount.get();
    }

    public void incrementOpenCount() {
        if (level == null || level.isClientSide()) return;
        openCount++;
        if (isBroken()) {
            level.setBlock(getBlockPos(), level.getBlockState(getBlockPos()).setValue(dev.tauri.jsgcore.common.blockstate.JSGProperties.ORLIN_BROKEN, true), 3);
        }
        setChanged();
    }

    public int getOpenCount() {
        return openCount;
    }

    public void initializeFromItemStack(ItemStack stack) {
        if (ItemNBT.hasTag(stack)) {
            CompoundTag compound = ItemNBT.getTag(stack);
            if (compound != null && compound.contains("openCount")) {
                openCount = compound.getIntOr("openCount", 0);
            }
        }
    }

    // ---------------------------------------------------------------------------------
    // NBT

    @Override
    public void saveAdditional(ValueOutput compound) {
        compound.putInt("openCount", openCount);

        super.saveAdditional(compound);
    }

    @Override
    protected void loadAdditional(ValueInput compound) {
        openCount = compound.getIntOr("openCount", 0);

        super.loadAdditional(compound);
    }
}
