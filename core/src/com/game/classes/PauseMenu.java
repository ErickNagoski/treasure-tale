package com.game.classes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.TimeUtils;
import com.game.PlayGame;

/**
 * Menu de pause (tecla P), usado por todas as fases.
 *
 * Como usar numa fase: chamar {@link #abre()} no fim do render quando P for apertado e,
 * enquanto {@link #estaAberto()}, chamar {@link #atualizaEDesenha()} no lugar do jogo.
 * Opções: Continuar, Configurações (volumes) e Voltar ao menu.
 */
public class PauseMenu {

    private static final int MENU = 0, CONFIG = 1;
    private static final float[] LINHAS = {295, 240, 185};

    private final PlayGame game;
    private final OrthographicCamera camera;
    private final BitmapFont font;
    private final Texture branco;
    private final Sound previa;
    private final Vector3 tmp = new Vector3();

    private Sound musica;
    private long musicaId = -1;
    private TextureRegion fundo;
    private boolean aberto, pediuMenu;
    private int tela = MENU, sel;
    private long inicioNanos, duracaoPendente;

    public PauseMenu(PlayGame game, OrthographicCamera camera) {
        this.game = game;
        this.camera = camera;
        font = new BitmapFont(Gdx.files.internal("fonte.fnt"));
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        branco = new Texture(pm);
        pm.dispose();
        previa = Gdx.audio.newSound(Gdx.files.internal("colisao.wav"));
    }

    /** Informa a música da fase (e o id devolvido por play/loop) para o pause abaixar o volume. */
    public void setMusica(Sound musica, long id) {
        this.musica = musica;
        this.musicaId = id;
    }

    public boolean estaAberto() {
        return aberto;
    }

    /** true (uma vez) quando o jogador escolheu "Voltar ao menu". */
    public boolean pediuMenu() {
        return pediuMenu;
    }

    /** Tempo (nanossegundos) que durou a última pausa; devolve 0 se não houve nova retomada. */
    public long consomeDuracaoPausa() {
        long d = duracaoPendente;
        duracaoPendente = 0;
        return d;
    }

    /** Abre o pause usando uma foto da tela atual como fundo. */
    public void abre() {
        if (aberto) return;
        liberaFundo();
        fundo = ScreenUtils.getFrameBufferTexture();
        aberto = true;
        pediuMenu = false;
        tela = MENU;
        sel = 0;
        inicioNanos = TimeUtils.nanoTime();
        aplicaVolumeMusica();
    }

    private void fecha() {
        aberto = false;
        duracaoPendente = TimeUtils.nanoTime() - inicioNanos;
        if (musica != null && musicaId != -1) musica.setVolume(musicaId, Config.audiomusica);
        liberaFundo();
    }

    private void liberaFundo() {
        if (fundo != null) {
            fundo.getTexture().dispose();
            fundo = null;
        }
    }

    private void aplicaVolumeMusica() {
        if (musica != null && musicaId != -1) musica.setVolume(musicaId, Config.audiomusica * 0.3f);
    }

    // ------------------------------------------------------------------ lógica

    private boolean mouseMexeu() {
        return Gdx.input.getDeltaX() != 0 || Gdx.input.getDeltaY() != 0;
    }

    private boolean dentro(float x, float y, float w, float h) {
        return tmp.x >= x && tmp.x <= x + w && tmp.y >= y && tmp.y <= y + h;
    }

    private void atualiza() {
        tmp.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(tmp);
        boolean clique = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);

        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            fecha();
            return;
        }

        if (tela == MENU) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) { fecha(); return; }
            if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) sel = (sel + 2) % 3;
            if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) sel = (sel + 1) % 3;
            for (int i = 0; i < 3; i++) {
                if (dentro(230, LINHAS[i] - 38, 340, 48)) {
                    if (mouseMexeu()) sel = i;
                    if (clique) { sel = i; ativa(i); return; }
                }
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) ativa(sel);
        } else {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) { tela = MENU; sel = 1; return; }
            if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) sel = (sel + 2) % 3;
            if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) sel = (sel + 1) % 3;
            if (sel < 2) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) ajusta(sel, -1);
                if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) ajusta(sel, +1);
            }
            for (int i = 0; i < 3; i++) {
                if (!dentro(230, LINHAS[i] - 38, 340, 48)) continue;
                if (mouseMexeu()) sel = i;
                if (!clique) continue;
                sel = i;
                if (i == 2) { tela = MENU; sel = 1; return; }
                if (dentro(385, LINHAS[i] - 38, 50, 48)) ajusta(i, -1);
                else if (dentro(515, LINHAS[i] - 38, 50, 48)) ajusta(i, +1);
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) && sel == 2) { tela = MENU; sel = 1; }
        }
    }

    private void ativa(int opcao) {
        if (opcao == 0) {
            fecha();
        } else if (opcao == 1) {
            tela = CONFIG;
            sel = 0;
        } else {
            pediuMenu = true;
        }
    }

    private void ajusta(int linha, int sentido) {
        if (linha == 0) {
            Config.audiomusica = MathUtils.clamp(Math.round((Config.audiomusica + sentido * 0.1f) * 10) / 10f, 0f, 1f);
            aplicaVolumeMusica();
            Config.salva();
        } else {
            Config.audioFx = MathUtils.clamp(Math.round((Config.audioFx + sentido * 0.1f) * 10) / 10f, 0f, 1f);
            previa.play(0.5f * Config.audioFx);
            Config.salva();
        }
    }

    // ------------------------------------------------------------------ desenho

    public void atualizaEDesenha() {
        atualiza();
        if (!aberto) return;

        SpriteBatch b = game.batch;
        b.setProjectionMatrix(camera.combined);
        b.begin();
        b.setColor(Color.WHITE);
        if (fundo != null) b.draw(fundo, 0, 0, 800, 460);
        b.setColor(0f, 0f, 0f, 0.65f);
        b.draw(branco, 0, 0, 800, 460);

        // painel com borda dourada
        b.setColor(0.85f, 0.65f, 0.25f, 1f);
        b.draw(branco, 196, 86, 408, 288);
        b.setColor(0.12f, 0.07f, 0.04f, 0.97f);
        b.draw(branco, 200, 90, 400, 280);
        b.setColor(Color.WHITE);

        font.setColor(1f, 0.85f, 0.35f, 1f);
        font.draw(b, tela == MENU ? "PAUSADO" : "CONFIGURACOES", 200, 355, 400, Align.center, false);

        if (tela == MENU) {
            String[] nomes = {"Continuar", "Configuracoes", "Voltar ao menu"};
            for (int i = 0; i < 3; i++) {
                font.setColor(i == sel ? Color.YELLOW : Color.WHITE);
                font.draw(b, (i == sel ? "> " : "") + nomes[i], 200, LINHAS[i], 400, Align.center, false);
            }
            font.setColor(0.7f, 0.7f, 0.7f, 1f);
            font.draw(b, "P para continuar", 200, 125, 400, Align.center, false);
        } else {
            String[] nomes = {"Musica", "Efeitos"};
            float[] valores = {Config.audiomusica, Config.audioFx};
            for (int i = 0; i < 2; i++) {
                font.setColor(i == sel ? Color.YELLOW : Color.WHITE);
                font.draw(b, nomes[i], 230, LINHAS[i]);
                font.draw(b, "<", 400, LINHAS[i]);
                font.draw(b, Math.round(valores[i] * 100) + "%", 420, LINHAS[i], 100, Align.center, false);
                font.draw(b, ">", 530, LINHAS[i]);
            }
            font.setColor(2 == sel ? Color.YELLOW : Color.WHITE);
            font.draw(b, (2 == sel ? "> " : "") + "Voltar", 200, LINHAS[2], 400, Align.center, false);
            font.setColor(0.7f, 0.7f, 0.7f, 1f);
            font.draw(b, "Setas esquerda e direita mudam o volume", 200, 125, 400, Align.center, false);
        }
        font.setColor(Color.WHITE);
        b.end();
    }

    public void dispose() {
        liberaFundo();
        font.dispose();
        branco.dispose();
        previa.dispose();
    }
}
