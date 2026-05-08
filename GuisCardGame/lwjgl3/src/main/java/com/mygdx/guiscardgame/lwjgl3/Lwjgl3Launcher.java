package com.mygdx.guiscardgame.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.mygdx.guiscardgame.GuisCardGame;

public class Lwjgl3Launcher {
    public static void main(String[] args) {

        if (System.getProperty("os.name").toLowerCase().contains("mac")) {
            if (StartupHelper.startNewJvmIfRequired()) return;
        }

        try {
            createApplication();
        } catch (Throwable t) {
            t.printStackTrace();
            System.exit(1);
        }
    }

    private static Lwjgl3Application createApplication() {
        return new Lwjgl3Application(new GuisCardGame(), getDefaultConfiguration());
    }

    private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle("GuisCardGame");
        configuration.useVsync(true);

        configuration.setForegroundFPS(60);
        configuration.setWindowedMode(1170, 540);

        return configuration;
    }
}

