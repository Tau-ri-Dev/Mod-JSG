package dev.tauri.jsg.api.stargate;

import com.mojang.logging.annotations.MethodsReturnNonnullByDefault;
import dev.tauri.jsg.api.JSGApi;
import dev.tauri.jsg.api.registry.JSGScheduledTaskTypes;
import dev.tauri.jsg.api.registry.JSGSymbolUsages;
import dev.tauri.jsg.api.sound.StargateSoundEventEnum;
import dev.tauri.jsg.api.sound.StargateSoundPositionedEnum;
import dev.tauri.jsg.api.stargate.iris.codesender.CodeSender;
import dev.tauri.jsg.api.stargate.listener.IStargateListenerHandler;
import dev.tauri.jsg.api.stargate.manager.*;
import dev.tauri.jsg.api.stargate.network.IStargateNetwork;
import dev.tauri.jsg.api.stargate.network.StargatePos;
import dev.tauri.jsg.api.stargate.network.address.StargateAddress;
import dev.tauri.jsg.api.stargate.type.StargateType;
import dev.tauri.jsg.api.util.IStargateGenerator;
import dev.tauri.jsgcore.common.blockentity.*;
import dev.tauri.jsgcore.common.entity.BiomeOverlayInstance;
import dev.tauri.jsgcore.common.integration.ComputerDeviceProvider;
import dev.tauri.jsgcore.common.integration.sable.ResolvedLevelPos;
import dev.tauri.jsgcore.common.loader.PointOfOriginsLoader;
import dev.tauri.jsgcore.common.multistructure.merging.IMergeHelper;
import dev.tauri.jsgcore.common.power.JSGEnergyStorage;
import dev.tauri.jsgcore.common.registry.CoreBiomeOverlays;
import dev.tauri.jsgcore.common.registry.CoreStateTypes;
import dev.tauri.jsgcore.common.sound.IPositionedSound;
import dev.tauri.jsgcore.common.sound.ISoundEvent;
import dev.tauri.jsgcore.common.symbol.SymbolInterface;
import dev.tauri.jsgcore.common.symbol.SymbolType;
import dev.tauri.jsgcore.common.symbol.SymbolUtil;
import dev.tauri.jsgcore.common.symbol.pointoforigin.IPointOfOriginType;
import dev.tauri.jsgcore.common.symbol.pointoforigin.PointOfOrigin;
import dev.tauri.jsgcore.common.util.ItemNBT;
import dev.tauri.jsgcore.common.util.JSGAxisAlignedBB;
import dev.tauri.jsgcore.common.util.RotationUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;
import java.util.function.Predicate;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public interface Stargate<E extends JSGEnergyStorage> extends IPreparable, ITickable, PointOfOriginProvider, ScheduledTaskExecutorInterface, IStateProvider, ComputerDeviceProvider {
    /**
     * @deprecated Use value from config: JSGConfig.Stargate.sableRelativeAddressPosRange
     */
    @Deprecated(forRemoval = true, since = "7.0.0.7")
    int RELATIVE_ADDRESS_POS_RANGE = 16;

    static int[] getRandomSymbolsToDisplay(int maxSymbols, Predicate<Integer> shouldDisplaySymbol) {
        var symbolsToDisplay = new ArrayList<Integer>();
        if (maxSymbols < 1) return new int[0];
        if (maxSymbols > 8) maxSymbols = 8;
        for (var i = 1; i <= maxSymbols; i++) {
            if (shouldDisplaySymbol.test(i))
                symbolsToDisplay.add(i);
        }
        if (shouldDisplaySymbol.test(9))
            symbolsToDisplay.add(9);
        var symbolToDisplayArray = new int[symbolsToDisplay.size()];
        for (var i = 0; i < symbolsToDisplay.size(); i++) {
            symbolToDisplayArray[i] = symbolsToDisplay.get(i);
        }
        return symbolToDisplayArray;
    }

    @Nullable
    @ParametersAreNonnullByDefault
    static PointOfOrigin getOriginFor(IPointOfOriginType pointOfOriginType, ResourceKey<Level> dimension, BiomeOverlayInstance biomeOverlayInstance) {
        return Optional.ofNullable(PointOfOriginsLoader.INSTANCE.getOriginFor(pointOfOriginType, dimension, biomeOverlayInstance)).orElse(pointOfOriginType.getDefaultPoO());
    }

    private BlockEntity self() {
        return (BlockEntity) this;
    }

    // stargate methods
    UUID getId();

    void setId(UUID id);

    long getTime();

    void initStargatePos();

    StargatePos getStargatePos();

    default boolean is(@Nullable Stargate<?> stargate) {
        if (stargate == null) return false;
        return stargate.getStargatePos().equals(getStargatePos());
    }

    default boolean is(@Nullable StargatePos stargatePos) {
        if (stargatePos == null) return false;
        return stargatePos.equals(getStargatePos());
    }

    default BlockPos getGateCenterPos() {
        return relative(new BlockPos(0, 4, 0));
    }

    SymbolType<?> getSymbolType();

    StargateType<?> getStargateType();

    default int getMaxChevrons() {
        return 9;
    }

    default boolean receiveIrisCode(CodeSender sender, String code) {
        return false;
    }

    default boolean isRIGAllowed() {
        return false;
    }

    boolean isBlackHoleEffected();

    default boolean isGateBurried() {
        return false;
    }

    default void onBlockBroken() {
        getNetwork().removeStargate(getStargatePos());
    }

    default void onGateBroken() {
        onBlockBroken();
        onGateUnmerged(false);
    }

    void onGateUnmerged(boolean external);

    void onGateMerged();

    default int getOpenSoundDelay() {
        return JSGScheduledTaskTypes.STARGATE_OPEN_SOUND.get().waitTicks();
    }

    default int getCloseSoundDelay() {
        return JSGScheduledTaskTypes.STARGATE_CLOSE_SOUND.get().waitTicks();
    }

    default boolean sendIrisCode(CodeSender sender, String code) {
        return getDialingManager().getConnection().callConnected((conn, sg) -> {
            if (!conn.getStatus().full()) return false;
            return sg.receiveIrisCode(sender, code);
        }, () -> false);
    }

    IStargateNetwork getNetwork();

    void regenerateStargate(IStargateGenerator.PlacementConfig pConfig);

    void tryRegenerateStargateIfNeeded();

    Map<SymbolType<?>, StargateAddress> getAddressMap();

    Map<SymbolType<?>, StargateAddress> getAddressMapStatic();

    @Nullable
    StargateAddress getStargateAddress(SymbolType<?> symbolType);

    @Nullable
    StargateAddress getStargateAddressStatic(SymbolType<?> symbolType);

    void setGateAddress(SymbolType<?> symbolType, StargateAddress stargateAddress);

    void setStaticGateAddress(SymbolType<?> symbolType, StargateAddress stargateAddress);

    default void generateAddresses(boolean reset) {
        var level = blockPositionSable().level();
        if (level == null) return;
        initStargatePos();
        var sgn = getNetwork();
        var stargatePos = getStargatePos();
        var seed = blockPositionSable().pos().hashCode() * 31L + level.dimension().identifier().hashCode();
        JSGApi.logger.debug("Seed for stargate {} address gen is {}", stargatePos.toString(), seed);
        boolean removeFromNetwork = true;
        for (SymbolType<?> symbolType : SymbolType.values(JSGSymbolUsages.STARGATES.get())) {
            var random = new Random(seed);
            var address = getStargateAddress(symbolType);
            if (address != null && !reset) continue;
            address = new StargateAddress(symbolType);
            StargatePos sgnPos;
            do {
                address.clear();
                address.generate(random);
                sgnPos = sgn.getStargate(address);
                JSGApi.logger.debug("Generating address for gate at {}, symbol type {}: {} ", stargatePos.toString(), symbolType.getId(), address.getNameList(getPointOfOrigin()));
            } while (sgnPos != null && !sgnPos.equals(stargatePos));
            // we can not check min symbols if dimension group equal because you can have this situation:
            // 1st gate will be in nether
            // 2nd gate will be in the end
            // 3rd gate will be in overworld
            // gate 1 and 2 have same 6 symbols, but nether and the end are not in the same group ->
            // Nether groups: [OW_NETHER], The End groups: [OW_END], Overworld groups: [OW_END, OW_NETHER]
            // in this case you need 7 symbols to go from end to nether, but ONLY 6 to go from overworld to nether or the end!!!

            if (removeFromNetwork) {
                getNetwork().removeStargate(stargatePos);
                removeFromNetwork = false;
            }

            setGateAddress(symbolType, address);
        }
    }

    default void refreshStaticAddresses() {
        var level = getStargateLevel();
        if (level == null) return;
        initStargatePos();
        var stargatePos = getStargatePos();
        var sgn = getNetwork();
        sgn.removeStaticStargate(stargatePos);
        var seed = getId().getLeastSignificantBits();
        JSGApi.logger.debug("Seed for static stargate {} address gen is {}", stargatePos.toString(), seed);

        for (SymbolType<?> symbolType : SymbolType.values(JSGSymbolUsages.STARGATES.get())) {
            var random = new Random(seed);
            var address = getStargateAddressStatic(symbolType);
            if (address != null) {
                setStaticGateAddress(symbolType, address);
                continue;
            }
            address = new StargateAddress(symbolType);
            StargatePos sgnPos;
            do {
                address.clear();
                address.generate(random);
                sgnPos = sgn.getStargate(address);
                JSGApi.logger.debug("Generating static address for gate at {}, symbol type {}: {} ", stargatePos.toString(), symbolType.getId(), address.getNameList(getPointOfOrigin()));
            } while (sgnPos != null && !sgnPos.equals(stargatePos));
            setStaticGateAddress(symbolType, address);
        }
        var state = getState(CoreStateTypes.GUI_STATE.get());
        if (state != null)
            sendState(CoreStateTypes.GUI_STATE.get(), state);
    }

    default void updateAddressesOnClient() {
    }

    void renameStargatePos(String newName);

    void refresh();

    /**
     * Tries to find a {@link SymbolInterface} instance from
     * Integer index or String name of the symbol.
     *
     * @param nameIndex Name or index.
     * @return Symbol.
     * @throws IllegalArgumentException When symbol/index is invalid.
     */
    default SymbolInterface getSymbolFromNameIndex(Object nameIndex) throws IllegalArgumentException {
        return SymbolUtil.getSymbolFromNameIndexOrThrow(getSymbolType(), nameIndex);
    }

    ItemStack getAddressPage(SymbolType<?> symbolType, ItemStack defaultStack, int[] symbolsToDisplay);

    @Nullable
    PointOfOrigin getPointOfOrigin(SymbolType<?> symbolType);

    @Nullable
    PointOfOrigin getPointOfOrigin(IPointOfOriginType pointOfOriginType);

    @Nullable
    @Override
    default PointOfOrigin getPointOfOrigin() {
        return getPointOfOrigin(getPointOfOriginType());
    }

    default IPointOfOriginType getPointOfOriginType() {
        return getStargateType();
    }

    default BiomeOverlayInstance getBiomeOverlayWithOverride() {
        var world = getStargateLevel();
        if (world == null) return CoreBiomeOverlays.NORMAL.get();
        return BiomeOverlayInstance.getUpdatedBiomeOverlay(world, getMergeHelper().getTopBlock());
    }

    boolean shouldAutoclose();

    IStargateAutoCloseManager getAutoCloseManager();

    void updateFacing();

    default String getOpenedSecondsToDisplayAsMinutes() {
        long openedSeconds = getDialingManager().getConnection().getSecondsOpen();
        if (openedSeconds < 1) return "Closed!";
        int minutes = ((int) Math.floor((double) openedSeconds / 60));
        int seconds = ((int) (openedSeconds - (60 * minutes)));
        String secondsString = ((seconds < 10) ? "0" + seconds : "" + seconds);
        return minutes + ":" + secondsString + "min";
    }

    // merging
    void generateMergeHelper();

    IMergeHelper getMergeHelper();

    void setMerged(boolean merged);

    boolean isMerged();

    // -------------------------------
    // sounds

    @Nullable
    IPositionedSound getPositionedSound(StargateSoundPositionedEnum soundEnum);

    @Nullable
    ISoundEvent getSoundEvent(StargateSoundEventEnum soundEnum);

    default void playPositionedSound(StargateSoundPositionedEnum soundEnum, boolean play) {
        IPositionedSound positionedSound = getPositionedSound(soundEnum);
        if (positionedSound == null) return;
        playPositionedSound(positionedSound, play);
    }

    void playPositionedSound(IPositionedSound positionedSound, boolean play);

    default void playSoundEvent(StargateSoundEventEnum soundEnum) {
        var soundEvent = getSoundEvent(soundEnum);
        if (soundEvent == null) return;
        playSoundEvent(soundEvent, getSoundEventPitch(soundEnum));
    }

    default float getSoundEventPitch(StargateSoundEventEnum soundEvent) {
        return 1f;
    }

    default void playSoundEvent(ISoundEvent soundEnum) {
        playSoundEvent(soundEnum, 1f);
    }

    void playSoundEvent(ISoundEvent soundEnum, float pitch);

    // -------------------------------
    // managers
    IStargateDialingManager createDialingManager();

    IStargateStateManager createStateManager();

    IStargateEnergyManager<E> createEnergyManager();

    IStargateSoundManager createSoundManager();

    IStargateEventHorizonManager createEventHorizonManager();

    IStargateDialingManager getDialingManager();

    IStargateEnergyManager<E> getEnergyManager();

    IStargateStateManager getStateManager();

    IStargateSoundManager getSoundManager();

    IStargateRIGManager getRIGManager();

    IStargateListenerHandler getListenerHandler();

    IStargateEventHorizonManager getEventHorizonManager();

    IBELogManager getLogManager();


    // BE methods
    @Nullable
    default Level getStargateLevel() {
        return self().getLevel();
    }

    default RandomSource getRandom() {
        return (getStargateLevel() == null ? RandomSource.create() : getStargateLevel().getRandom());
    }

    default BlockState getStargateBlockState() {
        return self().getBlockState();
    }

    default void setStargateChanged() {
        self().setChanged();
    }

    default void onStargateLoaded() {
        var level = getStargateLevel();
        if (level == null) return;
        getStateManager().onLoad(level);
        if (!level.isClientSide()) {
            tryRegenerateStargateIfNeeded();
            generateAddresses(false);
            refreshStaticAddresses();
            setStargateChanged();
            updateFacing();
            generateMergeHelper();
            getMergeHelper().updateMemberStateAndCheck(null);
        }
        getDialingManager().onLoad(level);
        getRIGManager().onLoad(level);
        getEventHorizonManager().onLoad(level);
        getSoundManager().onLoad(level);
        getDeviceHolder().onLoad();
    }

    default void onStargateUnloaded() {
        getDeviceHolder().onUnload();
    }

    @Override
    default void tick(Level level) {
        getStateManager().tick(level);
        getDialingManager().tick(level);
        getRIGManager().tick(level);
        getMergeHelper().tick(level);
        getEnergyManager().tick(level);
        getEventHorizonManager().tick(level);
        getSoundManager().tick(level);
        if (level.isClientSide()) return;
        // autoclose
        if (getTime() % 20 == 0 && shouldAutoclose()) {
            getDialingManager().attemptClose(StargateClosedReasonEnum.AUTOCLOSE);
        }
    }

    default BlockPos blockPosition() {
        return self().getBlockPos();
    }

    default ResolvedLevelPos blockPositionSable() {
        return new ResolvedLevelPos(getStargateLevel(), blockPosition());
    }

    // util
    default Direction getFacing() {
        return getMergeHelper().getHorizontalFacing();
    }

    default Direction getFacingVertical() {
        return getMergeHelper().getVerticalFacing() == null ? Direction.SOUTH : getMergeHelper().getVerticalFacing();
    }

    default Vec3 rotated(Vec3 pos) {
        return RotationUtil.rotate(pos, RotationUtil.getRotation(getMergeHelper().getVerticalFacing(), getMergeHelper().getHorizontalFacing()));
    }

    default Vec3 rotated(Vec3 pos, Vec3 pivot) {
        return RotationUtil.rotate(pos, RotationUtil.getRotation(getMergeHelper().getVerticalFacing(), getMergeHelper().getHorizontalFacing()), pivot);
    }

    default JSGAxisAlignedBB rotated(JSGAxisAlignedBB box, Vec3 pivot) {
        return box.rotate(getMergeHelper().getHorizontalFacing(), getMergeHelper().getVerticalFacing(), pivot);
    }

    default BlockPos rotated(BlockPos pos) {
        return RotationUtil.rotate(pos, RotationUtil.getRotation(getMergeHelper().getVerticalFacing(), getMergeHelper().getHorizontalFacing()));
    }

    default BlockPos rotated(BlockPos pos, BlockPos pivot) {
        return RotationUtil.rotate(pos, RotationUtil.getRotation(getMergeHelper().getVerticalFacing(), getMergeHelper().getHorizontalFacing()), pivot);
    }

    default JSGAxisAlignedBB relative(JSGAxisAlignedBB box, Vec3 pivot) {
        return relative(box, pivot, false);
    }

    default JSGAxisAlignedBB relative(JSGAxisAlignedBB box, Vec3 pivot, boolean useSable) {
        var p = useSable ? blockPositionSable().pos() : blockPosition();
        return rotated(box, pivot).offset(p.getX(), p.getY(), p.getZ());
    }

    default Vec3 relative(Vec3 pos, Vec3 pivot) {
        return relative(pos, pivot, false);
    }

    default Vec3 relative(Vec3 pos, Vec3 pivot, boolean useSable) {
        var p = useSable ? blockPositionSable().pos() : blockPosition();
        return rotated(pos, pivot).add(p.getX(), p.getY(), p.getZ());
    }

    default Vec3 relative(Vec3 pos) {
        return relative(pos, false);
    }

    default Vec3 relative(Vec3 pos, boolean useSable) {
        var p = useSable ? blockPositionSable().pos() : blockPosition();
        return rotated(pos).add(p.getX(), p.getY(), p.getZ());
    }

    default BlockPos relative(BlockPos pos) {
        var vec3 = relative(new Vec3(pos.getX(), pos.getY(), pos.getZ()));
        return new BlockPos((int) vec3.x(), (int) vec3.y(), (int) vec3.z());
    }

    default BlockPos relative(BlockPos pos, BlockPos pivot) {
        return relative(pos, pivot, false);
    }

    default BlockPos relative(BlockPos pos, BlockPos pivot, boolean useSable) {
        var p = useSable ? blockPositionSable().pos() : blockPosition();
        return rotated(pos, pivot).offset(p.getX(), p.getY(), p.getZ());
    }

    default Vec3 getRelative(Vec3 vector) {
        return getRelative(vector, false);
    }

    default Vec3 getRelative(Vec3 vector, boolean useSable) {
        var p = useSable ? blockPositionSable().pos() : blockPosition();
        return getRelativeRotated(vector.subtract(p.getX(), p.getY(), p.getZ()));
    }

    default Vec3 getRelativeRotated(Vec3 vector) {
        var rotationToRelative = RotationUtil.getRotationToZero(getMergeHelper().getVerticalFacing(), getMergeHelper().getHorizontalFacing());
        return RotationUtil.rotate(vector, rotationToRelative);
    }

    default CompoundTag serializeStaticAddresses() {
        var staticAddresses = new CompoundTag();
        getAddressMapStatic().forEach((symbolType, address) -> {
            if (address == null) return;
            staticAddresses.put(symbolType.toString(), address.serializeNBT());
        });
        return staticAddresses;
    }

    void deserializeStaticAddresses(CompoundTag compound);

    default ItemStack getDropBaseBlock(ServerPlayer player) {
        var stack = new ItemStack(this.getStargateType().getBaseBlock());
        var tag = ItemNBT.getOrCreateTag(stack);
        tag.put("stargateEnergyManager", getEnergyManager().serializeNBT());
        tag.store("stargateId", UUIDUtil.CODEC, getId());
        tag.put("staticAddresses", serializeStaticAddresses());
        ItemNBT.setTag(stack, tag);
        return stack;
    }

    default void updateContainerItemsByItemStack(ItemStack stack) {
        var tag = ItemNBT.getOrCreateTag(stack);
        if (tag.contains("stargateId"))
            setId(tag.read("stargateId", UUIDUtil.CODEC).orElseThrow());
        if (tag.contains("staticAddresses"))
            deserializeStaticAddresses(tag.getCompoundOrEmpty("staticAddresses"));
        if (!tag.contains("stargateEnergyManager")) return;
        getEnergyManager().deserializeNBT(tag.getCompoundOrEmpty("stargateEnergyManager"));
        setStargateChanged();
    }
}
