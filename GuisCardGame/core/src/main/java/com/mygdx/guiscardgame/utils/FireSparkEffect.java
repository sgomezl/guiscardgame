package com.mygdx.guiscardgame.utils;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;

import java.util.Random;

public class FireSparkEffect {

    private static final Random RNG = new Random();

    private static class Spark {
        float x, y, vx, vy, size, life, maxLife, r, g, b;
    }

    private final Array<Spark> sparks = new Array<>();

    public void emit(float cx, float cy, float radius, int count) {
        for (int i = 0; i < count; i++) {
            Spark s = new Spark();
            float angle = RNG.nextFloat() * (float) (Math.PI * 2);
            float r = radius * (0.7f + RNG.nextFloat() * 0.6f);
            s.x = cx + (float) Math.cos(angle) * r;
            s.y = cy + (float) Math.sin(angle) * r;
            float speed = 2.0f + RNG.nextFloat() * 2.5f;
            s.vx = (float) Math.cos(angle) * speed;
            s.vy = (float) Math.sin(angle) * speed + 1.2f;
            s.size = 0.10f + RNG.nextFloat() * 0.18f;
            s.maxLife = 0.5f + RNG.nextFloat() * 0.7f;
            s.life = s.maxLife;
            float t = RNG.nextFloat();
            s.r = 1f;
            s.g = 0.25f + t * 0.65f;
            s.b = t * 0.15f;
            sparks.add(s);
        }
    }

    public void update(float delta) {
        for (int i = sparks.size - 1; i >= 0; i--) {
            Spark s = sparks.get(i);
            s.life -= delta;
            if (s.life <= 0f) { sparks.removeIndex(i); continue; }
            s.x += s.vx * delta;
            s.y += s.vy * delta;
            s.vy += 2.5f * delta;
            float friction = (float) Math.pow(0.5f, delta);
            s.vx *= friction;
            s.vy *= friction;
        }
    }

    public void render(SpriteBatch batch, Texture sparkTex) {
        if (sparks.size == 0) return;
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        for (Spark s : sparks) {
            float alpha = Math.max(0f, s.life / s.maxLife);
            batch.setColor(s.r, s.g, s.b, alpha);
            batch.draw(sparkTex, s.x - s.size / 2f, s.y - s.size / 2f, s.size, s.size);
        }
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(Color.WHITE);
    }
}
