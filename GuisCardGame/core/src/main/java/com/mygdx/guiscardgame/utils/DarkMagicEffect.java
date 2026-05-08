package com.mygdx.guiscardgame.utils;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

public class DarkMagicEffect {

    private static final Random RNG = new Random();
    private static final float SPARK_R = 0.55f, SPARK_G = 0.10f, SPARK_B = 0.70f;

    private static class Ray {
        float cx, cy, angle, maxLength, width, life, maxLife;
    }

    private static class Sparkle {
        float x, y, vx, vy, size, life, maxLife;
    }

    private final Array<Ray> rays = new Array<>();
    private final Array<Sparkle> sparkles = new Array<>();

    public void emit(float cx, float cy, float radius) {
        emitRayLayer(cx, cy, radius,        25, 0f);
        emitRayLayer(cx, cy, radius * 1.1f, 12, (float) (Math.PI / 12));
        for (int i = 0; i < 50; i++) {
            Sparkle s = new Sparkle();
            float angle = RNG.nextFloat() * (float) (Math.PI * 2);
            float startR = radius * (0.1f + RNG.nextFloat() * 0.35f);
            s.x = cx + (float) Math.cos(angle) * startR;
            s.y = cy + (float) Math.sin(angle) * startR;
            float speed = 0.9f + RNG.nextFloat() * 1.8f;
            s.vx = (float) Math.cos(angle) * speed;
            s.vy = (float) Math.sin(angle) * speed;
            s.size = 0.08f + RNG.nextFloat() * 0.12f;
            s.maxLife = 0.6f + RNG.nextFloat() * 0.6f;
            s.life = s.maxLife;
            sparkles.add(s);
        }
    }

    private void emitRayLayer(float cx, float cy, float length, int count, float offsetRad) {
        float step = (float) (Math.PI * 2) / count;
        for (int i = 0; i < count; i++) {
            Ray r = new Ray();
            r.cx = cx; r.cy = cy;
            r.angle = (float) Math.toDegrees(i * step + offsetRad);
            r.maxLength = length * (0.85f + RNG.nextFloat() * 0.40f);
            r.width = 0.10f + RNG.nextFloat() * 0.10f;
            r.maxLife = 0.55f + RNG.nextFloat() * 0.25f;
            r.life = r.maxLife;
            rays.add(r);
        }
    }

    public void update(float delta) {
        for (int i = rays.size - 1; i >= 0; i--) {
            Ray r = rays.get(i);
            r.life -= delta;
            if (r.life <= 0f) rays.removeIndex(i);
        }
        for (int i = sparkles.size - 1; i >= 0; i--) {
            Sparkle s = sparkles.get(i);
            s.life -= delta;
            if (s.life <= 0f) { sparkles.removeIndex(i); continue; }
            s.x += s.vx * delta;
            s.y += s.vy * delta;
            float friction = (float) Math.pow(0.5f, delta);
            s.vx *= friction;
            s.vy *= friction;
        }
    }

    public void render(SpriteBatch batch, Texture sparkTex) {
        if (rays.size == 0 && sparkles.size == 0) return;

        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        for (Ray r : rays) {
            float t = 1f - (r.life / r.maxLife);
            float length = r.maxLength * (1f - (1f - t) * (1f - t));
            float alpha = Math.min(1f, t < 0.15f ? t / 0.15f : r.life / r.maxLife) * 0.85f;
            batch.setColor(0f, 0f, 0f, alpha);
            batch.draw(sparkTex,
                r.cx, r.cy - r.width / 2f,
                0f, r.width / 2f,
                length, r.width,
                1f, 1f, r.angle,
                0, 0, sparkTex.getWidth(), sparkTex.getHeight(),
                false, false);
        }

        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        for (Sparkle s : sparkles) {
            float alpha = Math.max(0f, s.life / s.maxLife);
            batch.setColor(SPARK_R, SPARK_G, SPARK_B, alpha);
            batch.draw(sparkTex, s.x - s.size / 2f, s.y - s.size / 2f, s.size, s.size);
        }

        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(Color.WHITE);
    }
}
