package dev.tauri.jsg.datagen.tag;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.common.registry.JSGVillagers;
import dev.tauri.jsgcore.mapping.datagen.JSGTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.VillagerTradeTags;
import net.minecraft.world.item.trading.VillagerTrade;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.concurrent.CompletableFuture;

public class JSGVillagerTradeTagGenerator extends JSGTagsProvider<VillagerTrade> {
    public JSGVillagerTradeTagGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.VILLAGER_TRADE, lookupProvider, JSG.MOD_ID);
    }

    @Override
    @ParametersAreNonnullByDefault
    protected void addTags(HolderLookup.Provider provider) {
        tag(VillagerTradeTags.CARTOGRAPHER_LEVEL_5).add(JSGVillagers.ABYDOS_MAP_TRADE).add(JSGVillagers.OVERWORLD_MAP_TRADE);
    }
}
