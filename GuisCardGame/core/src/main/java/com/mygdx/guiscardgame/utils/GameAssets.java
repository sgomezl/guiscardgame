package com.mygdx.guiscardgame.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.mygdx.guiscardgame.objects.Card;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameAssets {

    public final Texture deckTexture, backgroundTexture, cardBackTexture, drawCardTexture;
    public final Texture clockwiseTex, counterClockwiseTex;
    public final Texture elementBlueTex, elementGreenTex, elementRedTex, elementChangeTex;
    public final Texture exitButtonTex, buttonYesTex, buttonNoTex;
    public final Texture focusDownTex, focusLeftTex, focusUpTex, focusRightTex;
    public final Texture whitePixel, sparkTexture, ringTexture;
    public final Map<Card.Combination, Texture> cardTextures;
    public final BitmapFont font;
    public final Music gameMusic;
    public final Sound fireSound, waterSound, windSound, lightSound, darknessSound;

    private final List<Texture> allTextures = new ArrayList<>();

    public GameAssets() {
        backgroundTexture   = load("images/background_game.png");
        cardBackTexture     = load("images/card_back.png");
        deckTexture         = load("images/deck.png");
        drawCardTexture     = load("images/card_placeholder.png");
        clockwiseTex        = load("images/clockwise.png");
        counterClockwiseTex = load("images/counterclockwise.png");
        elementBlueTex      = load("images/element_blue.png");
        elementGreenTex     = load("images/element_green.png");
        elementRedTex       = load("images/element_red.png");
        elementChangeTex    = load("images/element_change.png");
        exitButtonTex       = load("images/exitButton.png");
        buttonYesTex        = load("images/buttonYes.png");
        buttonNoTex         = load("images/buttonNo.png");
        focusDownTex        = load("images/focusdown.png");
        focusLeftTex        = load("images/focusleft.png");
        focusUpTex          = load("images/focusup.png");
        focusRightTex       = load("images/focusright.png");

        whitePixel   = register(createWhitePixel());
        sparkTexture = register(createSparkTexture());
        ringTexture  = register(createRingTexture());

        cardTextures = loadCardTextures();

        font = new BitmapFont();
        font.getData().setScale(0.02f);
        font.setUseIntegerPositions(false);

        gameMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/gamemusic.ogg"));
        gameMusic.setLooping(true);
        gameMusic.play();

        fireSound     = loadSound("audio/fire.ogg");
        waterSound    = loadSound("audio/water.ogg");
        windSound     = loadSound("audio/wind.ogg");
        lightSound    = loadSound("audio/light.ogg");
        darknessSound = loadSound("audio/darkness.ogg");
    }

    private Texture load(String path) {
        return register(new Texture(path));
    }

    private Texture register(Texture tex) {
        allTextures.add(tex);
        return tex;
    }

    private Sound loadSound(String path) {
        if (Gdx.files.internal(path).exists()) return Gdx.audio.newSound(Gdx.files.internal(path));
        Gdx.app.log("GameAssets", "Sonido no encontrado: " + path + " (se ignora)");
        return null;
    }

    private Texture createWhitePixel() {
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(Color.WHITE);
        p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    private Texture createSparkTexture() {
        int size = 32;
        Pixmap p = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        p.setColor(0f, 0f, 0f, 0f);
        p.fill();
        float center = size / 2f;
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                float dx = x - center, dy = y - center;
                float dist = (float) Math.sqrt(dx * dx + dy * dy) / center;
                if (dist > 1f) continue;
                float a = 1f - dist;
                p.setColor(1f, 1f, 1f, a * a);
                p.drawPixel(x, y);
            }
        }
        Texture t = new Texture(p);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        p.dispose();
        return t;
    }

    private Texture createRingTexture() {
        int size = 128;
        Pixmap p = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        p.setColor(0f, 0f, 0f, 0f);
        p.fill();
        float center = size / 2f, bandCenter = 0.92f, bandWidth = 0.08f;
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                float dx = x - center, dy = y - center;
                float dist = (float) Math.sqrt(dx * dx + dy * dy) / center;
                if (dist > 1f) continue;
                float distFromBand = Math.abs(dist - bandCenter) / bandWidth;
                if (distFromBand > 1f) continue;
                float a = 1f - distFromBand;
                p.setColor(1f, 1f, 1f, a * a);
                p.drawPixel(x, y);
            }
        }
        Texture t = new Texture(p);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        p.dispose();
        return t;
    }

    private Map<Card.Combination, Texture> loadCardTextures() {
        Map<Card.Combination, Texture> map = new HashMap<>();
        for (Card.Combination comb : Card.getAllCombinations()) {
            String path = "images/card_"
                + comb.type.name().toLowerCase() + "_"
                + comb.color.name().toLowerCase() + ".png";
            if (Gdx.files.internal(path).exists()) {
                Texture tex = new Texture(path);
                allTextures.add(tex);
                map.put(comb, tex);
            }
        }
        return map;
    }

    public void dispose() {
        for (Texture t : allTextures) t.dispose();
        allTextures.clear();
        font.dispose();
        gameMusic.dispose();
        if (fireSound     != null) fireSound.dispose();
        if (waterSound    != null) waterSound.dispose();
        if (windSound     != null) windSound.dispose();
        if (lightSound    != null) lightSound.dispose();
        if (darknessSound != null) darknessSound.dispose();
    }
}
