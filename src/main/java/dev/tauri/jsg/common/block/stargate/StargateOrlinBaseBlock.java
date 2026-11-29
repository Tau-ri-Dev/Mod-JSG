package dev.tauri.jsg.common.block.stargate;

import dev.tauri.jsg.api.config.JSGConfig;
import dev.tauri.jsg.api.registry.JSGSymbolTypes;
import dev.tauri.jsg.api.stargate.type.StargateType;
import dev.tauri.jsg.api.stargate.type.StargateTypes;
import dev.tauri.jsg.common.blockentity.stargate.StargateOrlinBaseBE;
import dev.tauri.jsgcore.common.item.notebook.PageNotebookItemFilled;
import dev.tauri.jsgcore.common.registry.CoreItems;
import dev.tauri.jsgcore.common.util.ItemNBT;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.Optional;

public class StargateOrlinBaseBlock extends StargateAbstractBaseBlock {
    public StargateOrlinBaseBlock() {
        super(STARGATE_BASE_PROPS.isRedstoneConductor((pState, level, pos) -> true));
        this.registerDefaultState(defaultBlockState().setValue(dev.tauri.jsgcore.common.blockstate.JSGProperties.ORLIN_BROKEN, false));
    }

    @Override
    public @NonNull StargateType<?> getStargateType() {
        return StargateTypes.ORLIN.get();
    }

    @Override
    public double getExplosionCraterRadius() {
        return 10;
    }

    @Override
    protected void createBlockStateDefinition(@NotNull StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(dev.tauri.jsgcore.common.blockstate.JSGProperties.ORLIN_BROKEN);
    }

    @Override
    protected boolean showGateInfo(Player player, InteractionHand hand, Level world, BlockPos pos) {
        if (world.isClientSide()) return false;
        if (!(world.getBlockEntity(pos) instanceof StargateOrlinBaseBE baseTile)) return false;

        var heldStack = player.getItemInHand(hand);
        if (heldStack.is(CoreItems.NOTEBOOK_PAGE_EMPTY.get())) {
            heldStack.shrink(1);
            player.addItem(baseTile.getAddressPage(JSGSymbolTypes.MILKYWAY.get(), heldStack, new int[]{1, 2, 3, 4, 5, 6}));
            return true;
        }

        var energyStorage = Optional.ofNullable(world.getCapability(Capabilities.Energy.BLOCK, pos, null));
        if (energyStorage.isEmpty()) return false;
        long energyStored = baseTile.getEnergyManager().getStorage().getTrueEnergyStored();
        var energyString = String.format("%,d", energyStored);
        var energyNeeded = baseTile.getEnergyRequiredToDial();
        if (energyNeeded == null) return false;
        var neededString = String.format("%,d", energyNeeded.energyToOpen);
        boolean hasEnergy = (energyStored >= energyNeeded.energyToOpen);
        double secondsLeft = baseTile.getEnergyManager().getSecondsToClose();
        var secondsLeftString = String.format("%.2f", Math.max(0, secondsLeft));

        player.sendSystemMessage(Component.translatable("chat.orlins.energyStored", (hasEnergy ? "§a" : "§c") + energyString, "§2" + neededString, "§2" + secondsLeftString));
        return true;
    }

    @Override
    @ParametersAreNonnullByDefault
    public void appendHoverText(ItemStack itemStack, Item.TooltipContext context, List<Component> components, TooltipFlag tooltipFlag) {
        if (ItemNBT.hasTag(itemStack)) {
            CompoundTag compound = ItemNBT.getOrCreateTag(itemStack);

            if (compound.contains("openCount")) {
                components.add(Component.translatable("block.jsg.stargate_orlin_base_block.open_count", compound.getIntOr("openCount", 0), JSGConfig.Stargate.stargateOrlinMaxOpenCount.get()));
            }
            if (compound.contains("notebook_page")) {
                var page = (CompoundTag) compound.get("notebook_page");
                if (page != null) {
                    var name = PageNotebookItemFilled.getComponentNameFromCompound(page);
                    components.add(name.copy().setStyle(Style.EMPTY.applyFormat(ChatFormatting.AQUA)));
                }
            }
        }
        super.appendHoverText(itemStack, context, components, tooltipFlag);
    }

    @Nullable
    @Override
    @ParametersAreNonnullByDefault
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new StargateOrlinBaseBE(pPos, pState);
    }

    @Override
    @ParametersAreNonnullByDefault
    public void setPlacedBy(Level level, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
        if (level.getBlockEntity(blockPos) instanceof StargateOrlinBaseBE baseTile) {
            baseTile.initializeFromItemStack(itemStack);
        }
        super.setPlacedBy(level, blockPos, blockState, livingEntity, itemStack);
    }

    @Override
    @ParametersAreNonnullByDefault
    public void neighborChanged(BlockState pState, Level pLevel, BlockPos pPos, Block pBlock, @Nullable Orientation pOrientation, boolean pIsMoving) {
        super.neighborChanged(pState, pLevel, pPos, pBlock, pOrientation, pIsMoving);
        if (pLevel.getBlockEntity(pPos) instanceof StargateOrlinBaseBE baseTile) {
            baseTile.redstonePowerUpdate(pLevel.hasNeighborSignal(pPos));
        }
    }

    @Override
    @ParametersAreNonnullByDefault
    public @NotNull VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        if (blockState.getValue(dev.tauri.jsgcore.common.blockstate.JSGProperties.RENDER_BLOCK_PROPERTY))
            return Shapes.block();
        if (dev.tauri.jsgcore.common.blockstate.JSGProperties.getDirectionByVerticalFacing(blockState.getValue(dev.tauri.jsgcore.common.blockstate.JSGProperties.FACING_VERTICAL_PROPERTY)) == null)
            return Shapes.create(0, 0, 0, 1, 0.4, 1);
        return Shapes.create(0, 0.25, 0, 1, 0.75, 1);
    }

    @Override
    @ParametersAreNonnullByDefault
    public boolean isSignalSource(BlockState pState) {
        return true;
    }

    @Override
    @ParametersAreNonnullByDefault
    public boolean hasAnalogOutputSignal(BlockState pState) {
        return true;
    }
}
