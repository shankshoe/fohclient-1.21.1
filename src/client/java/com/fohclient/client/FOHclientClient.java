package com.fohclient.client;

import java.nio.file.Path;

import com.fohclient.FOHclient;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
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


        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES)
                .registerReloadListener(new SimpleSynchronousResourceReloadListener() {

                    @Override
                    public Identifier getFabricId() {
                        return Identifier.of("fohclient", "face_reload");
                    }

                    @Override
                    public void reload(ResourceManager manager) {

                        FaceTextureManager.ReloadFaces();

                        FOHclient.LOGGER.info("[FOH] Resource reload detected");
                    }
                });
    }
}