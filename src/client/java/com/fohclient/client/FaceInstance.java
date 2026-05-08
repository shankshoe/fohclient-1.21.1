package com.fohclient.client;

import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class FaceInstance {

    private final Vec3d position;
    private final Identifier texture;

    private final long spawnTime;

    // optional settings
    private float scale;
    private float alpha;

    public FaceInstance(Vec3d position, Identifier texture) {
        this.position = position;
        this.texture = (texture != null)
            ? texture
            : Identifier.of("minecraft", "missingno");

        this.spawnTime = System.currentTimeMillis();

        this.scale = 2.0f;
        this.alpha = 1.0f;
    }

    public Vec3d getPosition() {
        return position;
    }

    public Identifier getTexture() {
        return texture;
    }

    public long getSpawnTime() {
        return spawnTime;
    }

    public float getScale() {
        return scale;
    }

    public void setScale(float scale) {
        this.scale = scale;
    }

    public float getAlpha() {
        return alpha;
    }

    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    public long getAge() {
        return System.currentTimeMillis() - spawnTime;
    }

    public boolean isExpired(long maxLifetimeMs) {
        return getAge() > maxLifetimeMs;
    }
}