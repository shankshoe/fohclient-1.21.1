package com.fohclient.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.Random;

public class FaceRenderer {

    private static final Random RANDOM = new Random();

    private static FaceInstance currentFace;

    private static int spawnCooldown = 0;

    // =========================================
    // TICK LOGIC
    // =========================================

    public static void tick(MinecraftClient client) {

        if (client.player == null || client.world == null) {
            return;
        }

        PlayerEntity player = client.player;

        // decrease cooldown
        if (spawnCooldown > 0) {
            spawnCooldown--;
        }

        // no face active -> maybe spawn one
        if (currentFace == null) {

            if (spawnCooldown <= 0) {
                trySpawnFace(player);
            }

            return;
        }

        // despawn if player looks directly at it
        if (isPlayerLooking(player, currentFace.getPosition())) {
            currentFace = null;

            // wait before next spawn
            spawnCooldown = 200 + RANDOM.nextInt(400);
            return;
        }

        // despawn after lifetime
        if (currentFace.isExpired(15000)) {
            currentFace = null;
            spawnCooldown = 100;
        }
    }

    // =========================================
    // SPAWNING
    // =========================================

    private static long nextAttemptTick = 0;

    private static void trySpawnFace(PlayerEntity player) {
        // only run on server side if needed
        if (player.getWorld().isClient()) {
                return;
        }

        long currentTick = player.getWorld().getTime();

        // wait until next scheduled attempt
        if (currentTick < nextAttemptTick) {
                return;
        }

        // schedule the NEXT attempt first
        // 7-10 minutes in ticks
        nextAttemptTick = currentTick + (
                (7 * 60 * 20) + RANDOM.nextInt(3 * 60 * 20 + 1)
        );

        // 1/10 chance
        if (RANDOM.nextInt(10) != 0) {
                return;
        }

        Vec3d pos = findSpawnPosition(player);

        if (pos == null) {
                return;
        }

        Identifier tex = FaceTextureManager.randomFace();

        if (tex == null) {
                return;
        }

        currentFace = new FaceInstance(pos, tex);

        // random scale
        currentFace.setScale(
                1.5f + RANDOM.nextFloat() * 2.5f
        );
 }

    private static Vec3d findSpawnPosition(PlayerEntity player) {

        Vec3d look = player.getRotationVec(1.0f).normalize();

        // side vector
        Vec3d side = new Vec3d(
                -look.z,
                0,
                look.x
        ).normalize();

        double sideOffset =
                (RANDOM.nextDouble() - 0.5) * 20;

        double forwardOffset =
                -6 - RANDOM.nextDouble() * 12;

        Vec3d pos = player.getPos()
                .add(side.multiply(sideOffset))
                .add(look.multiply(forwardOffset))
                .add(
                        0,
                        1 + RANDOM.nextDouble() * 2,
                        0
                );

        return pos;
    }

    // =========================================
    // LOOK DETECTION
    // =========================================

    private static boolean isPlayerLooking(
            PlayerEntity player,
            Vec3d target
    ) {

        Vec3d look = player
                .getRotationVec(1.0f)
                .normalize();

        Vec3d toTarget = target
                .subtract(player.getEyePos())
                .normalize();

        double dot = look.dotProduct(toTarget);

        return dot > 0.9;
    }

    // =========================================
    // RENDERING
    // =========================================

    public static void render(WorldRenderContext context) {

        if (currentFace == null) {
            return;
        }

        MinecraftClient client =
                MinecraftClient.getInstance();

        Camera camera = context.camera();

        Vec3d camPos = camera.getPos();

        MatrixStack matrices =
                context.matrixStack();

        matrices.push();

        Vec3d pos = currentFace.getPosition();

        matrices.translate(
                pos.x - camPos.x,
                pos.y - camPos.y,
                pos.z - camPos.z
        );

        // billboard toward player
        matrices.multiply(camera.getRotation());

        float scale = currentFace.getScale();

        matrices.scale(scale, scale, scale);

        RenderSystem.enableBlend();

        RenderSystem.defaultBlendFunc();

        RenderSystem.setShader(
                GameRenderer::getPositionTexProgram
        );

        RenderSystem.setShaderTexture(
                0,
                currentFace.getTexture()
        );

        Matrix4f matrix =
                matrices.peek().getPositionMatrix();

        Tessellator tessellator =
                Tessellator.getInstance();

        BufferBuilder buffer =
                tessellator.begin(
                        VertexFormat.DrawMode.QUADS,
                        VertexFormats.POSITION_TEXTURE
                );

        // quad
        buffer.vertex(matrix, -0.5f, -0.5f, 0f)
                .texture(0f, 1f);

        buffer.vertex(matrix, 0.5f, -0.5f, 0f)
                .texture(1f, 1f);

        buffer.vertex(matrix, 0.5f, 0.5f, 0f)
                .texture(1f, 0f);

        buffer.vertex(matrix, -0.5f, 0.5f, 0f)
                .texture(0f, 0f);

        BufferRenderer.drawWithGlobalProgram(
                buffer.end()
        );

        RenderSystem.disableBlend();

        matrices.pop();
    }

    // =========================================
    // ACCESSOR
    // =========================================

    public static FaceInstance getCurrentFace() {
        return currentFace;
    }
}