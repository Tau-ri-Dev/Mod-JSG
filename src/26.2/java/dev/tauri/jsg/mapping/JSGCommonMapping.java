package dev.tauri.jsg.mapping;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise;

import java.util.List;
import net.minecraft.world.entity.EntitySpawnRequest;

import javax.annotation.Nullable;

/**
 * Differences across versions of things that are on both sides.
 */
public class JSGCommonMapping {
    private static final PerlinSimplexNoise TEMPERATURE_NOISE = new PerlinSimplexNoise(new WorldgenRandom(new LegacyRandomSource(1234L)), List.of(0));

    public static double getTemperatureNoise(double x, double z) {
        return TEMPERATURE_NOISE.getValue(x, z, false);
    }

    @Nullable
    public static Entity loadEntity(CompoundTag tag, Level level) {
        return EntityType.loadEntityRecursive(tag, level, new EntitySpawnRequest(EntitySpawnReason.EVENT, false), e -> e);
    }

    /**
     * Sends the motion of the entity to clients.
     */
    public static void syncMotion(Entity entity) {
        entity.hurtMarked = true;
    }

    public static void setInvulnerable(ServerPlayer player, boolean invulnerable) {
        player.setInvulnerable(invulnerable);
    }
}
