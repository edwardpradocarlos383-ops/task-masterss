package com.taskmasters;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class TaskMastersMod implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(StatePayload.ID, StatePayload.CODEC);
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> Game.registerCommands(dispatcher));
        ServerTickEvents.END_SERVER_TICK.register(Game::tick);
        ServerLivingEntityEvents.AFTER_DEATH.register(Game::onDeath);
    }
}
