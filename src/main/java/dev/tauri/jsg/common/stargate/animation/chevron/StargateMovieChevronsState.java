package dev.tauri.jsg.common.stargate.animation.chevron;

import com.mojang.logging.annotations.MethodsReturnNonnullByDefault;
import dev.tauri.jsg.JSG;
import dev.tauri.jsg.api.registry.JSGScheduledTaskTypes;
import dev.tauri.jsg.api.sound.StargateSoundEventEnum;
import dev.tauri.jsg.api.stargate.ChevronEnum;
import dev.tauri.jsg.api.stargate.EnumStargateState;
import dev.tauri.jsg.api.stargate.exception.StargateException;
import dev.tauri.jsg.api.stargate.result.StargateChevronEngageResult;
import dev.tauri.jsg.api.stargate.result.StargateOpenResult;
import dev.tauri.jsg.common.stargate.manager.state.StargateMovieStateManager;
import dev.tauri.jsgcore.common.entity.ScheduledTask;
import dev.tauri.jsgcore.common.entity.ScheduledTaskType;
import dev.tauri.jsgcore.common.symbol.SymbolInterface;
import dev.tauri.jsgcore.common.util.math.MathFunction;
import dev.tauri.jsgcore.common.util.math.MathFunctionImpl;
import dev.tauri.jsgcore.common.util.math.MathRange;
import net.minecraft.nbt.CompoundTag;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public abstract class StargateMovieChevronsState extends StargateChevronsState {
    public StargateMovieChevronsState(StargateMovieStateManager stateManager) {
        super(stateManager);
    }

    public void openDialed() {
        for (int i = 0; i < stateManager.stargate.getDialingManager().getDialedAddressSize() - 1; i++) {
            get(ChevronEnum.valueOf(i)).open();
        }
    }

    protected static final MathRange CHEVRON_RANGE = new MathRange(0, 0.08333f * 6f);
    protected static final MathFunction CHEVRON_OPEN_FUNCTION = new MathFunctionImpl(x -> x / 6f);
    protected static final MathFunction CHEVRON_CLOSE_FUNCTION = new MathFunctionImpl(x -> (0.08333f * 6f - x) / 6f);

    @Override
    public MathRange getChevronOpenRange() {
        return CHEVRON_RANGE;
    }

    @Override
    public MathRange getChevronCloseRange() {
        return CHEVRON_RANGE;
    }

    @Override
    public MathFunction getChevronOpenFunction() {
        return CHEVRON_OPEN_FUNCTION;
    }

    @Override
    public MathFunction getChevronCloseFunction() {
        return CHEVRON_CLOSE_FUNCTION;
    }

    @Override
    protected void onChevronFailedToLock(boolean checkingForConnection) {
        if (!checkingForConnection && !isOpenedAny())
            return;
        scheduleChevronFail(60, ChevronEnum.getFinal(), checkingForConnection);
    }

    @Override
    public void scheduleChevronsLockAll(int waitTicks, boolean setIdle) {
        var data = new CompoundTag();
        data.putBoolean("setIdle", setIdle);
        data.putBoolean("litAll", true);
        addTask(new ScheduledTask(JSGScheduledTaskTypes.STARGATE_CHEVRON_OPEN, waitTicks, data));
    }

    @Override
    public void scheduleChevronActivate(int waitTicks, ChevronEnum chevron, @org.jetbrains.annotations.Nullable SymbolInterface symbolToLock, boolean setIdle, boolean checkConnection, boolean animateTopChevronLock, boolean noEnergy, boolean ignoreMaxChevrons, boolean tryOpenAfterEngage) {
        var data = new CompoundTag();
        data.putInt("chevron", chevron.getKey());
        data.putBoolean("isFinal", chevron.isFinal());
        data.putBoolean("setIdle", setIdle);
        data.putBoolean("checkConnection", checkConnection);
        data.putBoolean("noEnergy", noEnergy);
        data.putBoolean("ignoreMaxChevrons", ignoreMaxChevrons);
        data.putBoolean("animateTopChevronLock", animateTopChevronLock);
        data.putBoolean("tryOpenAfter", tryOpenAfterEngage);
        if (symbolToLock != null)
            data.putInt("symbol", symbolToLock.getId());
        addTask(new ScheduledTask(JSGScheduledTaskTypes.STARGATE_CHEVRON_OPEN, waitTicks, data));
    }

    @Override
    public void scheduleChevronDim(int waitTicks, ChevronEnum chevron, boolean setIdle) {
        JSG.logger.error("", new StargateException("Tried to schedule chevron dim on a movie gate!", stateManager.stargate));
    }

    @Override
    public void executeTask(ScheduledTaskType scheduledTask, CompoundTag customData) {
        var stargate = stateManager.stargate;
        var dialingManager = stargate.getDialingManager();
        if (scheduledTask == JSGScheduledTaskTypes.STARGATE_CHEVRON_LIGHT_UP.get()) {
            JSG.logger.error("", new StargateException("Tried to light up chevron on a movie gate!", stargate));
        } else if (scheduledTask == JSGScheduledTaskTypes.STARGATE_CHEVRON_OPEN.get()) {
            stargate.playSoundEvent(StargateSoundEventEnum.CHEVRON_OPEN);
            var result = dialingManager.onChevronActivates(customData);
            if (result != null && result != StargateChevronEngageResult.OK) {
                if (result == StargateChevronEngageResult.FAILED_FAIL_GATE)
                    onChevronFailedToLock(true);
                else
                    onChevronFailedToLock(customData.getBooleanOr("checkConnection", false));
            } else {
                if (customData.getBooleanOr("setIdle", false))
                    dialingManager.setStargateState(EnumStargateState.IDLE);
                if (customData.getBooleanOr("litAll", false)) {
                    openAll();
                    stargate.getDialingManager().allowDialNextFromBuffer();
                } else {
                    if (customData.getBooleanOr("isFinal", false)) {
                        openDialed();
                        stargate.getDialingManager().allowDialNextFromBuffer();
                    }
                    else
                        get(customData.getIntOr("chevron", 0), customData.getBooleanOr("isFinal", false)).open();
                }
                if (customData.getBooleanOr("animateTopChevronLock", false)) {
                    if (!customData.getBooleanOr("isFinal", false))
                        scheduleChevronClose(A_CHEVRON_CLOSE_AFTER_ACTIVATE_DELAY * 2, ChevronEnum.valueOf(customData.getIntOr("chevron", 0)), true);
                }
                if (customData.getBooleanOr("tryOpenAfter", false))
                    dialingManager.attemptOpenDialed();
            }
        } else if (scheduledTask == JSGScheduledTaskTypes.STARGATE_CHEVRON_CLOSE.get()) {
            stargate.playSoundEvent(StargateSoundEventEnum.CHEVRON_SHUT);
            get(customData.getIntOr("chevron", 0), customData.getBooleanOr("isFinal", false)).close();
            if (customData.getBooleanOr("setIdle", false))
                dialingManager.setStargateState(EnumStargateState.IDLE);
            stargate.getDialingManager().allowDialNextFromBuffer();
        } else if (scheduledTask == JSGScheduledTaskTypes.STARGATE_CHEVRON_FAIL.get()) {
            if (customData.getBooleanOr("setIdle", false))
                dialingManager.dialingFailed(StargateOpenResult.ADDRESS_MALFORMED);
            closeAll();
            stargate.getDialingManager().clearDialingBuffer();
        } else if (scheduledTask == JSGScheduledTaskTypes.STARGATE_CHEVRON_DIM.get()) {
            JSG.logger.error("", new StargateException("Tried to dim chevron on a movie gate!", stargate));
        } else if (scheduledTask == JSGScheduledTaskTypes.STARGATE_CLEAR_CHEVRONS.get()) {
            closeAll();
            if (customData.getBooleanOr("setIdle", false))
                dialingManager.setStargateState(EnumStargateState.IDLE);
            stargate.getDialingManager().clearDialingBuffer();
        } else if (scheduledTask == JSGScheduledTaskTypes.LIGHT_UP_CHEVRONS.get()) {
            // We are in Movie gate which cannot light up it's chevrons - open them instead then
            if (customData.getBooleanOr("playSound", false))
                stargate.playSoundEvent(StargateSoundEventEnum.CHEVRON_OPEN);
            if (customData.contains("chevrons")) {
                var chevrons = new ArrayList<ChevronEnum>();
                for (var i : customData.getIntArray("chevrons").orElse(new int[0]))
                    chevrons.add(ChevronEnum.valueOf(i));
                openMultiple(chevrons);
            } else
                openAll();
            if (customData.getBooleanOr("setIdle", false))
                dialingManager.setStargateState(EnumStargateState.IDLE);
        } else
            super.executeTask(scheduledTask, customData);
    }
}
