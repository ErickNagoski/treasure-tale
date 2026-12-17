package com.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.game.PlayGame;
import com.game.classes.Config;

import java.util.Iterator;

import static com.game.PlayGame.HEIGHT;
import static com.game.PlayGame.WIDTH;
import static com.game.classes.Functions.readHighScore;
import static com.game.classes.Functions.saveHighScore;

/**
 * Fase 4: o chefe do mar, o polvo.
 * O barco atira (Espaço) no polvo enquanto desvia dos tentáculos, que
 * sempre avisam na água onde vão bater. Com pouca vida o polvo fica bravo:
 * ataca mais rápido, com mais tentáculos, e solta tinta que atrapalha a visão.
 */
public class Fase4 implements Screen {

    private static final int BOSS_VIDA_MAX = 25;
    private static final int MAX_VIDAS = 5;
    private static final float BOSS_W = 248, BOSS_H = 208, BOSS_Y = 232;
    private static final float TENT_BASE_Y = 30;

    // tempos de um tentáculo (segundos): aviso (variável) + sobe + bate + recolhe
    private static final float T_SOBE = 0.15f, T_BATE = 0.35f, T_RECOLHE = 0.25f;

    private static final int JOGANDO = 0, MORRENDO = 1, VITORIA = 2;

    private static class Tentaculo {
        float x, t, aviso;
    }

    private static class Mancha {
        float x, y, t;
    }

    //Global
    private Stage stage;
    private Stage stagepts;
    private OrthographicCamera camera;
    private PlayGame game;
    private Viewport gamePort;
    private com.game.classes.PauseMenu pausa;

    //Texturas
    private Texture backGroundTexture, barcoTexture, vidaTexture, gameOverTexture, finalTexture;
    private Texture[] respira = new Texture[3];
    private Texture bravoTex, danoTex, afundaTex;
    private Texture[] tentTex = new Texture[3];
    private Texture avisoTex, tintaTex, barraFundoTex, barraCheiaTex, balaTex;
    private BitmapFont font;

    //Objetos
    private Rectangle barco;
    private Rectangle bossHit = new Rectangle();
    private Array<Rectangle> tiros = new Array<Rectangle>();
    private Array<Tentaculo> tentaculos = new Array<Tentaculo>();
    private Array<Mancha> manchas = new Array<Mancha>();
    private Array<Rectangle> coracoes = new Array<Rectangle>();
    private Rectangle golpe = new Rectangle();

    //Estado
    private int estado = JOGANDO;
    private int vida;
    private int bossVida = BOSS_VIDA_MAX;
    private float tempo, tempoMorte, flashDano, invulneravel, cooldownTiro;
    private float proxAtaque = 2.5f, proxTinta = 10f, proxCoracao = 20f;
    private float bossX = 276;
    private boolean instruction, musicaTocando;
    private int cont = 1;
    private int highScore;

    //Labels
    private Label labelV, labelPt, labelMpts, labelPontucao;

    //Sons
    private Sound sound = Gdx.audio.newSound(Gdx.files.internal("Soundtrack-level3.wav"));
    private Sound gameoverSound = Gdx.audio.newSound(Gdx.files.internal("gameOverSond.wav"));
    private Sound colisaoSound = Gdx.audio.newSound(Gdx.files.internal("colisao.wav"));
    private Sound tiroSound = Gdx.audio.newSound(Gdx.files.internal("Effect - Atack.wav"));
    private Sound vidaSound = Gdx.audio.newSound(Gdx.files.internal("Effect - Pulo.wav"));

    public Fase4(PlayGame game, int vidaInicial) {
        this.game = game;
        this.vida = Math.max(1, vidaInicial);

        camera = new OrthographicCamera();
        camera.setToOrtho(false, WIDTH, HEIGHT);
        gamePort = new FitViewport(WIDTH, HEIGHT, camera);
        pausa = new com.game.classes.PauseMenu(game, camera);
        stage = new Stage(new ScreenViewport());
        stagepts = new Stage(new ScreenViewport());

        backGroundTexture = new Texture("mar2.png");
        barcoTexture = new Texture("barcoCima.png");
        vidaTexture = new Texture("vida.png");
        gameOverTexture = new Texture("gameover.png");
        finalTexture = new Texture("final.png");
        for (int i = 0; i < 3; i++) {
            respira[i] = new Texture("polvo_respira_" + i + ".png");
            tentTex[i] = new Texture("polvo_tentaculo_" + i + ".png");
        }
        bravoTex = new Texture("polvo_bravo.png");
        danoTex = new Texture("polvo_dano.png");
        afundaTex = new Texture("polvo_afunda.png");
        avisoTex = new Texture("polvo_aviso.png");
        tintaTex = new Texture("polvo_tinta.png");
        barraFundoTex = new Texture("polvo_barra_fundo.png");
        barraCheiaTex = new Texture("polvo_barra_cheia.png");
        balaTex = new Texture("bala.png");

        highScore = readHighScore();

        barco = new Rectangle();
        barco.x = WIDTH / 2 - 50;
        barco.y = 20;
        barco.width = 100;
        barco.height = 130;

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        font = new BitmapFont(Gdx.files.internal("fonte.fnt"));
        labelStyle.font = font;
        labelStyle.fontColor = Color.RED;

        labelPt = new Label("" + game.pontos, labelStyle);
        labelPt.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth() / 12);
        labelPt.setPosition(560, 435);
        stage.addActor(labelPt);

        Label label = new Label("Pontos", labelStyle);
        label.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth() / 12);
        label.setPosition(450, 435);
        stage.addActor(label);

        labelV = new Label("" + vida, labelStyle);
        labelV.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth() / 12);
        labelV.setPosition(90, 428);
        stage.addActor(labelV);

        labelMpts = new Label("High-Score " + highScore, labelStyle);
        labelMpts.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth() / 12);
        labelMpts.setPosition(210, 150);
        stagepts.addActor(labelMpts);

        labelPontucao = new Label("Score " + game.pontos, labelStyle);
        labelPontucao.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth() / 12);
        labelPontucao.setPosition(210, 200);
        stagepts.addActor(labelPontucao);
    }

    private boolean bravo() {
        return bossVida <= BOSS_VIDA_MAX * 0.4f;
    }

    @Override
    public void show() {
    }

    @Override
    public void render(float delta) {
        if (pausa.estaAberto()) {
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            pausa.atualizaEDesenha();
            long d = pausa.consomeDuracaoPausa();
            if (d > 0) {
                // (esta fase não usa temporizadores em nanossegundos)
            }
            if (pausa.pediuMenu()) {
                game.setScreen(new MenuScreen(game));
            }
            return;
        }
        renderJogo(delta);
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            pausa.abre();
        }
    }

    private void renderJogo(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        game.batch.setProjectionMatrix(camera.combined);
        camera.update();

        if (!instruction) {
            game.batch.begin();
            game.batch.draw(backGroundTexture, 0, 0);
            font.setColor(Color.WHITE);
            font.draw(game.batch, "FASE 4 - O POLVO", 230, 340);
            font.draw(game.batch, "Setas: mover o barco", 200, 280);
            font.draw(game.batch, "ESPACO: atirar no polvo", 200, 240);
            font.draw(game.batch, "Fuja dos tentaculos (veja o aviso na agua)", 120, 200);
            font.draw(game.batch, "ENTER para comecar", 200, 140);
            game.batch.end();
            if (Gdx.input.isKeyPressed(Input.Keys.ENTER)) {
                instruction = true;
            }
            return;
        }

        if (!musicaTocando) {
            pausa.setMusica(sound, sound.loop(Config.audiomusica));
            musicaTocando = true;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4) && estado == JOGANDO) {
            bossVida = Math.max(1, bossVida - 10); // atalho de teste
        }

        tempo += delta;

        if (estado == VITORIA) {
            game.batch.begin();
            game.batch.draw(finalTexture, 0, 0);
            game.batch.end();
            if (Gdx.input.isKeyPressed(Input.Keys.ENTER)) {
                game.setScreen(new MenuScreen(game));
            }
            return;
        }
        if (vida <= 0) {
            fimDeJogo(delta);
            return;
        }
        if (estado == MORRENDO) {
            morrendo(delta);
            return;
        }
        jogar(delta);
    }

    private void jogar(float delta) {
        //barco
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) barco.x -= 200 * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) barco.x += 200 * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) barco.y += 200 * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) barco.y -= 200 * delta;
        if (barco.x < 0) barco.x = 0;
        if (barco.x > 800 - 100) barco.x = 800 - 100;
        if (barco.y < 0) barco.y = 0;
        if (barco.y > 190) barco.y = 190;

        //tiro (um por aperto, com pequena pausa)
        cooldownTiro -= delta;
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && cooldownTiro <= 0) {
            Rectangle t = new Rectangle(barco.x + barco.width / 2 - 8, barco.y + barco.height - 10, 16, 16);
            tiros.add(t);
            cooldownTiro = 0.35f;
            tiroSound.play(0.6f * Config.audioFx);
        }

        //polvo: balança de um lado para o outro
        bossX = 276 + MathUtils.sin(tempo * (bravo() ? 0.9f : 0.6f)) * 130;
        bossHit.set(bossX + 54, BOSS_Y + 40, 140, 130);
        flashDano -= delta;
        invulneravel -= delta;

        //tiros
        for (Iterator<Rectangle> it = tiros.iterator(); it.hasNext(); ) {
            Rectangle t = it.next();
            t.y += 520 * delta;
            if (t.overlaps(bossHit)) {
                it.remove();
                bossVida--;
                flashDano = 0.12f;
                game.pontos += 5;
                colisaoSound.play(0.5f * Config.audioFx);
                if (bossVida <= 0) {
                    estado = MORRENDO;
                    tempoMorte = 0;
                    tentaculos.clear();
                    manchas.clear();
                    game.pontos += 100;
                    sound.stop();
                }
            } else if (t.y > HEIGHT) {
                it.remove();
            }
        }

        if (estado == JOGANDO) {
            ataques(delta);
            tinta(delta);
            coracoes(delta);
        }

        desenha(false);
        labelPt.setText("" + game.pontos);
        stage.act(delta);
        stage.draw();
    }

    private void ataques(float delta) {
        proxAtaque -= delta;
        if (proxAtaque <= 0) {
            float fr = bossVida / (float) BOSS_VIDA_MAX;
            int n = fr > 0.6f ? 1 : (bravo() ? 3 : 2);
            for (int i = 0; i < n; i++) {
                Tentaculo tt = new Tentaculo();
                // o primeiro mira no barco; os outros caem em lugares aleatórios
                tt.x = i == 0 ? barco.x + barco.width / 2 - 40 + MathUtils.random(-60f, 60f)
                        : MathUtils.random(0f, 720f);
                tt.x = MathUtils.clamp(tt.x, -10, 730);
                tt.aviso = bravo() ? 0.7f : 1.0f;
                tentaculos.add(tt);
            }
            proxAtaque = fr > 0.6f ? 2.4f : (bravo() ? 1.3f : 1.8f);
        }

        for (Iterator<Tentaculo> it = tentaculos.iterator(); it.hasNext(); ) {
            Tentaculo tt = it.next();
            tt.t += delta;
            float ini = tt.aviso + T_SOBE;
            if (tt.t >= ini && tt.t < ini + T_BATE && invulneravel <= 0) {
                golpe.set(tt.x + 24, TENT_BASE_Y, 32, 200);
                if (golpe.overlaps(barco)) {
                    vida--;
                    labelV.setText("" + Math.max(0, vida));
                    invulneravel = 1.5f;
                    colisaoSound.play(0.5f * Config.audioFx);
                }
            }
            if (tt.t > ini + T_BATE + T_RECOLHE) it.remove();
        }
    }

    private void tinta(float delta) {
        if (bravo()) {
            proxTinta -= delta;
            if (proxTinta <= 0) {
                Mancha m = new Mancha();
                m.x = MathUtils.random(60f, 460f);
                m.y = MathUtils.random(0f, 200f);
                manchas.add(m);
                proxTinta = 12f;
            }
        }
        for (Iterator<Mancha> it = manchas.iterator(); it.hasNext(); ) {
            Mancha m = it.next();
            m.t += delta;
            if (m.t > 4f) it.remove();
        }
    }

    private void coracoes(float delta) {
        proxCoracao -= delta;
        if (proxCoracao <= 0) {
            coracoes.add(new Rectangle(MathUtils.random(0f, 750f), HEIGHT, 48, 40));
            proxCoracao = MathUtils.random(20f, 28f);
        }
        for (Iterator<Rectangle> it = coracoes.iterator(); it.hasNext(); ) {
            Rectangle c = it.next();
            c.y -= 150 * delta;
            if (c.overlaps(barco)) {
                vidaSound.play(Config.audioFx);
                if (vida < MAX_VIDAS) {
                    vida++;
                    labelV.setText("" + vida);
                } else {
                    game.pontos += 5;
                }
                it.remove();
            } else if (c.y + 40 < 0) {
                it.remove();
            }
        }
    }

    private Texture frameDoPolvo() {
        if (flashDano > 0) return danoTex;
        if (bravo()) return bravoTex;
        int[] seq = {0, 1, 2, 1};
        return respira[seq[((int) (tempo / 0.35f)) % 4]];
    }

    private void desenha(boolean morrendo) {
        game.batch.begin();
        game.batch.draw(backGroundTexture, 0, 0);
        game.batch.draw(vidaTexture, 50, 430);

        if (!morrendo) {
            game.batch.draw(frameDoPolvo(), bossX, BOSS_Y, BOSS_W, BOSS_H);
        }

        //avisos na água e tentáculos
        for (Tentaculo tt : tentaculos) {
            if (tt.t < tt.aviso) {
                float pisca = (tt.t / tt.aviso);
                game.batch.setColor(1, 1, 1, 0.45f + 0.55f * pisca);
                game.batch.draw(avisoTex, tt.x + 40 - 56, TENT_BASE_Y - 8);
                game.batch.setColor(Color.WHITE);
            } else {
                float t = tt.t - tt.aviso;
                int f = t < T_SOBE ? 0 : (t < T_SOBE + T_BATE ? 1 : 2);
                game.batch.draw(tentTex[f], tt.x, TENT_BASE_Y);
            }
        }

        //barco (pisca quando acabou de levar dano)
        if (invulneravel <= 0 || ((int) (invulneravel * 10)) % 2 == 0) {
            game.batch.draw(barcoTexture, barco.x, barco.y);
        }

        for (Rectangle t : tiros) game.batch.draw(balaTex, t.x, t.y);
        for (Rectangle c : coracoes) game.batch.draw(vidaTexture, c.x, c.y, c.width, c.height);

        //tinta (cobre parte da tela e some aos poucos)
        for (Mancha m : manchas) {
            float a = m.t < 3f ? 1f : (4f - m.t);
            game.batch.setColor(1, 1, 1, a);
            game.batch.draw(tintaTex, m.x, m.y);
            game.batch.setColor(Color.WHITE);
        }

        //barra de vida do polvo
        float fr = MathUtils.clamp(bossVida / (float) BOSS_VIDA_MAX, 0f, 1f);
        game.batch.draw(barraFundoTex, 140, 424);
        int w = (int) (224 * fr);
        if (w > 0) {
            game.batch.draw(barraCheiaTex, 148, 432, w, 16, 8, 8, w, 16, false, false);
        }
        game.batch.end();
    }

    private void morrendo(float delta) {
        tempoMorte += delta;
        desenha(true);
        float a = MathUtils.clamp(1f - tempoMorte / 2.5f, 0f, 1f);
        game.batch.begin();
        game.batch.setColor(1, 1, 1, a);
        game.batch.draw(afundaTex, bossX, BOSS_Y - tempoMorte * 80, BOSS_W, BOSS_H);
        game.batch.setColor(Color.WHITE);
        game.batch.end();
        labelPt.setText("" + game.pontos);
        stage.act(delta);
        stage.draw();
        if (tempoMorte > 2.5f) {
            //o polvo afundou: o pirata chega na Ilha do Tesouro (Fase 5)
            game.setScreen(new Fase5(game, vida));
        }
    }

    private void fimDeJogo(float delta) {
        sound.stop();
        labelPontucao.setText("Score " + game.pontos);
        if (game.pontos > highScore) {
            labelMpts.setText("High-Score " + game.pontos);
            saveHighScore(game.pontos);
            highScore = game.pontos;
        }
        if (cont == 1) {
            gameoverSound.play(Config.audioFx);
            cont++;
        }
        game.batch.begin();
        game.batch.draw(gameOverTexture, 0, 0);
        game.batch.end();
        stagepts.act(delta);
        stagepts.draw();
        if (Gdx.input.isKeyPressed(Input.Keys.ENTER)) {
            game.setScreen(new MenuScreen(game));
        }
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        pausa.dispose();
        sound.stop();
        sound.dispose();
        gameoverSound.dispose();
        colisaoSound.dispose();
        tiroSound.dispose();
        vidaSound.dispose();
        backGroundTexture.dispose();
        barcoTexture.dispose();
        vidaTexture.dispose();
        gameOverTexture.dispose();
        finalTexture.dispose();
        for (int i = 0; i < 3; i++) {
            respira[i].dispose();
            tentTex[i].dispose();
        }
        bravoTex.dispose();
        danoTex.dispose();
        afundaTex.dispose();
        avisoTex.dispose();
        tintaTex.dispose();
        barraFundoTex.dispose();
        barraCheiaTex.dispose();
        balaTex.dispose();
        font.dispose();
        stage.dispose();
        stagepts.dispose();
    }
}
