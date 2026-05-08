package com.fohclient.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Stream;
import java.util.Map;

public class FaceTextureManager {

    private static final Random RANDOM = new Random();

    // where custom faces live
    public static final Path FACE_FOLDER =
            FabricLoader.getInstance()
                    .getGameDir()
                    .resolve("fohclient")
                    .resolve("faces");

    // loaded texture identifiers
    private static final List<Identifier> LOADED_FACES = new ArrayList<>();

    // =========================================
    // INITIALIZATION
    // =========================================

    public static void initialize() {

        try {
            createFolders();
            copyAllDefaultFaces();
            reloadFaces();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================================
    // FOLDER SETUP
    // =========================================

    private static void createFolders() throws IOException {
        Files.createDirectories(FACE_FOLDER);
    }

    private static void copyAllDefaultFaces() throws IOException {

        MinecraftClient client = MinecraftClient.getInstance();

        // This returns ALL resources under assets/fohclient/faces/
        Map<Identifier, Resource> resources =
                client.getResourceManager()
                        .findResources("faces", id -> true);

        if (resources.isEmpty()) {
            System.out.println("[FOHclient] No bundled faces found in assets/fohclient/faces/");
            return;
        }

        for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {

            Identifier id = entry.getKey();
            Resource resource = entry.getValue();

            String path = id.getPath(); 
            String fileName = path.substring(path.lastIndexOf('/') + 1);

            Path target = FACE_FOLDER.resolve(fileName);

            // skip if already exists
            if (Files.exists(target)) continue;

            try (InputStream in = resource.getInputStream()) {
                Files.copy(in, target);
            } catch (Exception e) {
                System.out.println("[FOHclient] Failed copying: " + id);
                e.printStackTrace();
            }
        }
    }


    // =========================================
    // TEXTURE LOADING
    // =========================================

    public static void reloadFaces() {

        LOADED_FACES.clear();

        MinecraftClient client = MinecraftClient.getInstance();

        try (Stream<Path> paths = Files.list(FACE_FOLDER)) {

            List<Path> images = new ArrayList<>(
                    paths
                            .filter(Files::isRegularFile)
                            .filter(p -> {
                                String name = p.toString().toLowerCase();
                                return name.endsWith(".png")
                                        || name.endsWith(".jpg")
                                        || name.endsWith(".jpeg");
                            })
                            .toList()
            );
            Collections.shuffle(images);

            int index = 0;

            for (Path path : images) {

                try {

                    NativeImage image = NativeImage.read(
                            Files.newInputStream(path)
                    );

                    // optional safety clamp
                    if (image.getWidth() > 2048 || image.getHeight() > 2048) {
                        image.close();
                        continue;
                    }

                    NativeImageBackedTexture texture =
                            new NativeImageBackedTexture(image);

                    Identifier id = Identifier.of(
                            "fohclient",
                            "face_" + index++
                    );

                    client.getTextureManager().registerTexture(id, texture);

                    LOADED_FACES.add(id);

                } catch (Exception e) {
                    System.out.println("[FOH] Failed loading image: " + path);
                    e.printStackTrace();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("[FOH] Loaded faces: " + LOADED_FACES.size());
    }

    // =========================================
    // RANDOM SELECTION
    // =========================================

    private static final Identifier FALLBACK = Identifier.of("minecraft", "missingno");

    public static Identifier randomFace() {

        if (LOADED_FACES == null || LOADED_FACES.isEmpty()) {
            return FALLBACK;
        }

        Identifier id = LOADED_FACES.get(
                RANDOM.nextInt(LOADED_FACES.size())
        );

        return id != null ? id : FALLBACK;
    }

    // =========================================
    // UTILITY
    // =========================================

    public static int getLoadedFaceCount() {
        return LOADED_FACES.size();
    }
}