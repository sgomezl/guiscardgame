package com.mygdx.guiscardgame.utils;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;

public class WaterRippleEffect {

    private static class Ripple {
        float x, y, maxRadius, age, maxAge, delay;
    }

    private final Array<Ripple> ripples = new Array<>();

    public void emit(float cx, float cy, float maxRadius, int count, float stagger, float duration) {
        for (int i = 0; i < count; i++) {
            Ripple r = new Ripple();
            r.x = cx; r.y = cy;
            r.maxRadius = maxRadius;
            r.maxAge = duration;
            r.delay = i * stagger;
            ripples.add(r);
        }
    }

    public void update(float delta) {
        for (int i = ripples.size - 1; i >= 0; i--) {
            Ripple r = ripples.get(i);
            if (r.delay > 0f) { r.delay -= delta; continue; }
            r.age += delta;
            if (r.age >= r.maxAge) ripples.removeIndex(i);
        }
    }

    public void render(SpriteBatch batch, Texture ringTex) {
        if (ripples.size == 0) return;
        for (Ripple r : ripples) {
            if (r.delay > 0f) continue;
            float t = r.age / r.maxAge;
            if (t > 1f) continue;
            float radius = (1f - (1f - t) * (1f - t)) * r.maxRadius;
            float alpha = (t < 0.1f ? t / 0.1f : 1f - (t - 0.1f) / 0.9f) * 0.85f;
            batch.setColor(0.40f, 0.75f, 1.00f, alpha);
            float size = radius * 2f;
            batch.draw(ringTex, r.x - radius, r.y - radius, size, size);
        }
        batch.setColor(Color.WHITE);
    }
}
