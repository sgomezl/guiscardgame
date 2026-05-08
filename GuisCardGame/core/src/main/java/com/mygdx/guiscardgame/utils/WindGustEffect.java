package com.mygdx.guiscardgame.utils;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

public class WindGustEffect {

    private static final Random RNG = new Random();

    private static class Gust {
        float cx, cy, angle, distance, angularSpeed, radialSpeed;
        float life, maxLife, size, r, g, b;
    }

    private final Array<Gust> gusts = new Array<>();

    public void emit(float cx, float cy, float startRadius, int arms, int particlesPerArm, boolean clockwise) {
        float baseAngular = clockwise ? -5.0f : 5.0f;
        float dirSign = clockwise ? -1f : 1f;
        for (int a = 0; a < arms; a++) {
            float armOffset = (float) (Math.PI * 2) * a / arms;
            for (int i = 0; i < particlesPerArm; i++) {
                Gust g = new Gust();
                g.cx = cx; g.cy = cy;
                g.angle = armOffset + i * 0.45f * dirSign;
                g.distance = startRadius + i * 0.10f;
                g.angularSpeed = baseAngular + (RNG.nextFloat() - 0.5f) * 0.6f;
                g.radialSpeed  = 0.85f + (RNG.nextFloat() - 0.5f) * 0.3f;
                g.maxLife = 0.7f + RNG.nextFloat() * 0.5f;
                g.life = g.maxLife;
                g.size = 0.10f + RNG.nextFloat() * 0.10f;
                float t = RNG.nextFloat();
                g.r = 0.50f + t * 0.40f;
                g.g = 1.00f;
                g.b = 0.50f + t * 0.40f;
                gusts.add(g);
            }
        }
    }

    public void update(float delta) {
        for (int i = gusts.size - 1; i >= 0; i--) {
            Gust g = gusts.get(i);
            g.life -= delta;
            if (g.life <= 0f) { gusts.removeIndex(i); continue; }
            g.angle    += g.angularSpeed * delta;
            g.distance += g.radialSpeed * delta;
            g.radialSpeed *= (float) Math.pow(0.55f, delta);
        }
    }

    public void render(SpriteBatch batch, Texture sparkTex) {
        if (gusts.size == 0) return;
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        for (Gust g : gusts) {
            float alpha = Math.max(0f, g.life / g.maxLife);
            float x = g.cx + (float) Math.cos(g.angle) * g.distance;
            float y = g.cy + (float) Math.sin(g.angle) * g.distance;
            batch.setColor(g.r, g.g, g.b, alpha);
            batch.draw(sparkTex, x - g.size / 2f, y - g.size / 2f, g.size, g.size);
        }
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(Color.WHITE);
    }
}
