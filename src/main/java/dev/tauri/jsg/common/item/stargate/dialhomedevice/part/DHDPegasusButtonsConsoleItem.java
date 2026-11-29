package dev.tauri.jsg.common.item.stargate.dialhomedevice.part;

import dev.tauri.jsgcore.common.registry.helper.RegistryObjectWrapper;
import net.minecraft.world.item.CreativeModeTab;

import java.util.List;
import java.util.function.Supplier;

public class DHDPegasusButtonsConsoleItem extends DHDAbstractPartItem {
    public DHDPegasusButtonsConsoleItem(Properties properties, List<Supplier<RegistryObjectWrapper<CreativeModeTab>>> tabs, boolean mandatory, int raycasterId) {
        super(properties, tabs, mandatory, raycasterId);
    }
}
