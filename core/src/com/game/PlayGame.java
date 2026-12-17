package com.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.game.screens.MenuScreen;

public class PlayGame extends Game {
	public SpriteBatch batch;

	public static final int WIDTH = 800;
	public static final int HEIGHT = 460;
	public static int pontos = 0;

	@Override
	public void create () {
		batch = new SpriteBatch();
		com.game.classes.Config.carrega();
		setScreen(new MenuScreen(this));
	}

	/**
	 * Troca de tela e libera os recursos da tela anterior (texturas, sons, stages).
	 * O dispose roda no inicio do proximo frame, para nao liberar nada que a tela
	 * anterior ainda use no restante do frame atual.
	 */
	@Override
	public void setScreen (Screen screen) {
		final Screen anterior = getScreen();
		super.setScreen(screen);
		if (anterior != null && anterior != screen) {
			Gdx.app.postRunnable(new Runnable() {
				@Override
				public void run () {
					anterior.dispose();
				}
			});
		}
	}

	@Override
	public void dispose () {
		super.dispose();
		if (getScreen() != null) getScreen().dispose();
		batch.dispose();
	}
}
