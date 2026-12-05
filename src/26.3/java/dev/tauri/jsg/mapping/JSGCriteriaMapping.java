package dev.tauri.jsg.mapping;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.predicates.DamagePredicate;
import net.minecraft.advancements.predicates.DamageSourcePredicate;
import net.minecraft.advancements.predicates.entity.EntityEquipmentPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.NbtPredicate;
import net.minecraft.advancements.triggers.ChangeDimensionTrigger;
import net.minecraft.advancements.triggers.PlayerHurtEntityTrigger;
import net.minecraft.advancements.triggers.TradeTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * Criteria of advancements.
 */
public class JSGCriteriaMapping {
    public static Criterion<?> changedDimensionTo(ResourceKey<Level> dimension) {
        return ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(dimension);
    }

    public static Criterion<?> hurtEntityWith(HolderGetter<Item> items, ItemLike item) {
        return PlayerHurtEntityTrigger.TriggerInstance.playerHurtEntity(Optional.of(
                new DamagePredicate.Builder()
                        .type(DamageSourcePredicate.Builder.damageType()
                                .source(new EntityPredicate.Builder()
                                        .equipment(new EntityEquipmentPredicate.Builder()
                                                .mainhand(ItemPredicate.Builder.item().of(items, item))
                                                .build()))
                                .build())
                        .build()), Optional.empty());
    }

    /**
     * Checks if the player traded with a villager with the profession.
     */
    public static Criterion<?> tradedWith(Identifier profession) {
        var villagerData = new CompoundTag();
        villagerData.putString("profession", profession.toString());

        var rootNbt = new CompoundTag();
        rootNbt.put("VillagerData", villagerData);

        var villager = EntityPredicate.Builder.entity().nbt(new NbtPredicate(rootNbt)).build();
        return CriteriaTriggers.TRADE.createCriterion(new TradeTrigger.TriggerInstance(Optional.empty(), Optional.of(EntityPredicate.wrap(villager)), Optional.empty()));
    }
}
