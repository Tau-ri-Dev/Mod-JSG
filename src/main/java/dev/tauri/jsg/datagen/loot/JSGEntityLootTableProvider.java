package dev.tauri.jsg.datagen.loot;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.mapping.JSGLootMapping;
import dev.tauri.jsgcore.mapping.JSGMapping;
import dev.tauri.jsgcore.mapping.datagen.JSGLootContext;
import dev.tauri.jsgcore.mapping.datagen.JSGLootTables;
import dev.tauri.jsgcore.mapping.datagen.LootMapping;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.function.BiConsumer;

// TODO: Extend Core thing later
public class JSGEntityLootTableProvider extends JSGLootTables {
    public JSGEntityLootTableProvider(JSGLootContext context) {
        super(context);
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> writer) {

        //Mastadge
        var mastadgeLoot = ResourceKey.create(Registries.LOOT_TABLE, JSGMapping.rl(JSG.MOD_ID, "entities/mastadge"));

        LootTable.Builder builder = LootTable.lootTable()
                .setParamSet(LootContextParamSets.ENTITY)
                .setRandomSequence(mastadgeLoot.identifier())

                .withPool(LootPool.lootPool()
                        .setRolls(LootMapping.exactly(1))
                        .setBonusRolls(LootMapping.bonusRolls(0))

                        .add(LootItem.lootTableItem(Items.LEATHER)
                                .apply(SetItemCountFunction.setCount(LootMapping.between(0, 3), false))
                                .apply(JSGLootMapping.looting(context, 0, 1))
                        )
                )

                .withPool(LootPool.lootPool()
                        .setRolls(LootMapping.exactly(1))
                        .setBonusRolls(LootMapping.bonusRolls(0))

                        .add(LootItem.lootTableItem(Items.BEEF)
                                .apply(SetItemCountFunction.setCount(LootMapping.between(1, 3), false))
                                .apply(JSGLootMapping.smeltedOnFire())
                                .apply(JSGLootMapping.looting(context, 0, 1))
                        )
                );
        writer.accept(mastadgeLoot, builder);
    }
}
