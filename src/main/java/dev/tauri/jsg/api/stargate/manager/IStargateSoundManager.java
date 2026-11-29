package dev.tauri.jsg.api.stargate.manager;

import dev.tauri.jsgcore.common.blockentity.ITickable;
import dev.tauri.jsgcore.common.nbt.INBTSerializable;

public interface IStargateSoundManager extends INBTSerializable, ITickable {
    void updateRingRollSound(boolean play);

    void updateShieldHummingSound(boolean play);

    void updateWormholeSound(boolean play);

    boolean isRingRollPlaying();
}
