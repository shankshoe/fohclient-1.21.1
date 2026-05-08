package com.fohclient.client;

import java.nio.file.Path;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;

public class FOHclientClient implements ClientModInitializer {

    public static final Path FACE_DIR =
            FabricLoader.getInstance()
                    .getGameDir()
                    .resolve("FOHclient")
                    .resolve("faces");

    private static boolean initialized = false;

    @Override
    public void onInitializeClient() {

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            if (!initialized && client != null && client.getResourceManager() != null) {
                initialized = true;

                FaceTextureManager.initialize();
            }

            FaceRenderer.tick(client);
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(
                FaceRenderer::render
        );
    }
}