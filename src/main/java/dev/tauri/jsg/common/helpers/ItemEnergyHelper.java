package dev.tauri.jsg.common.helpers;

import dev.tauri.jsgcore.common.item.EnergyItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

import javax.annotation.Nullable;

public class ItemEnergyHelper {
    /**
     * @return energy storage backed directly by the given stack or null if the stack can not hold energy
     */
    @Nullable
    public static EnergyHandler getStorage(ItemStack stack) {
        if (stack.isEmpty()) return null;
        if (stack.getItem() instanceof EnergyItem item) return item.createEnergyStorage(stack);
        return stack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(stack));
    }
}
