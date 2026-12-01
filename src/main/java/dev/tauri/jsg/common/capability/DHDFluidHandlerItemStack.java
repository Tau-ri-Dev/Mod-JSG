package dev.tauri.jsg.common.capability;

import dev.tauri.jsg.api.config.JSGConfig;
import dev.tauri.jsg.common.registry.JSGDataComponents;
import dev.tauri.jsg.common.registry.tags.JSGFluidTags;
import dev.tauri.jsgcore.common.util.ItemNBT;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.ItemAccessFluidHandler;
import org.jetbrains.annotations.NotNull;

/**
 * Fluid tank stored in an item.
 */
public class DHDFluidHandlerItemStack {
    private final ItemStack container;
    private int capacity;

    public DHDFluidHandlerItemStack(@NotNull ItemStack container, int capacity) {
        this.container = container;
        this.capacity = ItemNBT.getOrCreateTag(container).getIntOr("savedCapacity", capacity);
    }

    public static ResourceHandler<FluidResource> createResourceHandler(ItemAccess access) {
        var capacity = ItemNBT.getOrCreateTag(access.getResource().toStack()).getIntOr("savedCapacity", JSGConfig.DialHomeDevice.fluidCapacity.get());
        return new ItemAccessFluidHandler(access, JSGDataComponents.DHD_FLUID.get(), capacity) {
            @Override
            public boolean isValid(int index, FluidResource resource) {
                return super.isValid(index, resource) && resource.is(JSGFluidTags.DHD_FUEL);
            }
        };
    }

    public ItemStack getContainer() {
        return container;
    }

    public FluidStack getFluid() {
        return container.getOrDefault(JSGDataComponents.DHD_FLUID.get(), SimpleFluidContent.EMPTY).copy();
    }

    public void setFluid(FluidStack fluid) {
        if (fluid.isEmpty())
            container.remove(JSGDataComponents.DHD_FLUID.get());
        else
            container.set(JSGDataComponents.DHD_FLUID.get(), SimpleFluidContent.copyOf(fluid));
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
        ItemNBT.update(container, tag -> tag.putInt("savedCapacity", capacity));
    }

    @SuppressWarnings("deprecation")
    public boolean isFluidValid(@NotNull FluidStack stack) {
        return stack.getFluid().is(JSGFluidTags.DHD_FUEL);
    }

    /**
     * Drains the fluid.
     *
     * @param amount maximum amount to drain
     * @param simulate true to not change anything
     * @return the drained fluid
     */
    public FluidStack drain(int amount, boolean simulate) {
        var fluid = getFluid();
        if (container.getCount() != 1 || amount <= 0 || fluid.isEmpty()) return FluidStack.EMPTY;

        var drained = fluid.copyWithAmount(Math.min(fluid.getAmount(), amount));
        if (!simulate) {
            fluid.shrink(drained.getAmount());
            setFluid(fluid);
        }
        return drained;
    }
}
