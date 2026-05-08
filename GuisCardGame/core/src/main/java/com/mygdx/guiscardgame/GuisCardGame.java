package com.mygdx.guiscardgame;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mygdx.guiscardgame.screens.IntroScreen;

public class GuisCardGame extends Game {

    public SpriteBatch batch;

    @Override
    public void create() {

        batch = new SpriteBatch();

        setScreen(new IntroScreen(this));
    }

    @Override
    public void render() {

        super.render();
    }

    @Override
    public void dispose() {

        batch.dispose();
    }
}

