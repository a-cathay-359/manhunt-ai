package com.manhuntai;

import com.manhuntai.command.ManhuntCommand;
import com.manhuntai.config.ConfigManager;
import com.manhuntai.game.ManhuntManager;
import com.manhuntai.network.ManhuntNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ManhuntMod implements ModInitializer {
    public static final String MOD_ID = "manhunt-ai";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ConfigManager.load();
        ManhuntNetworking.registerPayloads();
        ManhuntNetworking.registerServerReceivers();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                ManhuntCommand.register(dispatcher)
        );

        ServerTickEvents.END_SERVER_TICK.register(server ->
                ManhuntManager.getInstance().tick(server)
        );

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            ManhuntManager.getInstance().stop(server, false);
            ConfigManager.save();
        });

        LOGGER.info("Manhunt AI initialized for Minecraft 1.21.11 (Fabric).");
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
