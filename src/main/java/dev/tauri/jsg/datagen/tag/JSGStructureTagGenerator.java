package dev.tauri.jsg.datagen.tag;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.common.registry.JSGStructures;
import dev.tauri.jsg.common.registry.tags.JSGStructureTags;
import dev.tauri.jsgcore.datagen.tag.CoreStructureTagGenerator;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.StructureTags;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.concurrent.CompletableFuture;

public class JSGStructureTagGenerator extends CoreStructureTagGenerator {
    public JSGStructureTagGenerator(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pProvider) {
        super(pOutput, pProvider, JSG.MOD_ID);
    }

    @Override
    @ParametersAreNonnullByDefault
    protected void addTags(HolderLookup.Provider pProvider) {
        tag(JSGStructureTags.HAS_MILKYWAY_STARGATE)
                .addOptional(JSGStructures.MILKYWAY_BADLANDS)
                .addOptional(JSGStructures.MILKYWAY_DESERT)
                .addOptional(JSGStructures.MILKYWAY_MANGROVE)
                .addOptional(JSGStructures.MILKYWAY_MOSSY)
                .addOptional(JSGStructures.MILKYWAY_NETHER)
                .addOptional(JSGStructures.MILKYWAY_PLAINS)
                .addOptional(JSGStructures.MILKYWAY_SNOWY)
                .addOptional(JSGStructures.ABYDOS_MAIN_PYRAMID)
                .addOptional(JSGStructures.MILKYWAY_COMPAT);

        tag(JSGStructureTags.HAS_MOVIE_STARGATE)
                .addOptional(JSGStructures.MOVIE_BURIED)  //After I add buried stargates structures - F.
                .addOptional(JSGStructures.MOVIE_COMPAT);

        tag(JSGStructureTags.HAS_PEGASUS_STARGATE)
                .addOptional(JSGStructures.PEGASUS_BADLANDS)
                .addOptional(JSGStructures.PEGASUS_DESERT)
                .addOptional(JSGStructures.PEGASUS_MANGROVE)
                .addOptional(JSGStructures.PEGASUS_MOSSY)
                .addOptional(JSGStructures.PEGASUS_OCEAN)
                .addOptional(JSGStructures.PEGASUS_PLAINS)
                .addOptional(JSGStructures.PEGASUS_SNOWY)
                .addOptional(JSGStructures.PEGASUS_COMPAT);

        tag(JSGStructureTags.HAS_TOLLAN_STARGATE).addOptional(JSGStructures.TOLLAN_COMPAT);

        tag(JSGStructureTags.HAS_UNIVERSE_STARGATE)
                .addOptional(JSGStructures.UNIVERSE_ISLANDS)
                .addOptional(JSGStructures.UNIVERSE_MAIN_ISLAND)
                .addOptional(JSGStructures.UNIVERSE_COMPAT);

        tag(JSGStructureTags.HAS_COMPAT_STARGATE)
                .addOptional(JSGStructures.MILKYWAY_COMPAT)
                .addOptional(JSGStructures.PEGASUS_COMPAT)
                .addOptional(JSGStructures.UNIVERSE_COMPAT)
                .addOptional(JSGStructures.TOLLAN_COMPAT)
                .addOptional(JSGStructures.MOVIE_COMPAT);

        tag(JSGStructureTags.HAS_STARGATE)
                .addTag(JSGStructureTags.HAS_MILKYWAY_STARGATE)
                .addTag(JSGStructureTags.HAS_PEGASUS_STARGATE)
                .addTag(JSGStructureTags.HAS_UNIVERSE_STARGATE)
                .addTag(JSGStructureTags.HAS_TOLLAN_STARGATE)
                .addTag(JSGStructureTags.HAS_MOVIE_STARGATE);

        tag(JSGStructureTags.HAS_POTENTIALLY_MILKYWAY)
                .addTag(StructureTags.VILLAGE)
                .addTag(JSGStructureTags.HAS_MILKYWAY_STARGATE);

        tag(JSGStructureTags.HAS_POTENTIALLY_MOVIE).addTag(JSGStructureTags.HAS_MOVIE_STARGATE);

        tag(JSGStructureTags.HAS_POTENTIALLY_PEGASUS)
                .addTag(StructureTags.VILLAGE)
                .addTag(JSGStructureTags.HAS_PEGASUS_STARGATE);

        tag(JSGStructureTags.HAS_POTENTIALLY_TOLLAN)
                .addTag(StructureTags.VILLAGE)
                .addTag(JSGStructureTags.HAS_TOLLAN_STARGATE);

        tag(JSGStructureTags.HAS_POTENTIALLY_UNIVERSE).addTag(JSGStructureTags.HAS_UNIVERSE_STARGATE);

        tag(JSGStructureTags.HAS_POTENTIALLY_STARGATE)
                .addTag(JSGStructureTags.HAS_POTENTIALLY_MILKYWAY)
                .addTag(JSGStructureTags.HAS_POTENTIALLY_PEGASUS)
                .addTag(JSGStructureTags.HAS_POTENTIALLY_UNIVERSE)
                .addTag(JSGStructureTags.HAS_POTENTIALLY_MOVIE)
                .addTag(JSGStructureTags.HAS_POTENTIALLY_TOLLAN);

        tag(JSGStructureTags.HAS_POTENTIALLY_ABYDOS_AMBIENT)
                .addOptional(JSGStructures.ABYDOS_BOULDER)
                .addOptional(JSGStructures.ABYDOS_CAMPFIRE);

        tag(JSGStructureTags.HAS_POTENTIALLY_ABYDOS_GENERIC)
                .addOptional(JSGStructures.ABYDOS_CARTOUCHE)
                .addOptional(JSGStructures.ABYDOS_CITY)
                .addOptional(JSGStructures.ABYDOS_DUNGEON);

        tag(JSGStructureTags.HAS_ABYDOS_PYRAMID)
                .addOptional(JSGStructures.ABYDOS_MAIN_PYRAMID);

        tag(JSGStructureTags.ABYDOS_MARKED_ON_MAP)
                .addOptional(JSGStructures.ABYDOS_CARTOUCHE);

        tag(JSGStructureTags.OVERWORLD_MARKED_ON_MAP)
                .addOptional(JSGStructures.MOVIE_BURIED);
    }
}
