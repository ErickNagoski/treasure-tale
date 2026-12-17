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
import com.badlogic.gdx.utils.TimeUtils;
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
 * Fase 3: o barco volta ao mar, agora com redemoinhos que puxam o barco.
 * Há menos pedras que na Fase 1 e as vidas aparecem no mar como corações
 * que precisam ser coletados.
 */
public class Fase3 implements Screen {

    private static final int PONTOS_INICIO = 300;
    private static final int PONTOS_VITORIA = 500;
    private static final int MAX_VIDAS = 5;
    private static final float RAIO_PUXAO = 190f;     // distância em que o redemoinho começa a puxar
    private static final float FORCA_PUXAO = 170f;    // px/s no máximo (o barco anda 200 px/s)
    private static final float RAIO_CENTRO = 40f;     // encostar no centro tira uma vida

    /** Objeto que cai no mar: pedra (tipo 0..2), redemoinho ou coração. */
    private static class Objeto extends Rectangle {
        int tipo;
        float giro;
    }

    //Global
    private Stage stage;
    private Stage stagepts;
    private OrthographicCamera camera;
    private PlayGame game;
    private Viewport gamePort;
    private com.game.classes.PauseMenu pausa;

    //Textures
    private Texture backGroundTexture;
    private Texture barcoTexture;
    private Texture pedraTexture;
    private Texture pedra1Texture;
    private Texture pedra2Texture;
    private Texture redemoinhoTexture;
    private Texture vidaTexture;
    private Texture gameOverTexture;
    private BitmapFont font;

    //Objetos
    private Rectangle barco;
    private Array<Objeto> pedras;
    private Array<Objeto> redemoinhos;
    private Array<Objeto> coracoes;

    //Variaveis
    private long lastPedraTime;
    private long lastRedemoinhoTime;
    private long lastCoracaoTime;
    private long intervaloCoracao;
    private Texture moedaTexture;
    private Sound moedaSound;
    private boolean moedaAtiva;
    private float moedaX, moedaY, moedaProx = 10f, moedaT;
    private int vida;
    private Label labelV;
    private Label labelPt;
    private Label labelMpts;
    private Label labelPontucao;
    private int cont = 1;
    private int highScore;
    private boolean instruction;
    private boolean musicaTocando;

    //Sons
    private Sound sound = Gdx.audio.newSound(Gdx.files.internal("SoundTrack_level1.wav"));
    private Sound gameoverSound = Gdx.audio.newSound(Gdx.files.internal("gameOverSond.wav"));
    private Sound colisaoSound = Gdx.audio.newSound(Gdx.files.internal("colisao.wav"));
    private Sound vidaSound = Gdx.audio.newSound(Gdx.files.internal("Effect - Pulo.wav"));

    public Fase3(PlayGame game) {
        this.game = game;

        camera = new OrthographicCamera();
        camera.setToOrtho(false, WIDTH, HEIGHT);
        gamePort = new FitViewport(WIDTH, HEIGHT, camera);
        pausa = new com.game.classes.PauseMenu(game, camera);
        stage = new Stage(new ScreenViewport());
        stagepts = new Stage(new ScreenViewport());

        backGroundTexture = new Texture("mar2.png");
        barcoTexture = new Texture("barcoCima.png");
        pedraTexture = new Texture("pedra.png");
        pedra1Texture = new Texture("Pedra1.png");
        pedra2Texture = new Texture("Pedra2.png");
        redemoinhoTexture = new Texture("redemoinho.png");
        vidaTexture = new Texture("vida.png");
        moedaTexture = new Texture("moeda_ouro.png");
        moedaSound = Gdx.audio.newSound(Gdx.files.internal("Effect - Pulo.wav"));
        gameOverTexture = new Texture("gameover.png");

        vida = 3;
        highScore = readHighScore();

        barco = new Rectangle();
        barco.x = WIDTH / 2 - 64 / 2;
        barco.y = 20;
        barco.width = 100;
        barco.height = 130;

        pedras = new Array<Objeto>();
        redemoinhos = new Array<Objeto>();
        coracoes = new Array<Objeto>();
        lastPedraTime = TimeUtils.nanoTime();
        lastRedemoinhoTime = TimeUtils.nanoTime();
        lastCoracaoTime = TimeUtils.nanoTime();
        intervaloCoracao = sorteiaIntervaloCoracao();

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

        instruction = false;
    }

    /** Progresso na fase: 0 no começo até 1 perto da vitória. */
    private float progresso() {
        return MathUtils.clamp((game.pontos - PONTOS_INICIO) / (float) (PONTOS_VITORIA - PONTOS_INICIO), 0f, 1f);
    }

    private long sorteiaIntervaloCoracao() {
        return (long) MathUtils.random(22000f, 32000f) * 1000000L;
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
                lastPedraTime += d;
            lastRedemoinhoTime += d;
            lastCoracaoTime += d;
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
            font.draw(game.batch, "FASE 3 - REDEMOINHOS", 200, 340);
            font.draw(game.batch, "Setas: mover o barco", 200, 280);
            font.draw(game.batch, "Fuja das pedras e dos redemoinhos", 200, 240);
            font.draw(game.batch, "Pegue os coracoes para ganhar vida", 200, 200);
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

        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
            game.pontos += 40;
        }

        if (game.pontos >= PONTOS_VITORIA && vida > 0) {
            //terminou a Fase 3: o chefe do mar espera na Fase 4
            sound.stop();
            game.setScreen(new Fase4(game, vida));
            return;
        }

        if (vida > 0) {
            jogar(delta);
        } else {
            fimDeJogo(delta);
        }
    }

    private void jogar(float delta) {
        //movimentação do barco
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) barco.x -= 200 * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) barco.x += 200 * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) barco.y += 200 * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) barco.y -= 200 * delta;

        float p = progresso();
        long agora = TimeUtils.nanoTime();

        //gera pedras (menos que na Fase 1: uma por vez)
        long intervaloPedra = (long) ((1900f - 700f * p) * 1000000L);
        if (agora - lastPedraTime > intervaloPedra) {
            Objeto pedra = new Objeto();
            pedra.tipo = MathUtils.random(2);
            pedra.x = MathUtils.random(0, 800 - 64);
            pedra.y = 480;
            pedra.width = 50;
            pedra.height = 50;
            pedras.add(pedra);
            lastPedraTime = agora;
        }

        //gera redemoinhos
        long intervaloRedemoinho = (long) ((4500f - 1700f * p) * 1000000L);
        if (agora - lastRedemoinhoTime > intervaloRedemoinho) {
            Objeto r = new Objeto();
            r.x = MathUtils.random(0, 800 - 128);
            r.y = 480;
            r.width = 128;
            r.height = 128;
            redemoinhos.add(r);
            lastRedemoinhoTime = agora;
        }

        //gera corações (vidas) de vez em quando
        if (agora - lastCoracaoTime > intervaloCoracao) {
            Objeto c = new Objeto();
            c.x = MathUtils.random(0, 800 - 48);
            c.y = 480;
            c.width = 48;
            c.height = 40;
            coracoes.add(c);
            lastCoracaoTime = agora;
            intervaloCoracao = sorteiaIntervaloCoracao();
        }

        //redemoinhos: descem devagar, giram e puxam o barco
        float bx = barco.x + barco.width / 2;
        float by = barco.y + barco.height / 2;
        for (Iterator<Objeto> iter = redemoinhos.iterator(); iter.hasNext(); ) {
            Objeto r = iter.next();
            r.y -= 90 * delta;
            r.giro += 150 * delta;
            float rx = r.x + 64;
            float ry = r.y + 64;
            float dx = rx - bx;
            float dy = ry - by;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);

            if (dist < RAIO_CENTRO) {
                colisaoSound.play(0.5f * Config.audioFx);
                vida = Math.max(0, vida - 2); // o redemoinho tira duas vidas
                labelV.setText("" + vida);
                iter.remove();
                continue;
            }
            if (dist < RAIO_PUXAO) {
                float forca = (1f - dist / RAIO_PUXAO) * FORCA_PUXAO;
                barco.x += dx / dist * forca * delta;
                barco.y += dy / dist * forca * delta;
            }
            if (r.y + 128 < 0) {
                iter.remove();
                game.pontos += 5;
            }
        }

        //limitação de tela
        if (barco.x < 0) barco.x = 0;
        if (barco.x > 800 - 64) barco.x = 800 - 64;
        if (barco.y < 0) barco.y = 0;
        if (barco.y > 330) barco.y = 396 - 64;

        //pedras
        float velPedra = 220 + 80 * p;
        for (Iterator<Objeto> iter = pedras.iterator(); iter.hasNext(); ) {
            Objeto pedra = iter.next();
            pedra.y -= velPedra * delta;
            if (pedra.y + 64 < 0) {
                iter.remove();
                game.pontos++;
            } else if (pedra.overlaps(barco)) {
                colisaoSound.play(0.5f * Config.audioFx);
                vida--;
                labelV.setText("" + vida);
                iter.remove();
            }
        }

        //corações
        for (Iterator<Objeto> iter = coracoes.iterator(); iter.hasNext(); ) {
            Objeto c = iter.next();
            c.y -= 160 * delta;
            if (c.overlaps(barco)) {
                vidaSound.play(Config.audioFx);
                if (vida < MAX_VIDAS) {
                    vida++;
                    labelV.setText("" + vida);
                } else {
                    game.pontos += 5; // já está com a vida cheia: vira pontos
                }
                iter.remove();
            } else if (c.y + 40 < 0) {
                iter.remove();
            }
        }

        //moeda de ouro: aparece poucas vezes e vale 15 pontos
        moedaT += delta;
        if (!moedaAtiva) {
            moedaProx -= delta;
            if (moedaProx <= 0) {
                moedaAtiva = true;
                moedaX = MathUtils.random(0, 800 - 32);
                moedaY = 480;
            }
        } else {
            moedaY -= 170 * delta;
            if (moedaX < barco.x + barco.width && moedaX + 32 > barco.x
                    && moedaY < barco.y + barco.height && moedaY + 32 > barco.y) {
                moedaSound.play(Config.audioFx);
                game.pontos += 15;
                moedaAtiva = false;
                moedaProx = MathUtils.random(14f, 22f);
            } else if (moedaY + 32 < 0) {
                moedaAtiva = false;
                moedaProx = MathUtils.random(8f, 14f);
            }
        }

        //desenho
        game.batch.begin();
        game.batch.draw(backGroundTexture, 0, 0);
        game.batch.draw(vidaTexture, 50, 430);
        for (Objeto r : redemoinhos) {
            game.batch.draw(redemoinhoTexture, r.x, r.y, 64, 64, 128, 128, 1f, 1f, r.giro,
                    0, 0, redemoinhoTexture.getWidth(), redemoinhoTexture.getHeight(), false, false);
        }
        game.batch.draw(barcoTexture, barco.x, barco.y);
        for (Objeto pedra : pedras) {
            game.batch.draw(pedra.tipo == 1 ? pedra1Texture : (pedra.tipo == 2 ? pedra2Texture : pedraTexture), pedra.x, pedra.y);
        }
        for (Objeto c : coracoes) {
            game.batch.draw(vidaTexture, c.x, c.y, c.width, c.height);
        }
        if (moedaAtiva) {
            float larg = 32 * Math.abs(MathUtils.cosDeg(moedaT * 240));
            game.batch.draw(moedaTexture, moedaX + 16 - larg / 2, moedaY, larg, 32);
        }
        game.batch.end();

        labelPt.setText("" + game.pontos);
        stage.act(delta);
        stage.draw();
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
        vidaSound.dispose();
        moedaSound.dispose();
        moedaTexture.dispose();
        backGroundTexture.dispose();
        barcoTexture.dispose();
        pedraTexture.dispose();
        pedra1Texture.dispose();
        pedra2Texture.dispose();
        redemoinhoTexture.dispose();
        vidaTexture.dispose();
        gameOverTexture.dispose();
        font.dispose();
        stage.dispose();
        stagepts.dispose();
    }
}
