package com.game.classes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.math.MathUtils;

/** Volumes do jogo. Ficam salvos no Preferences para valerem na proxima vez que o jogo abrir. */
public class Config {
    private static final String PREFS_NAME = "game3t";
    private static final String CHAVE_MUSICA = "volumeMusica";
    private static final String CHAVE_FX = "volumeEfeitos";

    public static float audiomusica = 0.5f;
    public static float audioFx = 1;

    /** Le os volumes salvos (chamar uma vez ao iniciar o jogo). */
    public static void carrega() {
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        audiomusica = MathUtils.clamp(prefs.getFloat(CHAVE_MUSICA, audiomusica), 0f, 1f);
        audioFx = MathUtils.clamp(prefs.getFloat(CHAVE_FX, audioFx), 0f, 1f);
    }

    /** Salva os volumes atuais (chamar sempre que o jogador mudar um deles). */
    public static void salva() {
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        prefs.putFloat(CHAVE_MUSICA, audiomusica);
        prefs.putFloat(CHAVE_FX, audioFx);
        prefs.flush();
    }
}
