package dev.tauri.jsg.common.stargate.manager.dialing;

import com.mojang.logging.annotations.MethodsReturnNonnullByDefault;
import dev.tauri.jsg.api.config.ingame.option.StargateConfigOptions;
import dev.tauri.jsg.api.integration.StargateComputerEvents;
import dev.tauri.jsg.api.registry.JSGScheduledTaskTypes;
import dev.tauri.jsg.api.stargate.EnumStargateState;
import dev.tauri.jsg.api.stargate.animation.EnumSpinDirection;
import dev.tauri.jsg.api.stargate.result.StargateChevronEngageResult;
import dev.tauri.jsg.common.advancements.JSGCriterions;
import dev.tauri.jsg.common.blockentity.stargate.StargateMovieBaseBE;
import dev.tauri.jsg.common.stargate.animation.incoming.IncomingAnimation;
import dev.tauri.jsg.common.stargate.animation.incoming.MovieIncomingAnimation;
import dev.tauri.jsgcore.common.advancement.JSGCriterion;
import dev.tauri.jsgcore.common.entity.ScheduledTask;
import dev.tauri.jsgcore.common.symbol.SymbolInterface;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Optional;
import java.util.Random;

import static dev.tauri.jsg.common.stargate.animation.chevron.StargateChevronsState.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class StargateMovieDialingManager extends StargateMilkyWayDialingManager {
    public StargateMovieDialingManager(StargateMovieBaseBE stargate) {
        super(stargate);
    }

    @Override
    public Optional<JSGCriterion> getActivationAdvancementCriterion() {
        return Optional.of(JSGCriterions.ACTIVATE_MOVIE_GATE);
    }

    @Override
    protected IncomingAnimation<?> getIncomingAnimation(CompoundTag tag) {
        return new MovieIncomingAnimation(this, tag);
    }

    @Override
    protected IncomingAnimation<?> getIncomingAnimation(int addressSize, int duration) {
        return new MovieIncomingAnimation(stargate.getTime(), this, addressSize, duration);
    }

    @Override
    @Nullable
    public StargateChevronEngageResult onChevronActivates(CompoundTag customData) {
        if (!customData.contains("symbol")) return null;
        var symbol = stargate.getSymbolType().valueOf(customData.getIntOr("symbol", 0));
        if (symbol == null)
            return StargateChevronEngageResult.BLOCKED_BY_EVENT;
        var result = engageSymbolInternal(symbol, customData.getBooleanOr("noxDialing", false), customData.getBooleanOr("noEnergy", false), customData.getBooleanOr("ignoreMaxChevrons", false));
        if (!result.ok())
            return result;
        StargateComputerEvents.CHEVRON_ENGAGED.apply(StargateComputerEvents.ChevronEvent.Source.BY_SPIN, stargate.getPointOfOrigin(), symbol, getNextChevron(symbol, true, customData.getBooleanOr("ignoreMaxChevrons", false)), getDialedAddressSize()).sendVia(stargate);
        if (customData.getBooleanOr("checkConnection", false) && customData.getBooleanOr("isFinal", false) && !getConnection().getStatus().waiting())
            return StargateChevronEngageResult.FAILED_FAIL_GATE;
        if (addressDialSequence != null)
            addTask(new ScheduledTask(JSGScheduledTaskTypes.STARGATE_DIAL_NEXT, (A_CHEVRON_CLOSE_AFTER_ACTIVATE_DELAY * 2) + 10));
        return StargateChevronEngageResult.OK;
    }

    @Override
    public StargateChevronEngageResult engageSymbolDHD(SymbolInterface symbol, boolean noEnergy, boolean ignoreMaxChevrons) {
        // dial using buffer - spinning the ring while dialing with DHD
        if (stargate.getConfig().getValueOrDefault(StargateConfigOptions.MilkyWay.DHD_DIALING_TYPE).spinEngage()) {
            var result = engageSymbolToBuffer(symbol, noEnergy, ignoreMaxChevrons);
            if (result != StargateChevronEngageResult.OK) return result;
            var dhd = stargate.getLinkedDevice();
            if (stargate.isLinkedAndDHDOperational() && dhd != null) {
                dhd.activateSymbol(symbol);
            }
            if (addressDialSequence != null)
                addTask(new ScheduledTask(JSGScheduledTaskTypes.STARGATE_DIAL_NEXT, 10));
            return StargateChevronEngageResult.OK;
        }

        if (!getStargateState().idle())
            return StargateChevronEngageResult.BUSY;
        var r = engageSymbolInternal(symbol, false, noEnergy, ignoreMaxChevrons);
        if (!r.ok()) {
            return r;
        }
        StargateComputerEvents.CHEVRON_ENGAGED.apply(StargateComputerEvents.ChevronEvent.Source.DHD, stargate.getPointOfOrigin(), symbol, getNextChevron(symbol, true, ignoreMaxChevrons), getDialedAddressSize()).sendVia(stargate);
        setStargateState(EnumStargateState.DIALING);
        if (r == StargateChevronEngageResult.OK_CONNECTED) {
            getConnection().runOnConnected((conn, sg) -> ((StargateAbstractDialingManager<?>) sg.getDialingManager()).runIncomingWormhole(dialedAddress.addOriginIfMissingAndImmutable().size(), 30));
        }
        int plusTime = new Random().nextInt(5);
        if (isLockChevron(symbol, ignoreMaxChevrons)) {
            getSpinHelper().stopSpinning(true);
        } else if (stargate.getConfig().getValueOrDefault(StargateConfigOptions.MilkyWay.DHD_DIALING_TYPE).freeSpin()) {
            getSpinHelper().rotateFreely(EnumSpinDirection.random(new Random()), 1.5f * getSpinHelper().getRingSpeedFromConfig());
        }
        stargate.getStateManager().getChevronsState().scheduleChevronActivate(10 + plusTime, getNextChevron(symbol, true, ignoreMaxChevrons), null, true, false, true, noEnergy, ignoreMaxChevrons);
        if (addressDialSequence != null)
            addTask(new ScheduledTask(JSGScheduledTaskTypes.STARGATE_DIAL_NEXT, 15 + plusTime + A_CHEVRON_CLOSE_AFTER_ACTIVATE_DELAY * 2));
        stargate.setChanged();
        return r;
    }

    @Override
    protected void onRingStopSpinning(CompoundTag stopSpinData) {
        if (stargate.getStargateLevel() == null || stargate.getStargateLevel().isClientSide()) return;
        if (stopSpinData.contains("symbol")) {
            var symbol = stargate.getSymbolType().valueOf(stopSpinData.getIntOr("symbol", 0));
            var chevron = getNextChevron(symbol, false, stopSpinData.getBooleanOr("ignoreMaxChevrons", false));
            stargate.getStateManager().getChevronsState().scheduleChevronActivate(A_CHEVRON_OPEN_AFTER_STOPPED_DELAY, chevron, symbol, false, true, true, stopSpinData.getBooleanOr("noEnergy", false), stopSpinData.getBooleanOr("ignoreMaxChevrons", false));
        } else if (getStargateState().dialingComputer())
            setStargateState(EnumStargateState.IDLE);
    }

    @Override
    public StargateChevronEngageResult engageCurrentSymbol(boolean ignoreMaxChevrons, boolean tryOpenAfter) {
        var symbol = getSpinHelper().getCurrentTopSymbol();
        if (symbol == null) return StargateChevronEngageResult.BLOCKED_BY_EVENT;
        if (isLockChevron(symbol, true, ignoreMaxChevrons)) {
            getConnection().runOnConnected((conn, sg) -> ((StargateAbstractDialingManager<?>) sg.getDialingManager()).runIncomingWormhole(dialedAddress.addOriginIfMissingAndImmutable().size(), 30));
        }
        stargate.getStateManager().getChevronsState().scheduleChevronActivate(A_CHEVRON_OPEN_AFTER_STOPPED_DELAY + A_CHEVRON_ACTIVATE_AFTER_OPEN_DELAY, getNextChevron(symbol, false, false), symbol, false, true, true, false, ignoreMaxChevrons, tryOpenAfter);
        return StargateChevronEngageResult.OK;
    }
}
