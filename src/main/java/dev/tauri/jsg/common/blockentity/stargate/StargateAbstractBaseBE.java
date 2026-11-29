package dev.tauri.jsg.common.blockentity.stargate;

import com.mojang.logging.annotations.MethodsReturnNonnullByDefault;
import dev.tauri.jsg.JSG;
import dev.tauri.jsg.api.config.JSGConfig;
import dev.tauri.jsg.api.entity.StargateAddressData;
import dev.tauri.jsg.api.integration.StargateComputerEvents;
import dev.tauri.jsg.api.registry.JSGNotebookPageTypes;
import dev.tauri.jsg.api.registry.JSGScheduledTaskTypes;
import dev.tauri.jsg.api.registry.JSGSymbolUsages;
import dev.tauri.jsg.api.registry.JSGUniverseDialerModes;
import dev.tauri.jsg.api.stargate.Stargate;
import dev.tauri.jsg.api.stargate.StargateClosedReasonEnum;
import dev.tauri.jsg.api.stargate.listener.IStargateListenerHandler;
import dev.tauri.jsg.api.stargate.network.StargatePos;
import dev.tauri.jsg.api.stargate.network.address.StargateAddress;
import dev.tauri.jsg.api.stargate.network.address.StargateAddressDynamic;
import dev.tauri.jsg.api.util.IStargateGenerator;
import dev.tauri.jsg.client.renderer.blockentity.stargate.StargateAbstractRendererState;
import dev.tauri.jsg.common.config.JSGConfigUtil;
import dev.tauri.jsg.common.multistructure.mergehelper.StargateAbstractMergeHelper;
import dev.tauri.jsg.common.registry.JSGItems;
import dev.tauri.jsg.common.stargate.StargateListenerHandler;
import dev.tauri.jsg.common.stargate.manager.*;
import dev.tauri.jsg.common.stargate.manager.dialing.StargateAbstractDialingManager;
import dev.tauri.jsg.common.stargate.manager.state.StargateAbstractStateManager;
import dev.tauri.jsg.common.stargate.network.StargateNetwork;
import dev.tauri.jsg.common.stargate.rig.StargateRIGManager;
import dev.tauri.jsg.common.state.stargate.StargateRendererActionState;
import dev.tauri.jsgcore.JSGCore;
import dev.tauri.jsgcore.common.blockentity.CamouflageBE;
import dev.tauri.jsgcore.common.blockentity.IBELogManager;
import dev.tauri.jsgcore.common.blockentity.ILinkable;
import dev.tauri.jsgcore.common.config.json.dimension.JSGDimensionConfig;
import dev.tauri.jsgcore.common.entity.ScheduledTask;
import dev.tauri.jsgcore.common.entity.ScheduledTaskType;
import dev.tauri.jsgcore.common.entity.State;
import dev.tauri.jsgcore.common.entity.StateType;
import dev.tauri.jsgcore.common.integration.ComputerDeviceHolder;
import dev.tauri.jsgcore.common.integration.sable.ResolvedLevelPos;
import dev.tauri.jsgcore.common.item.notebook.PageNotebookItemFilled;
import dev.tauri.jsgcore.common.multistructure.IMultiStructureBE;
import dev.tauri.jsgcore.common.packet.TargetPoint;
import dev.tauri.jsgcore.common.power.JSGEnergyStorage;
import dev.tauri.jsgcore.common.registry.CoreStateTypes;
import dev.tauri.jsgcore.common.sound.IPositionedSound;
import dev.tauri.jsgcore.common.sound.ISoundEvent;
import dev.tauri.jsgcore.common.sound.JSGSoundHelper;
import dev.tauri.jsgcore.common.symbol.SymbolType;
import dev.tauri.jsgcore.common.symbol.pointoforigin.IPointOfOriginType;
import dev.tauri.jsgcore.common.symbol.pointoforigin.PointOfOrigin;
import dev.tauri.jsgcore.common.util.JSGAxisAlignedBB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public abstract class StargateAbstractBaseBE<S extends StargateAbstractRendererState, E extends JSGEnergyStorage> extends CamouflageBE implements Stargate<E>, IMultiStructureBE<StargateAbstractMergeHelper> {
    protected final StargateAbstractStateManager<?, S> stateManager = createStateManager();
    protected final StargateSoundManager<?> soundManager = createSoundManager();
    protected final StargateAbstractDialingManager<?> stargateDialingManager = createDialingManager();
    protected final StargateEnergyManager<?, E> stargateEnergyManager = createEnergyManager();
    protected final StargateRIGManager rigManager = new StargateRIGManager(this);
    protected final IStargateListenerHandler listenerHandler = new StargateListenerHandler(this);
    protected final IBELogManager logManager = new StargateLogManager();
    protected final StargateEventHorizonManager eventHorizon = createEventHorizonManager();
    protected StargateAutoCloseManager autoCloseManager;
    protected ComputerDeviceHolder computerDeviceHolder;

    protected final Map<SymbolType<?>, StargateAddress> gateAddressMap = new LinkedHashMap<>();
    protected final Map<SymbolType<?>, StargateAddress> gateAddressMapStatic = new LinkedHashMap<>();
    protected StargatePos stargatePos;
    protected StargateAbstractMergeHelper mergeHelper = null;
    protected boolean isMerged;
    protected boolean addedToComputerNetwork;
    protected boolean needRegenerate = false;

    public Map<SymbolType<?>, StargateAddress> gateAddressMapClient = new LinkedHashMap<>();
    public Map<SymbolType<?>, StargateAddress> gateAddressMapClientStatic = new LinkedHashMap<>();

    protected UUID uuid;

    @Nullable
    protected ResolvedLevelPos lastAddressGenBlockPos = null;

    public StargateAbstractBaseBE(BlockEntityType<?> entityType, BlockPos pos, BlockState state) {
        super(entityType, pos, state);
        this.uuid = UUID.randomUUID();
        generateMergeHelper();
        if (level != null && !level.isClientSide())
            createDeviceHolder();
        setChanged();
    }

    @Override
    public UUID getId() {
        return uuid;
    }

    @Override
    public void setId(UUID id) {
        if (id != this.uuid)
            setChanged();
        this.uuid = id;
    }

    @Override
    public long getTime() {
        if (level == null) return 0;
        return level.getGameTime();
    }

    @Override
    public StargateNetwork getNetwork() {
        return StargateNetwork.INSTANCE;
    }

    @Override
    public abstract StargateAbstractStateManager<?, S> createStateManager();

    @Override
    public abstract StargateAbstractDialingManager<?> createDialingManager();

    @Override
    public abstract StargateEnergyManager<?, E> createEnergyManager();

    @Override
    public abstract StargateEventHorizonManager createEventHorizonManager();

    @Override
    public StargateSoundManager<?> createSoundManager() {
        return new StargateSoundManager<>(this);
    }

    // ----------------------------------------------
    // GETTERS

    @Override
    public StargateRIGManager getRIGManager() {
        return rigManager;
    }

    @Override
    public StargateAbstractDialingManager<?> getDialingManager() {
        return stargateDialingManager;
    }

    @Override
    public StargateEnergyManager<?, E> getEnergyManager() {
        return stargateEnergyManager;
    }

    @Override
    public StargateAbstractStateManager<?, S> getStateManager() {
        return stateManager;
    }

    @Override
    public StargateSoundManager<?> getSoundManager() {
        return soundManager;
    }

    @Override
    public StargateAutoCloseManager getAutoCloseManager() {
        if (autoCloseManager == null) autoCloseManager = new StargateAutoCloseManager(this);
        return autoCloseManager;
    }

    @Override
    public IStargateListenerHandler getListenerHandler() {
        return listenerHandler;
    }

    @Override
    public StargateEventHorizonManager getEventHorizonManager() {
        return eventHorizon;
    }

    @Override
    public IBELogManager getLogManager() {
        return logManager;
    }

    // ----------------------------------------------
    // ADDRESSES


    @Override
    public void generateAddresses(boolean reset) {
        Stargate.super.generateAddresses(reset);
        lastAddressGenBlockPos = blockPositionSable();
        setChanged();
    }

    @Override
    public Map<SymbolType<?>, StargateAddress> getAddressMap() {
        return Map.copyOf(gateAddressMap);
    }

    @Override
    public Map<SymbolType<?>, StargateAddress> getAddressMapStatic() {
        return Map.copyOf(gateAddressMapStatic);
    }

    @Override
    @Nullable
    public StargateAddress getStargateAddress(SymbolType<?> symbolType) {
        if (gateAddressMap == null) return null;
        return gateAddressMap.get(symbolType);
    }

    @Override
    @Nullable
    public StargateAddress getStargateAddressStatic(SymbolType<?> symbolType) {
        if (gateAddressMapStatic == null) return null;
        return gateAddressMapStatic.get(symbolType);
    }

    @Override
    public void setGateAddress(SymbolType<?> symbolType, StargateAddress stargateAddress) {
        initStargatePos();
        gateAddressMap.put(symbolType, stargateAddress);
        getNetwork().putStargate(stargateAddress, stargatePos);
        JSG.logger.debug("Setting gate's address at {} to {} ({})", stargatePos.toString(), stargateAddress.toString(), symbolType.toString());
        setChanged();
    }

    @Override
    public void setStaticGateAddress(SymbolType<?> symbolType, StargateAddress stargateAddress) {
        initStargatePos();
        gateAddressMapStatic.put(symbolType, stargateAddress);
        getNetwork().putStaticStargate(stargateAddress, stargatePos);
        JSG.logger.debug("Setting gate's static address at {} to {} ({})", stargatePos.toString(), stargateAddress.toString(), symbolType.toString());
        setChanged();
    }

    // STARGATE POS
    @Override
    public StargatePos getStargatePos() {
        if (stargatePos == null) initStargatePos();
        return stargatePos;
    }

    @Override
    public void renameStargatePos(String newName) {
        initStargatePos();
        getNetwork().renameStargate(stargatePos, newName);
        stargatePos.setName(newName);
        setChanged();
    }

    @Override
    public void initStargatePos() {
        StargatePos oldPos = stargatePos;

        if (getLevel() == null) return;
        StargatePos gatePos = new StargatePos(getLevel().dimension(), getBlockPos(), getSymbolType(), getStargateType());
        if (oldPos != null)
            gatePos.setName(oldPos.getName());
        stargatePos = gatePos;
        setChanged();
    }

    @Override
    public void refresh() {
        initStargatePos();
        if (stargatePos != null)
            getNetwork().removeStargate(stargatePos);
        for (SymbolType<?> s : SymbolType.values(JSGSymbolUsages.STARGATES.get())) {
            StargateAddress address = getStargateAddress(s);
            if (address == null) {
                generateAddresses(true);
                //address = getStargateAddress(s);
                break;
            }
            setGateAddress(s, address);
        }
        refreshStaticAddresses();
        updateFacing();
        setChanged();
    }

    @Override
    public boolean shouldAutoclose() {
        if (!JSGConfig.Stargate.autocloseEnabled.get()) return false;
        if (!rigManager.isActive()) {
            return getDialingManager().getConnection().callIfInitiating((conn, sg) -> getAutoCloseManager().shouldClose(sg.getStargatePos()), () -> false);
        } else return !rigManager.isActive();
    }

    @Override
    public final boolean isMerged() {
        return isMerged;
    }

    @Override
    public void setMerged(boolean merged) {
        isMerged = merged;
        setChanged();
    }

    @Override
    public StargateAbstractMergeHelper getMergeHelper() {
        if (mergeHelper == null) generateMergeHelper();
        return mergeHelper;
    }


    @Override
    public void updateFacing() {
        generateMergeHelper();
        getEventHorizonManager().onFacingUpdated();
    }

    @Override
    public boolean prepareBE() {
        needRegenerate = true;
        if (this instanceof ILinkable<?> linkable) {
            if (linkable.isLinked()) {
                if (linkable.getLinkedDevice() instanceof ILinkable<?> linkableTarget)
                    linkableTarget.setLinkedDevice(null);
                linkable.setLinkedDevice(null);
            }
        }
        setChanged();
        return true;
    }

    @Override
    public void onGateBroken() {
        Stargate.super.onGateBroken();
        dropCamo();
    }

    @Override
    public void onGateUnmerged(boolean external) {
        if (getLevel() == null || getLevel().isClientSide()) return;
        if (external) {
            getMergeHelper().updateMemberStateAndCheck(false);
            generateMergeHelper();
        }
        var level = getLevel();
        if (level == null) return;
        setMerged(false);

        level.setBlockAndUpdate(this.getBlockPos(), getBlockState().setValue(dev.tauri.jsgcore.common.blockstate.JSGProperties.RENDER_BLOCK_PROPERTY, true));
        if (level.getBlockState(getGateCenterPos()).getBlock() == Blocks.LIGHT)
            level.setBlock(getGateCenterPos(), Blocks.AIR.defaultBlockState(), 3);

        getStateManager().sendRenderingUpdate(StargateRendererActionState.EnumGateAction.GATE_RENDER_CHANGED, false);
        getDialingManager().onGateUnmerged();
        getSoundManager().updateWormholeSound(false);

        setChanged();
    }

    @Override
    public void onGateMerged() {
        setMerged(true);
        setChanged();
        var level = getLevel();
        if (level == null) return;
        level.setBlockAndUpdate(this.getBlockPos(), getBlockState().setValue(dev.tauri.jsgcore.common.blockstate.JSGProperties.RENDER_BLOCK_PROPERTY, false));
        var s = (StargateAbstractStateManager<?, ?>) getStateManager();
        s.sendRenderingUpdate(StargateRendererActionState.EnumGateAction.GATE_RENDER_CHANGED, true);
        s.getAndSendState(CoreStateTypes.RENDERER_STATE.get());
        refresh();
    }

    @Override
    protected boolean canBeUsedAsCamoBlock(BlockState blockState) {
        return JSGConfigUtil.canBeUsedAsCamoBlock(blockState);
    }

    @Override
    public void tryRegenerateStargateIfNeeded() {
        if (needRegenerate) {
            var pConfig = new IStargateGenerator.PlacementConfig();
            pConfig.baseInPlace = true;
            pConfig.stargateEnergyInternal = 10000;
            regenerateStargate(pConfig);
            needRegenerate = false;
            setChanged();
        }
    }

    @Override
    public boolean isBlackHoleEffected() {
        var l = getLevel();
        if (l == null) return false;
        var e = JSGDimensionConfig.INSTANCE.getConfigEntry(l.dimension());
        if (e == null) return false;
        return e.getBool("isBlackHoleDim", false);
    }

    @Override
    public ItemStack getAddressPage(SymbolType<?> symbolType, ItemStack defaultStack, int[] symbolsToDisplay) {
        return getAddressPage(symbolType, defaultStack, symbolsToDisplay, false);
    }

    public ItemStack getAddressPage(SymbolType<?> symbolType, ItemStack defaultStack, int[] symbolsToDisplay, boolean staticAddress) {
        ItemStack stack = defaultStack;
        var gateAddressMap = staticAddress ? getAddressMapStatic() : getAddressMap();

        if (stack.getItem() == JSGItems.UNIVERSE_DIALER.get()) {
            JSGUniverseDialerModes.MEMORY.get().addEntry(gateAddressMap.get(symbolType), symbolsToDisplay, 0, stack);
        } else {
            stack = JSGNotebookPageTypes.STARGATE_ADDRESS.get().createPage(new StargateAddressData(new StargateAddressDynamic(gateAddressMap.get(symbolType)), symbolsToDisplay, getPointOfOrigin(symbolType)), PageNotebookItemFilled.getBiomeKeyFromWorld(getLevel(), getBlockPos()));
        }
        return stack;
    }

    @Override
    public void playPositionedSound(IPositionedSound positionedSound, boolean play) {
        var level = getLevel();
        if (level == null) return;
        JSGSoundHelper.playPositionedSound(level, getGateCenterPos(), positionedSound, play);
    }

    @Override
    public void playSoundEvent(ISoundEvent soundEnum, float pitch) {
        var level = getLevel();
        if (level == null) return;
        if (level.isClientSide())
            JSGSoundHelper.playSoundEventClientSide(level, getGateCenterPos(), soundEnum, pitch);
        else JSGSoundHelper.playSoundEvent(level, getGateCenterPos(), soundEnum, pitch);
    }

    public void createDeviceHolder() {
        computerDeviceHolder = new ComputerDeviceHolder(this);
    }

    @Override
    public ComputerDeviceHolder getDeviceHolder() {
        if (computerDeviceHolder == null) createDeviceHolder();
        return computerDeviceHolder;
    }

    @Override
    public String getDeviceType() {
        return "STARGATE_ABSTRACT";
    }

    // ------------------------------------------------------------------------
    // STATES

    @Override
    public final State getState(StateType stateType) {
        var pState = getStateManager().getState(stateType);
        if (pState != null) return pState;
        return super.getState(stateType);
    }

    @Override
    public final State createState(StateType stateType) {
        var pState = getStateManager().createState(stateType);
        if (pState != null) return pState;
        return super.createState(stateType);
    }

    @Override
    public final void setState(StateType stateType, State state) {
        getStateManager().setState(stateType, state);
        super.setState(stateType, state);
    }

    @Override
    public void sendState(StateType type, State state) {
        getStateManager().sendState(type, state);
    }

    @Override
    public TargetPoint getTargetPoint() {
        return getStateManager().getTargetPoint();
    }

    // ----------------------------------------------
    // BLOCK ENTITY METHODS

    public AABB getRenderBoundingBox() {
        return relative(new JSGAxisAlignedBB(-4.5, -0.5, -0.5, 4.5, 8.5, 8).offset(new Vec3(0.5, 0.5, 0.5)), new Vec3(0.5, 0.5, 0.5));
    }

    @Override
    public void onLoad() {
        onStargateLoaded();
        super.onLoad();
    }

    @Override
    public void setRemoved() {
        onStargateUnloaded();
        getDeviceHolder().disconnectFromWirelessNetwork();
        super.setRemoved();
    }

    @Override
    public void tick(Level level) {
        Stargate.super.tick(level);
        ScheduledTask.iterate(scheduledTasks, getTime());
        if (!level.isClientSide()) {
            // This cannot be done in onLoad because it makes
            // Stargates invisible to the CC/OC network sometimes
            if (!addedToComputerNetwork) {
                addedToComputerNetwork = true;
                getDeviceHolder().connectToWirelessNetwork();
            }
            if (getTime() % 100 == 0)
                StargateComputerEvents.PING.get().sendVia(this);

            // check if gate traveled > 16 blocks away -> regenerate addresses
            if (getTime() % 5 == 0 && JSGConfig.Stargate.sableRelativeAddressPosRange.get() != -1 && lastAddressGenBlockPos != null && (lastAddressGenBlockPos.level() != getStargateLevel() || lastAddressGenBlockPos.pos().distSqr(blockPositionSable().pos()) > (JSGConfig.Stargate.sableRelativeAddressPosRange.get() * JSGConfig.Stargate.sableRelativeAddressPosRange.get()))) {
                generateAddresses(true);
                refreshStaticAddresses();
                updateAddressesOnClient();
                var dm = getDialingManager();
                if (!dm.getConnection().getStatus().none() && !dm.getConnection().getStatus().closing()) {
                    dm.disconnectSafe(StargateClosedReasonEnum.CONNECTION_LOST);
                }
            }
        }
    }

    @Override
    public ResolvedLevelPos blockPositionSable() {
        var level = getLevel();
        if (level == null) return Stargate.super.blockPositionSable();
        return JSGCore.sableWrapper.getRelativePos(level, blockPosition());
    }

    @Override
    public void onChunkUnloaded() {
        getRIGManager().onUnload();
        getDeviceHolder().disconnectFromWirelessNetwork();
        super.onChunkUnloaded();
    }

    @Override
    @Nullable
    public PointOfOrigin getPointOfOrigin(IPointOfOriginType pointOfOriginType) {
        return pointOfOriginType.getDefaultPoO();
    }

    @Override
    @Nullable
    public PointOfOrigin getPointOfOrigin(SymbolType<?> symbolType) {
        return getPointOfOrigin(symbolType.getPointOfOriginType());
    }

    // ----------------------------------------------
    // NBT

    @Override
    public void deserializeStaticAddresses(CompoundTag compound) {
        for (var symbolType : SymbolType.values(JSGSymbolUsages.STARGATES.get())) {
            var tag = compound.getCompoundOrEmpty(symbolType.toString());
            if (tag.isEmpty()) continue;
            gateAddressMapStatic.put(symbolType, new StargateAddress(tag));
        }
    }

    @Override
    public void saveAdditional(ValueOutput compound) {
        compound.store("stargateId", UUIDUtil.CODEC, uuid);
        compound.store("staticAddresses", CompoundTag.CODEC, serializeStaticAddresses());
        compound.store("soundManager", CompoundTag.CODEC, getSoundManager().serializeNBT());
        compound.store("stargateEnergyManager", CompoundTag.CODEC, getEnergyManager().serializeNBT());
        compound.store("stargateDialingManager", CompoundTag.CODEC, getDialingManager().serializeNBT());
        compound.store("stateManager", CompoundTag.CODEC, getStateManager().serializeNBT());
        compound.store("eventHorizon", CompoundTag.CODEC, getEventHorizonManager().serializeNBT());
        compound.store("logManager", CompoundTag.CODEC, getLogManager().serializeNBT());

        compound.store("autoCloseManager", CompoundTag.CODEC, getAutoCloseManager().serializeNBT());
        compound.putBoolean("isMerged", isMerged());
        compound.store("listenerHandler", CompoundTag.CODEC, getListenerHandler().serializeNBT());

        compound.putBoolean("needRegenerate", needRegenerate);
        for (StargateAddress stargateAddress : gateAddressMap.values()) {
            compound.store("address_" + stargateAddress.getSymbolType(), CompoundTag.CODEC, stargateAddress.serializeNBT());
        }
        compound.store("scheduledTasks", CompoundTag.CODEC, ScheduledTask.serializeList(scheduledTasks));
        super.saveAdditional(compound);
    }

    @Override
    protected void loadAdditional(ValueInput compound) {
        compound.read("stargateId", UUIDUtil.CODEC).ifPresent(value -> uuid = value);
        deserializeStaticAddresses(compound.read("staticAddresses", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        if (compound.read("soundManager", CompoundTag.CODEC).isPresent()) {
            getSoundManager().deserializeNBT(compound.read("soundManager", CompoundTag.CODEC).orElseGet(CompoundTag::new));
            getEnergyManager().deserializeNBT(compound.read("stargateEnergyManager", CompoundTag.CODEC).orElseGet(CompoundTag::new));
            getDialingManager().deserializeNBT(compound.read("stargateDialingManager", CompoundTag.CODEC).orElseGet(CompoundTag::new));
            getStateManager().deserializeNBT(compound.read("stateManager", CompoundTag.CODEC).orElseGet(CompoundTag::new));
            getEventHorizonManager().deserializeNBT(compound.read("eventHorizon", CompoundTag.CODEC).orElseGet(CompoundTag::new));
            getLogManager().deserializeNBT(compound.read("logManager", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }
        getAutoCloseManager().deserializeNBT(compound.read("autoCloseManager", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        setMerged(compound.getBooleanOr("isMerged", false));
        getListenerHandler().deserializeNBT(compound.read("listenerHandler", CompoundTag.CODEC).orElseGet(CompoundTag::new));

        needRegenerate = compound.getBooleanOr("needRegenerate", false);
        for (SymbolType<?> symbolType : SymbolType.values(JSGSymbolUsages.STARGATES.get())) {
            compound.read("address_" + symbolType, CompoundTag.CODEC).ifPresent(value -> gateAddressMap.put(symbolType, new StargateAddress(value)));
        }

        try {
            ScheduledTask.deserializeList(compound.read("scheduledTasks", CompoundTag.CODEC).orElseGet(CompoundTag::new), scheduledTasks, this);
        } catch (NullPointerException | IndexOutOfBoundsException | ClassCastException e) {
            JSG.logger.warn("Exception at reading NBT");
            JSG.logger.warn("If loading world used with previous version and nothing game-breaking doesn't happen, please ignore it", e);
        }

        super.loadAdditional(compound);
    }


    // ------------------------------------------------------------------------
    // Scheduled tasks

    protected List<ScheduledTask> scheduledTasks = new ArrayList<>();

    @Override
    public void addTask(ScheduledTask scheduledTask) {
        scheduledTask.setExecutor(this);
        scheduledTask.setTaskCreated(getTime());

        if (scheduledTask.getWaitTime() <= 0) {
            scheduledTask.execute();
            return;
        }

        scheduledTasks.add(scheduledTask);
        setChanged();
    }

    @Override
    public void executeTask(ScheduledTaskType scheduledTask, CompoundTag customData) {
        if (level == null) return;
        if (scheduledTask == JSGScheduledTaskTypes.STARGATE_HORIZON_LIGHT_BLOCK.get()) {
            if (level.getBlockState(getGateCenterPos()).isAir())
                level.setBlockAndUpdate(getGateCenterPos(), Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, 15));
        } else if (scheduledTask == JSGScheduledTaskTypes.STARGATE_LIGHTING_UPDATE_CLIENT.get()) {
            level.blockEntityChanged(getGateCenterPos());
        }
    }
}
