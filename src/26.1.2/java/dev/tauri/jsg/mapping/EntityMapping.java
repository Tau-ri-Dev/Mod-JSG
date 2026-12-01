package dev.tauri.jsg.mapping;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;

/**
 * Vanilla entity types, which are in different classes across versions.
 */
public class EntityMapping {
    public static final EntityType<Chicken> CHICKEN = EntityType.CHICKEN;
    public static final EntityType<ElderGuardian> ELDER_GUARDIAN = EntityType.ELDER_GUARDIAN;
    public static final EntityType<EnderDragon> ENDER_DRAGON = EntityType.ENDER_DRAGON;
    public static final EntityType<LightningBolt> LIGHTNING_BOLT = EntityType.LIGHTNING_BOLT;
    public static final EntityType<Player> PLAYER = EntityType.PLAYER;
    public static final EntityType<Villager> VILLAGER = EntityType.VILLAGER;
    public static final EntityType<Warden> WARDEN = EntityType.WARDEN;
    public static final EntityType<WitherBoss> WITHER = EntityType.WITHER;
    public static final EntityType<Zombie> ZOMBIE = EntityType.ZOMBIE;
}
