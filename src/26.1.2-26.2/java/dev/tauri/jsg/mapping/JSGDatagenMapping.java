package dev.tauri.jsg.mapping;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Registers providers of data.
 */
public class JSGDatagenMapping {
    /**
     * Adds a provider of data pack entries.
     *
     * @return registries including the entries
     */
    public static CompletableFuture<HolderLookup.Provider> addEntries(GatherDataEvent event, String name, String modId, RegistrySetBuilder entries) {
        var provider = event.addProvider(new DatapackBuiltinEntriesProvider(event.getGenerator().getPackOutput(), event.getLookupProvider(), entries, Set.of(modId)) {
            @Override
            public String getName() {
                return name + ": " + modId;
            }
        });
        return provider.getRegistryProvider();
    }
}
