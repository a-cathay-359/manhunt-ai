package com.manhuntai.client;

import com.manhuntai.client.gui.ManhuntScreen;
import com.manhuntai.config.ConfigManager;
import com.manhuntai.config.ManhuntConfig;
import com.manhuntai.network.ManhuntNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ManhuntClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ManhuntNetworking.OpenGuiS2CPayload.ID, (payload, context) -> {
            ManhuntConfig synced = ConfigManager.fromJson(payload.configJson());
            boolean active = payload.matchActive();
            context.client().execute(() ->
                    context.client().setScreen(new ManhuntScreen(synced, active))
            );
        });
    }
}
