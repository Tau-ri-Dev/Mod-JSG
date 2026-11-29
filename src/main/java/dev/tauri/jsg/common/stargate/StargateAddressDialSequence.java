package dev.tauri.jsg.common.stargate;

import dev.tauri.jsg.api.stargate.animation.EnumDialingType;
import dev.tauri.jsg.api.stargate.animation.IAddressDialSequence;
import dev.tauri.jsg.api.stargate.network.address.StargateAddressDynamic;
import net.minecraft.nbt.CompoundTag;

public class StargateAddressDialSequence implements IAddressDialSequence {
    // not saved
    protected final DialNextConsumer consumeSymbol;

    // saved
    protected StargateAddressDynamic originalAddress;
    protected StargateAddressDynamic address;
    protected EnumDialingType dialingType;
    protected boolean noEnergy;
    protected boolean ignoreMaxChevrons;

    protected StargateAddressDialSequence(DialNextConsumer consumeSymbol) {
        this.consumeSymbol = consumeSymbol;
    }

    public StargateAddressDialSequence(DialNextConsumer consumeSymbol, CompoundTag tag) {
        this(consumeSymbol);
        deserializeNBT(tag);
    }

    public StargateAddressDialSequence(DialNextConsumer consumeSymbol, StargateAddressDynamic address, boolean noEnergy, boolean ignoreMaxChevrons, EnumDialingType dialingType) {
        this(consumeSymbol);
        this.originalAddress = new StargateAddressDynamic(address);
        this.address = new StargateAddressDynamic(address);
        this.noEnergy = noEnergy;
        this.dialingType = dialingType;
        this.ignoreMaxChevrons = ignoreMaxChevrons;
    }

    public StargateAddressDynamic getOriginalAddress() {
        return new StargateAddressDynamic(originalAddress);
    }

    @Override
    public EnumDialingType getDialingType() {
        return dialingType;
    }

    @Override
    public boolean ignoreMaxChevrons() {
        return ignoreMaxChevrons;
    }

    @Override
    public boolean noEnergy() {
        return noEnergy;
    }

    public void dialNext() {
        consumeSymbol.accept(address.popFirst(), noEnergy, ignoreMaxChevrons, dialingType);
    }

    @Override
    public CompoundTag serializeNBT() {
        var compound = new CompoundTag();
        compound.put("originalAddress", originalAddress.serializeNBT());
        compound.put("address", address.serializeNBT());
        compound.putInt("dialingType", dialingType.ordinal());
        compound.putBoolean("noEnergy", noEnergy);
        compound.putBoolean("ignoreMaxChevrons", ignoreMaxChevrons);
        return compound;
    }

    @Override
    public void deserializeNBT(CompoundTag compound) {
        originalAddress = new StargateAddressDynamic(compound.getCompoundOrEmpty("originalAddress"));
        address = new StargateAddressDynamic(compound.getCompoundOrEmpty("address"));
        dialingType = EnumDialingType.values()[compound.getIntOr("dialingType", 0)];
        noEnergy = compound.getBooleanOr("noEnergy", false);
        ignoreMaxChevrons = compound.getBooleanOr("ignoreMaxChevrons", false);
    }
}
