package dev.tauri.jsg.mapping;

import dev.tauri.jsgcore.mapping.datagen.JSGLootContext;
import dev.tauri.jsgcore.mapping.datagen.LootMapping;
import net.minecraft.advancements.predicates.entity.EntityFlagsPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;

/**
 * Parts of loot tables that differ across versions.
 */
public class JSGLootMapping {
    public static LootItemCondition.Builder hasState(Block block, BooleanProperty property, boolean value) {
        return LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(property, value));
    }

    /**
     * Increases the count by the looting enchantment.
     */
    public static LootItemFunction.Builder looting(JSGLootContext context, int min, int max) {
        return EnchantedCountIncreaseFunction.lootingMultiplier(context.registries(), LootMapping.between(min, max));
    }

    /**
     * Smelts the item if the entity is on fire.
     */
    public static LootItemFunction.Builder smeltedOnFire() {
        return SmeltItemFunction.smelted().when(LootItemEntityPropertyCondition.hasProperties(
                LootContext.EntityTarget.THIS,
                EntityPredicate.Builder.entity().flags(EntityFlagsPredicate.Builder.flags().setOnFire(true))
        ));
    }
}
