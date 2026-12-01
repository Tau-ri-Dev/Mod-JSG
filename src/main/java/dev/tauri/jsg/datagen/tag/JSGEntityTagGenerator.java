package dev.tauri.jsg.datagen.tag;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.common.registry.tags.JSGEntitiesTags;
import dev.tauri.jsg.mapping.EntityMapping;
import dev.tauri.jsgcore.mapping.datagen.JSGTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

//TODO: extend Core thing...
public class JSGEntityTagGenerator extends JSGTagsProvider<EntityType<?>> {

    public JSGEntityTagGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, Registries.ENTITY_TYPE, provider, JSG.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider provider) {
        tag(JSGEntitiesTags.STARGATE_UNTRANSPORTABLE_ENTITIES)
                .add(key(EntityMapping.ENDER_DRAGON))
                .add(key(EntityMapping.ELDER_GUARDIAN))
                .add(key(EntityMapping.WARDEN))
                .add(key(EntityMapping.WITHER));
    }




}
