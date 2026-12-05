package dev.tauri.jsg.mapping;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.common.stargate.rig.RIGWave;
import dev.tauri.jsg.api.stargate.network.address.ReservedStargateAddress;
import dev.tauri.jsg.api.registry.JSGRegistries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;

/**
 * Registers datapack registries.
 */
@EventBusSubscriber(modid = JSG.MOD_ID)
public class DatapackRegistryMapping {
    @SubscribeEvent
    public static void registerDatapackRegistries(NewDatapackRegistryEvent event) {
        event.worldRegistry(JSGRegistries.RIG_WAVES, RIGWave.CODEC);
        event.worldRegistry(JSGRegistries.RESERVED_ADDRESSES, ReservedStargateAddress.CODEC);
    }
}
