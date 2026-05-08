package com.mygdx.guiscardgame.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.mygdx.guiscardgame.GuisCardGame;

public class MainMenuScreen implements Screen {

    private static final int VIRTUAL_WIDTH = 1080;
    private static final int VIRTUAL_HEIGHT = 648;
    private static final float LOGO_WIDTH_FRACTION = 3.0f;
    private static final float LOGO_PADDING_TOP = 30f;
    private static final float BUTTON_PADDING_RIGHT = 30f;
    private static final float BUTTON_GAP = 20f;
    private static final float BUTTON_PADDING_BOTTOM = 30f;

    private final Stage stage;
    private final Music mainMenuMusic;
    private final Texture backgroundTexture;
    private final Texture gameLogoTexture;
    private final Texture btnVsCpuNormal,  btnVsCpuPressed;
    private final Texture btnExitNormal,   btnExitPressed;
    private final Texture btnRulesNormal,  btnRulesPressed;

    public MainMenuScreen(final GuisCardGame game) {
        stage = new Stage(new ExtendViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT));

        mainMenuMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/mainmenumusic.ogg"));
        mainMenuMusic.setLooping(true);

        backgroundTexture = new Texture(Gdx.files.internal("images/background_menu.png"));
        gameLogoTexture   = new Texture(Gdx.files.internal("images/guisgamelogo.png"));

        btnVsCpuNormal  = new Texture(Gdx.files.internal("images/btn_vs_cpu_normal.png"));
        btnVsCpuPressed = new Texture(Gdx.files.internal("images/btn_vs_cpu_pressed.png"));
        btnExitNormal   = new Texture(Gdx.files.internal("images/btn_exit_normal.png"));
        btnExitPressed  = new Texture(Gdx.files.internal("images/btn_exit_pressed.png"));
        btnRulesNormal  = new Texture(Gdx.files.internal("images/rules.png"));
        btnRulesPressed = new Texture(Gdx.files.internal("images/pressedrules.png"));

        buildScene(game);
    }

    private void buildScene(final GuisCardGame game) {
        Image background = new Image(backgroundTexture);
        background.setFillParent(true);
        stage.addActor(background);

        Image logo = new Image(gameLogoTexture);
        logo.setScaling(Scaling.fit);
        ImageButton btnVsCpu = createButton(btnVsCpuNormal, btnVsCpuPressed);
        ImageButton btnRules = createButton(btnRulesNormal, btnRulesPressed);
        ImageButton btnExit  = createButton(btnExitNormal,  btnExitPressed);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        table.add(logo)
             .width(stage.getWidth() / LOGO_WIDTH_FRACTION)
             .colspan(2)
             .padTop(LOGO_PADDING_TOP)
             .row();

        table.add(btnVsCpu).colspan(2).padBottom(BUTTON_GAP).row();
        table.add(btnRules).padRight(BUTTON_PADDING_RIGHT).padBottom(BUTTON_PADDING_BOTTOM);
        table.add(btnExit).padBottom(BUTTON_PADDING_BOTTOM);

        btnVsCpu.addListener(goToScreen(game, true));
        btnRules.addListener(goToScreen(game, false));
        btnExit.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { Gdx.app.exit(); }
        });
    }

    private ClickListener goToScreen(final GuisCardGame game, final boolean toGame) {
        return new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                Gdx.input.setInputProcessor(null);
                if (mainMenuMusic.isPlaying()) mainMenuMusic.stop();
                game.setScreen(toGame ? new GameScreen(game) : new RulesScreen(game));
            }
        };
    }

    private ImageButton createButton(Texture normal, Texture pressed) {
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
        style.up   = new TextureRegionDrawable(new TextureRegion(normal));
        style.down = new TextureRegionDrawable(new TextureRegion(pressed));
        return new ImageButton(style);
    }

    @Override
    public void show() {
        if (mainMenuMusic != null) mainMenuMusic.play();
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
        Gdx.input.setInputProcessor(null);
        if (mainMenuMusic != null) mainMenuMusic.stop();
    }

    @Override
    public void dispose() {
        stage.dispose();
        gameLogoTexture.dispose();
        backgroundTexture.dispose();
        btnVsCpuNormal.dispose();
        btnVsCpuPressed.dispose();
        btnExitNormal.dispose();
        btnExitPressed.dispose();
        btnRulesNormal.dispose();
        btnRulesPressed.dispose();
        if (mainMenuMusic != null) mainMenuMusic.dispose();
    }

    @Override public void pause()  {}
    @Override public void resume() {}
}
