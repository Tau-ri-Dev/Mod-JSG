package dev.tauri.jsg.datagen;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.common.advancements.JSGCriterions;
import dev.tauri.jsg.common.registry.*;
import dev.tauri.jsg.mapping.JSGCriteriaMapping;
import dev.tauri.jsgcore.common.registry.CoreAdvancements;
import dev.tauri.jsgcore.datagen.CoreAdvancementProvider;
import dev.tauri.jsgcore.mapping.JSGMapping;
import dev.tauri.jsgcore.mapping.datagen.CriteriaMapping;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;

import java.util.Arrays;
import java.util.Objects;

// TODO: Fix depr
public class JSGAdvancementProvider extends CoreAdvancementProvider {

    public JSGAdvancementProvider(Context context) {
        super(context);
    }

    @Override
    public void generate() {
        Advancement.Builder.advancement()
                .parent(CoreAdvancements.PAGE_EMPTY)
                .display(display(
                        JSGBlocks.PRINTER.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.CRAFT_PRINTER, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.CRAFT_PRINTER, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("craft_printer", CriteriaMapping.craftedItem(recipes, ResourceKey.create(Registries.RECIPE, JSGMapping.rl(JSG.MOD_ID, "printer"))))
                .save(saver, JSGAdvancements.CRAFT_PRINTER);


        var allPriestCriteria = new String[]{"trade_desert", "trade_jungle", "trade_plains", "trade_savanna", "trade_snow", "trade_swamp", "trade_taiga"};

        Advancement.Builder.advancement()
                .parent(CoreAdvancements.PAGE_EMPTY)
                .display(display(
                        JSGItems.ICON_PRIEST_TRADE.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.TRADE_WITH_PRIEST, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.TRADE_WITH_PRIEST, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("trade_desert", JSGCriteriaMapping.tradedWith(Objects.requireNonNull(JSGVillagers.PRIEST_DESERT.getKey()).identifier()))
                .addCriterion("trade_jungle", JSGCriteriaMapping.tradedWith(Objects.requireNonNull(JSGVillagers.PRIEST_JUNGLE.getKey()).identifier()))
                .addCriterion("trade_plains", JSGCriteriaMapping.tradedWith(Objects.requireNonNull(JSGVillagers.PRIEST_PLAINS.getKey()).identifier()))
                .addCriterion("trade_savanna", JSGCriteriaMapping.tradedWith(Objects.requireNonNull(JSGVillagers.PRIEST_SAVANNA.getKey()).identifier()))
                .addCriterion("trade_snow", JSGCriteriaMapping.tradedWith(Objects.requireNonNull(JSGVillagers.PRIEST_SNOW.getKey()).identifier()))
                .addCriterion("trade_swamp", JSGCriteriaMapping.tradedWith(Objects.requireNonNull(JSGVillagers.PRIEST_SWAMP.getKey()).identifier()))
                .addCriterion("trade_taiga", JSGCriteriaMapping.tradedWith(Objects.requireNonNull(JSGVillagers.PRIEST_TAIGA.getKey()).identifier()))
                .requirements(AdvancementRequirements.anyOf(Arrays.stream(allPriestCriteria).toList()))

                .save(saver, JSGAdvancements.TRADE_WITH_PRIEST);


        Advancement.Builder.advancement()
                .parent(CoreAdvancements.PAGE_EMPTY)
                .display(display(
                        JSGItems.ICON_RA_REALM.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.VISIT_ABYDOS, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.VISIT_ABYDOS, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("visit_abydos", JSGCriteriaMapping.changedDimensionTo(JSGDimensions.ABYDOS))
                .save(saver, JSGAdvancements.VISIT_ABYDOS);

        Advancement.Builder.advancement()
                .parent(CoreAdvancements.COPPER)
                .display(display(
                        JSGItems.GDO.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.USE_GDO, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.USE_GDO, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("use_gdo", JSGCriterions.GDO_USED.createCriterion())
                .save(saver, JSGAdvancements.USE_GDO);

        var toaster = Advancement.Builder.advancement()
                .parent(CoreAdvancements.COPPER)
                .display(display(
                        JSGBlocks.TOASTER.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.OBTAIN_TOASTER, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.OBTAIN_TOASTER, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("get_toaster", CriteriaMapping.hasItems(JSGBlocks.TOASTER.get()))
                .save(saver, JSGAdvancements.OBTAIN_TOASTER);

        Advancement.Builder.advancement()
                .parent(toaster)
                .display(display(
                        JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.ACTIVATE_ORLIN_GATE, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.ACTIVATE_ORLIN_GATE, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("activate_orlin_gate", JSGCriterions.ACTIVATE_ORLIN_GATE.createCriterion())
                .save(saver, JSGAdvancements.ACTIVATE_ORLIN_GATE);

        var extraGlyphGate = Advancement.Builder.advancement()
                .parent(CoreAdvancements.CIRCUIT_CONTROL_CRYSTAL)
                .display(display(
                        JSGItems.CRYSTAL_ADDRESS_EXTENDED.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.OBTAIN_EXTENDED_ADDRESS_CRYSTAL, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.OBTAIN_EXTENDED_ADDRESS_CRYSTAL, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("get_extended_address_crystal", CriteriaMapping.hasItems(JSGItems.CRYSTAL_ADDRESS_EXTENDED.get()))
                .save(saver, JSGAdvancements.OBTAIN_EXTENDED_ADDRESS_CRYSTAL);

        Advancement.Builder.advancement()
                .parent(extraGlyphGate)
                .display(display(
                        JSGItems.CRYSTAL_ADDRESS_STATIC.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.OBTAIN_STATIC_ADDRESS_CRYSTAL, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.OBTAIN_STATIC_ADDRESS_CRYSTAL, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("get_static_address_crystal", CriteriaMapping.hasItems(JSGItems.CRYSTAL_ADDRESS_STATIC.get()))
                .save(saver, JSGAdvancements.OBTAIN_STATIC_ADDRESS_CRYSTAL);


        Advancement.Builder.advancement()
                .parent(extraGlyphGate)
                .display(display(
                        JSGItems.CRYSTAL_ADDRESS_DIALING_EXTENDED.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.OBTAIN_EXTENDED_ADDRESS_DIALING_CRYSTAL, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.OBTAIN_EXTENDED_ADDRESS_DIALING_CRYSTAL, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("get_dialing_extended_address_crystal", CriteriaMapping.hasItems(JSGItems.CRYSTAL_ADDRESS_DIALING_EXTENDED.get()))
                .save(saver, JSGAdvancements.OBTAIN_EXTENDED_ADDRESS_DIALING_CRYSTAL);

        var movie_gate = Advancement.Builder.advancement()
                .parent(CoreAdvancements.TITANIUM)
                .display(display(
                        JSGBlocks.STARGATE_MOVIE_BASE_BLOCK.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.ACTIVATE_MOVIE_GATE, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.ACTIVATE_MOVIE_GATE, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("activate_movie_gate", JSGCriterions.ACTIVATE_MOVIE_GATE.createCriterion())
                .save(saver, JSGAdvancements.ACTIVATE_MOVIE_GATE);

        var wormhole = Advancement.Builder.advancement()
                .parent(movie_gate)
                .display(display(
                        JSGItems.ICON_WORMHOLE.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.WORMHOLE_GO, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.WORMHOLE_GO, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("wormhole_go", JSGCriterions.WORMHOLE_GO.createCriterion())
                .save(saver, JSGAdvancements.WORMHOLE_GO);

        Advancement.Builder.advancement()
                .parent(wormhole)
                .display(display(
                        Blocks.SKELETON_SKULL,
                        Component.translatable(getAdvancementKey(JSGAdvancements.UNSTABLE_GO, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.UNSTABLE_GO, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("unstable_go", JSGCriterions.UNSTABLE_SURVIVE.createCriterion())
                .save(saver, JSGAdvancements.UNSTABLE_GO);

        var mw_gate = Advancement.Builder.advancement()
                .parent(movie_gate)
                .display(display(
                        JSGBlocks.STARGATE_MILKYWAY_BASE_BLOCK.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.ACTIVATE_MILKYWAY_GATE, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.ACTIVATE_MILKYWAY_GATE, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("activate_milkyway_gate", JSGCriterions.ACTIVATE_MILKYWAY_GATE.createCriterion())
                .save(saver, JSGAdvancements.ACTIVATE_MILKYWAY_GATE);

        Advancement.Builder.advancement()
                .parent(mw_gate)
                .display(display(
                        JSGBlocks.STARGATE_TOLLAN_BASE_BLOCK.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.ACTIVATE_TOLLAN_GATE, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.ACTIVATE_TOLLAN_GATE, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("activate_tollan_gate", JSGCriterions.ACTIVATE_TOLLAN_GATE.createCriterion())
                .save(saver, JSGAdvancements.ACTIVATE_TOLLAN_GATE);

        Advancement.Builder.advancement()
                .parent(mw_gate)
                .display(display(
                        JSGItems.ICON_KAWOOSH_DEATH.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.KAWOOSH_DEATH, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.KAWOOSH_DEATH, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("kawoosh_death", JSGCriterions.KAWOOSH_CREMATION.createCriterion())
                .save(saver, JSGAdvancements.KAWOOSH_DEATH);

        Advancement.Builder.advancement()
                .parent(mw_gate)
                .display(display(
                        JSGItems.UPGRADE_IRIS.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.IRIS_IMPACT, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.IRIS_IMPACT, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("iris_impact", JSGCriterions.IRIS_IMPACT.createCriterion())
                .save(saver, JSGAdvancements.IRIS_IMPACT);

        Advancement.Builder.advancement()
                .parent(mw_gate)
                .display(display(
                        JSGItems.DIALING_GLOVES.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.HIT_WITH_GLOVES, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.HIT_WITH_GLOVES, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("hit_with_glove", JSGCriteriaMapping.hurtEntityWith(items, JSGItems.DIALING_GLOVES.get()))
                .save(saver, JSGAdvancements.HIT_WITH_GLOVES);

        var pg_gate = Advancement.Builder.advancement()
                .parent(mw_gate)
                .display(display(
                        JSGBlocks.STARGATE_PEGASUS_BASE_BLOCK.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.ACTIVATE_PEGASUS_GATE, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.ACTIVATE_PEGASUS_GATE, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("activate_pegasus_gate", JSGCriterions.ACTIVATE_PEGASUS_GATE.createCriterion())
                .save(saver, JSGAdvancements.ACTIVATE_PEGASUS_GATE);

        Advancement.Builder.advancement()
                .parent(pg_gate)
                .display(display(
                        JSGBlocks.STARGATE_UNIVERSE_BASE_BLOCK.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.ACTIVATE_UNIVERSE_GATE, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.ACTIVATE_UNIVERSE_GATE, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("activate_universe_gate", JSGCriterions.ACTIVATE_UNIVERSE_GATE.createCriterion())
                .save(saver, JSGAdvancements.ACTIVATE_UNIVERSE_GATE);

        Advancement.Builder.advancement()
                .parent(pg_gate)
                .display(display(
                        JSGItems.UPGRADE_SHIELD.get(),
                        Component.translatable(getAdvancementKey(JSGAdvancements.CRAFT_SHIELD, "title")),
                        Component.translatable(getAdvancementKey(JSGAdvancements.CRAFT_SHIELD, "description")),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                ))
                .addCriterion("craft_shield", CriteriaMapping.craftedItem(recipes, ResourceKey.create(Registries.RECIPE, JSGMapping.rl(JSG.MOD_ID, "stargate_shield"))))
                .save(saver, JSGAdvancements.CRAFT_SHIELD);
    }
}
