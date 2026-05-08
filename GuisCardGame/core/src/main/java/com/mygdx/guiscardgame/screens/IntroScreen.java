package com.mygdx.guiscardgame.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.mygdx.guiscardgame.GuisCardGame;

public class IntroScreen implements Screen {

    private static final float LOGO_FADE_IN_DURATION = 1.5f;

    private static final float BLINK_DURATION = 0.7f;

    private static final float LOGO_WIDTH_FRACTION = 3.3f;

    private static final float START_LABEL_SCALE = 3.0f;

    private static final float LOGO_PADDING_TOP = 30f;

    private static final float LABEL_PADDING_TOP = 200f;

    private static final int VIRTUAL_WIDTH = 1080;
    private static final int VIRTUAL_HEIGHT = 648;

    private final GuisCardGame game;

    private final Stage stage;
    private final Music introMusic;
    private final Texture backgroundTexture;
    private final Texture gameLogoTexture;

    private final BitmapFont labelFont;

    public IntroScreen(final GuisCardGame guisCardGame) {
        this.game = guisCardGame;

        this.stage = new Stage(new ExtendViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT));

        this.introMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/intromusic.ogg"));
        this.introMusic.setLooping(true);

        this.backgroundTexture = new Texture(Gdx.files.internal("images/introbackground.png"));
        this.gameLogoTexture   = new Texture(Gdx.files.internal("images/guisgamelogo.png"));
        this.labelFont         = new BitmapFont();

        buildScene();
        setupInputListener();
    }

    private void buildScene() {

        Image background = new Image(backgroundTexture);
        background.setFillParent(true);
        stage.addActor(background);

        Image logo = createAnimatedLogo();

        Label startLabel = createBlinkingLabel();

        Table table = new Table();
        table.setFillParent(true);
        table.top();
        stage.addActor(table);

        float logoWidth  = stage.getWidth() / LOGO_WIDTH_FRACTION;

        float ratio      = (float) gameLogoTexture.getHeight() / gameLogoTexture.getWidth();
        float logoHeight = logoWidth * ratio;

        table.add(logo).size(logoWidth, logoHeight).padTop(LOGO_PADDING_TOP).row();
        table.add(startLabel).expandY().padTop(LABEL_PADDING_TOP);
    }

    private Image createAnimatedLogo() {
        Image logo = new Image(gameLogoTexture);
        logo.setScaling(Scaling.fit);
        logo.setOrigin(Align.center);

        logo.getColor().a = 0f;
        logo.addAction(Actions.fadeIn(LOGO_FADE_IN_DURATION));

        return logo;
    }

    private Label createBlinkingLabel() {
        Label.LabelStyle style = new Label.LabelStyle(labelFont, Color.WHITE);
        Label label = new Label("Pulsa en cualquier sitio para empezar...", style);
        label.setFontScale(START_LABEL_SCALE);

        label.addAction(Actions.forever(
            Actions.sequence(
                Actions.fadeOut(BLINK_DURATION),
                Actions.fadeIn(BLINK_DURATION)
            )
        ));

        return label;
    }

    private void setupInputListener() {
        stage.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                Gdx.input.setInputProcessor(null);
                if (introMusic.isPlaying()) introMusic.stop();
                game.setScreen(new MainMenuScreen(game));
                return true;
            }
        });
    }

    @Override
    public void show() {

        if (introMusic != null && !introMusic.isPlaying()) {
            introMusic.play();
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

        if (introMusic != null) introMusic.stop();
    }

    @Override
    public void dispose() {

        stage.dispose();
        gameLogoTexture.dispose();
        backgroundTexture.dispose();
        labelFont.dispose();
        if (introMusic != null) introMusic.dispose();
    }

    @Override public void pause()  {}
    @Override public void resume() {}
}

