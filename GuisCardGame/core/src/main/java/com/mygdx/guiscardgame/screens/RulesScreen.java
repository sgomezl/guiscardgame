package com.mygdx.guiscardgame.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.mygdx.guiscardgame.GuisCardGame;

public class RulesScreen implements Screen {

    private static final int VIRTUAL_WIDTH = 1080;
    private static final int VIRTUAL_HEIGHT = 648;

    private final GuisCardGame game;
    private final Stage stage;
    private final Music rulesMusic;
    private final Texture backgroundTexture;

    public RulesScreen(final GuisCardGame guisCardGame) {
        this.game = guisCardGame;
        this.stage = new Stage(new ExtendViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT));

        this.rulesMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/rulesmusic.ogg"));
        this.rulesMusic.setLooping(true);

        this.backgroundTexture = new Texture(Gdx.files.internal("images/rulesscreen.png"));

        Image background = new Image(backgroundTexture);
        background.setFillParent(true);
        stage.addActor(background);

        setupInputListener();
    }

    private void setupInputListener() {
        stage.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                Gdx.input.setInputProcessor(null);
                if (rulesMusic.isPlaying()) rulesMusic.stop();
                game.setScreen(new MainMenuScreen(game));
                return true;
            }
        });
    }

    @Override
    public void show() {

        if (rulesMusic != null && !rulesMusic.isPlaying()) {
            rulesMusic.play();
        }
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.BLACK);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        if (rulesMusic != null) rulesMusic.stop();
    }

    @Override
    public void dispose() {

        stage.dispose();
        backgroundTexture.dispose();
        if (rulesMusic != null) rulesMusic.dispose();
    }

    @Override public void pause()  {}
    @Override public void resume() {}
}

