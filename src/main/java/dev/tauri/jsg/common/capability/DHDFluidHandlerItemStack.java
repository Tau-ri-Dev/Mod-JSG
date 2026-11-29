package dev.tauri.jsg.common.capability;

import dev.tauri.jsg.api.config.JSGConfig;
import dev.tauri.jsg.common.registry.JSGDataComponents;
import dev.tauri.jsg.common.registry.tags.JSGFluidTags;
import dev.tauri.jsgcore.common.util.ItemNBT;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.ItemAccessFluidHandler;
import org.jetbrains.annotations.NotNull;

public class DHDFluidHandlerItemStack extends FluidHandlerItemStack {
    /**
     * @param container The container itemStack, data is stored on it directly as NBT.
     * @param capacity  The maximum capacity of this fluid tank.
     */
    public DHDFluidHandlerItemStack(@NotNull ItemStack container, int capacity) {
        super(JSGDataComponents.DHD_FLUID::get, container, capacity);
        if (ItemNBT.getOrCreateTag(container).contains("savedCapacity"))
            this.capacity = ItemNBT.getOrCreateTag(container).getIntOr("savedCapacity", 0);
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

    public void setCapacity(int capacity) {
        this.capacity = capacity;
        ItemNBT.update(container, tag -> tag.putInt("savedCapacity", capacity));
    }

    @Override
    public void setFluid(FluidStack fluid) {
        super.setFluid(fluid);
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
        return stack.getFluid().is(JSGFluidTags.DHD_FUEL);
    }
}
