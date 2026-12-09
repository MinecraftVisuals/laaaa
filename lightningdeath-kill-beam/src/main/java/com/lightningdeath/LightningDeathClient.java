package com.lightningdeath;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/**
 * Same trigger as the original LightningDeath mod (a player is dead or dying), but instead of spawning a lightning bolt
 * it starts the kill-beam effect measured from the reference video.
 */
public class LightningDeathClient implements ClientModInitializer {
    private final List<Player> ignoredPlayers = new ArrayList<>();

    @Override
    public void onInitializeClient() {
        KillBeamRenderer.init();
        ClientTickEvents.END_WORLD_TICK.register(this::onEndTick);
    }

    private void onEndTick(ClientLevel level) {
        List<Player> players = new ArrayList<>(level.players());

        // forget players that left the level or are alive again (respawned)
        ignoredPlayers.removeIf(p -> !players.contains(p) || !p.isDeadOrDying());

        for (Player player : players) {
            if (player.isDeadOrDying() && !ignoredPlayers.contains(player)) {
                ignoredPlayers.add(player);
                KillBeamRenderer.spawn(player.getX(), player.getY(), player.getZ());
            }
        }
    }
}
