package dev.tauri.jsg.api.stargate.traveler;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.TeleportTransition;

/**
 * Builds the {@link TeleportTransition} used to move a traveler through a stargate
 * into another dimension (1.20.1 ITeleporter replacement).
 */
public interface IStargateTeleporter {
    TeleportTransition createTransition(Entity entity, ServerLevel targetLevel);
}
