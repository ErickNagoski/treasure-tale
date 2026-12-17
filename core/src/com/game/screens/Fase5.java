package com.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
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

import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;

import static com.game.PlayGame.HEIGHT;
import static com.game.PlayGame.WIDTH;
import static com.game.classes.Functions.readHighScore;
import static com.game.classes.Functions.saveHighScore;

/**
 * Fase 5: a Ilha do Tesouro.
 * O pirata anda em todas as direções pela areia e enfrenta esqueletos que
 * nascem em qualquer ponto do chão e vão atrás dele. Aos 1000 pontos o baú se abre.
 */
public class Fase5 implements Screen {

    private static final int PONTOS_FINAL = 1000;
    private static final int PONTOS_CERCO = 900;
    private static final int MAX_VIDAS = 5;

    // área da areia onde os pés dos personagens podem ficar
    private static final float X_MIN = 0, X_MAX = 680, Y_MIN = 0, Y_MAX = 190;

    private static final int COMUM = 0, GUERREIRO = 1, BARBA = 2;
    private static final int NASCENDO = 0, ANDANDO = 1, OSSOS = 2, REMONTANDO = 3;
    private static final int JOGANDO = 0, BAU = 1, VITORIA = 2;

    private static final float FRAME = 0.14f;

    private static class Esqueleto {
        float x, y;
        int tipo, estado, vida;
        float t, recuperacao, fase;
        boolean remontou;
        boolean viradoDireita;
    }

    private static class Coracao {
        float x, y, t;
    }

    //Global
    private Stage stage;
    private Stage stagepts;
    private OrthographicCamera camera;
    private PlayGame game;
    private Viewport gamePort;
    private com.game.classes.PauseMenu pausa;
    private Texture instrTex;

    //Texturas
    private Texture[] bauTex = new Texture[5]; // quadros do baú abrindo (1 a 4)
    private int bauFrame;
    private Texture fundoTex, vidaTex, gameOverTex, finalTex, brancoTex, espadaTex;
    private Texture pirataParadoD, pirataParadoE, pirataAtaqueD, pirataAtaqueE, pirataSheetD, pirataSheetE;
    private Animation<TextureRegion> pirataAniD, pirataAniE;
    private Texture[] comumE = new Texture[3], comumD = new Texture[3];
    private Texture[] guerE = new Texture[3], guerD = new Texture[3];
    private Texture guerBloqE, guerBloqD;
    private Texture[] levantando = new Texture[3];
    private Texture ossosTex, remonta0Tex, remonta1Tex;
    private Texture[] barbaE = new Texture[3], barbaD = new Texture[3]; // direita, parado, esquerda
    private BitmapFont font;

    //Estado do pirata
    private float px = 360, py = 90;          // canto inferior esquerdo do sprite
    private boolean ladoDireito = true;
    private boolean andando;
    private float ataqueTempo = -1f, invulneravel;
    private boolean golpeAplicado;
    private int vida;

    //Mundo
    private Array<Esqueleto> esqueletos = new Array<Esqueleto>();
    private Array<Coracao> coracoes = new Array<Coracao>();
    private int estado = JOGANDO;
    private float tempo, proxSpawn = 1.5f, proxCoracao = 15f, tempoBau, avisoCerco;
    private boolean cercoFeito, instruction, musicaTocando;
    private int pontosInicio;
    private int cont = 1;
    private int highScore;

    private Label labelV, labelPt, labelMpts, labelPontucao;

    //Sons
    private Sound sound = Gdx.audio.newSound(Gdx.files.internal("Soundtrack-level3.wav"));
    private Sound gameoverSound = Gdx.audio.newSound(Gdx.files.internal("gameOverSond.wav"));
    private Sound colisaoSound = Gdx.audio.newSound(Gdx.files.internal("colisao.wav"));
    private Sound ataqueSound = Gdx.audio.newSound(Gdx.files.internal("Effect - Atack.wav"));
    private Sound vidaSound = Gdx.audio.newSound(Gdx.files.internal("Effect - Pulo.wav"));

    public Fase5(PlayGame game, int vidaInicial) {
        this.game = game;
        this.vida = Math.min(MAX_VIDAS, Math.max(3, vidaInicial));
        this.pontosInicio = Math.min(game.pontos, PONTOS_CERCO);

        camera = new OrthographicCamera();
        camera.setToOrtho(false, WIDTH, HEIGHT);
        gamePort = new FitViewport(WIDTH, HEIGHT, camera);
        pausa = new com.game.classes.PauseMenu(game, camera);
        instrTex = new Texture("instrucoesFase5.png");
        stage = new Stage(new ScreenViewport());
        stagepts = new Stage(new ScreenViewport());

        fundoTex = new Texture("ilha_fundo.png");
        for (int i = 1; i <= 4; i++) bauTex[i] = new Texture("bau_abre_" + i + ".png");
        vidaTex = new Texture("vida.png");
        gameOverTex = new Texture("gameover.png");
        finalTex = new Texture("final_tesouro.png");
        espadaTex = new Texture("espada.png");
        pirataParadoD = new Texture("pirataDireita0.png");
        pirataParadoE = new Texture("pirataEsquerda0.png");
        pirataAtaqueD = new Texture("pirataAtaqueR.png");
        pirataAtaqueE = new Texture("pirataAtaqueL.png");
        pirataSheetD = new Texture("pirataAnimationD.png");
        pirataSheetE = new Texture("pirataAnimationE.png");
        pirataAniD = criaAnimacao(pirataSheetD);
        pirataAniE = criaAnimacao(pirataSheetE);

        for (int i = 0; i < 3; i++) {
            comumE[i] = new Texture("esq_comum_" + i + ".png");
            comumD[i] = new Texture("esq_comum_" + i + "_dir.png");
            guerE[i] = new Texture("esq_guerreiro_" + i + ".png");
            guerD[i] = new Texture("esq_guerreiro_" + i + "_dir.png");
            levantando[i] = new Texture("esq_levantando_" + i + ".png");
        }
        guerBloqE = new Texture("esq_guerreiro_bloqueio.png");
        guerBloqD = new Texture("esq_guerreiro_bloqueio_dir.png");
        ossosTex = new Texture("esq_ossos.png");
        remonta0Tex = new Texture("esq_remonta_0.png");
        remonta1Tex = new Texture("esq_remonta_1.png");

        // pirata de barba cinza (mini chefe): frames direita, parado, esquerda
        barbaE[0] = new Texture("Inimigos/Inimigo3Direita.png");
        barbaE[1] = new Texture("Inimigos/Inimigo3Parado.png");
        barbaE[2] = new Texture("Inimigos/Inimigo3Esquerda.png");
        barbaD[0] = new Texture("Inimigos/Inimigo3DireitaEspelhado-ok.png");
        barbaD[1] = new Texture("Inimigos/Inimigo3ParadoEspelhado.png");
        barbaD[2] = new Texture("Inimigos/Inimigo3EsquerdaEspelhado.png");

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        brancoTex = new Texture(pm);
        pm.dispose();

        highScore = readHighScore();

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        font = new BitmapFont(Gdx.files.internal("fonte.fnt"));
        labelStyle.font = font;
        labelStyle.fontColor = Color.RED;

        labelPt = new Label("" + game.pontos, labelStyle);
        labelPt.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth() / 12);
        labelPt.setPosition(720, 435);
        stage.addActor(labelPt);

        Label label = new Label("Pontos", labelStyle);
        label.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth() / 12);
        label.setPosition(600, 435);
        stage.addActor(label);

        labelV = new Label("" + vida, labelStyle);
        labelV.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth() / 12);
        labelV.setPosition(90, 430);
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

    /** Folha de 3 quadros -> animação passo, parado, passo, parado. */
    private Animation<TextureRegion> criaAnimacao(Texture sheet) {
        TextureRegion[][] tmp = TextureRegion.split(sheet, sheet.getWidth() / 3, sheet.getHeight());
        TextureRegion[] f = tmp[0];
        return new Animation<TextureRegion>(0.12f, new TextureRegion[]{f[1], f[0], f[2], f[0]});
    }

    private float progresso() {
        int ini = Math.min(pontosInicio, PONTOS_FINAL - 1);
        return MathUtils.clamp((game.pontos - ini) / (float) (PONTOS_FINAL - ini), 0f, 1f);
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
            game.batch.draw(instrTex, 0, -20);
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

        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5) && estado == JOGANDO) {
            game.pontos += 100; // atalho de teste
        }

        tempo += delta;

        if (estado == VITORIA) {
            game.batch.begin();
            game.batch.draw(finalTex, 0, 0);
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
        if (estado == BAU) {
            bau(delta);
            return;
        }
        jogar(delta);
    }

    // ------------------------------------------------------------------ jogo

    private void jogar(float delta) {
        moverPirata(delta);
        atacar(delta);
        spawns(delta);
        atualizaEsqueletos(delta);
        coracoes(delta);

        if (game.pontos >= PONTOS_CERCO && !cercoFeito) {
            cercoFeito = true;
            avisoCerco = 2.5f;
            for (int i = 0; i < 8; i++) spawnEsqueleto(i < 6 ? COMUM : GUERREIRO, true);
        }
        avisoCerco -= delta;

        if (game.pontos >= PONTOS_FINAL) {
            estado = BAU;
            tempoBau = 0;
            sound.stop();
            for (Esqueleto e : esqueletos) {
                e.estado = OSSOS;
                e.remontou = true;
                e.t = 0;
            }
        }

        invulneravel -= delta;
        desenha();
        labelPt.setText("" + game.pontos);
        stage.act(delta);
        stage.draw();
    }

    private void moverPirata(float delta) {
        float dx = 0, dy = 0;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) dx -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) dx += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) dy += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) dy -= 1;
        if (dx != 0 && dy != 0) { dx *= 0.7071f; dy *= 0.7071f; }
        px = MathUtils.clamp(px + dx * 200 * delta, X_MIN, X_MAX);
        py = MathUtils.clamp(py + dy * 200 * delta, Y_MIN, Y_MAX);
        if (dx > 0) ladoDireito = true;
        if (dx < 0) ladoDireito = false;
        andando = dx != 0 || dy != 0;
    }

    private void atacar(float delta) {
        ataqueTempo -= delta;
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && ataqueTempo <= -0.15f) {
            ataqueTempo = 0.25f;
            golpeAplicado = false;
            ataqueSound.play(0.6f * Config.audioFx);
        }
        // o golpe acerta no meio do balanço
        if (ataqueTempo > 0 && ataqueTempo <= 0.18f && !golpeAplicado) {
            golpeAplicado = true;
            aplicaGolpe();
        }
    }

    private boolean atacando() {
        return ataqueTempo > 0;
    }

    private void aplicaGolpe() {
        float ax = ladoDireito ? px + 60 : px - 40;   // alcance horizontal da espada
        for (Esqueleto e : esqueletos) {
            if (e.estado != ANDANDO || e.recuperacao > 0) continue;
            float bx = e.x + 35;
            boolean horizontal = bx < ax + 100 && bx + 50 > ax;
            boolean vertical = Math.abs(e.y - py) <= 45;
            if (!horizontal || !vertical) continue;

            boolean bloqueando = e.tipo == GUERREIRO && escudoLevantado(e);
            if (bloqueando) {
                colisaoSound.play(0.3f * Config.audioFx);
                e.recuperacao = 0.3f;
                e.x += ladoDireito ? 25 : -25;
                continue;
            }
            e.vida--;
            colisaoSound.play(0.5f * Config.audioFx);
            e.recuperacao = 0.4f;
            e.x += ladoDireito ? 45 : -45;
            if (e.vida <= 0) {
                game.pontos += e.tipo == COMUM ? 10 : (e.tipo == GUERREIRO ? 20 : 30);
                if (e.tipo == BARBA || e.remontou) {
                    e.estado = -1; // some de vez
                } else {
                    e.estado = OSSOS;
                    e.t = 0;
                }
            }
        }
    }

    private boolean escudoLevantado(Esqueleto e) {
        return e.estado == ANDANDO && ((tempo + e.fase * 3f) % 2.4f) < 0.7f;
    }

    // ---------------------------------------------------------------- esqueletos

    private int vivos() {
        int n = 0;
        for (Esqueleto e : esqueletos) if (e.estado == NASCENDO || e.estado == ANDANDO) n++;
        return n;
    }

    private void spawns(float delta) {
        proxSpawn -= delta;
        float p = progresso();
        if (proxSpawn <= 0) {
            int limite = 3 + (int) (8 * p);
            if (vivos() < limite) {
                int tipo = COMUM;
                float r = MathUtils.random();
                if (p > 0.2f && r < 0.08f) tipo = BARBA;
                else if (r < 0.15f + 0.25f * p) tipo = GUERREIRO;
                spawnEsqueleto(tipo, false);
            }
            proxSpawn = 3.0f - 2.1f * p;
        }
    }

    private void spawnEsqueleto(int tipo, boolean semLimiteDeDistancia) {
        Esqueleto e = new Esqueleto();
        e.tipo = tipo;
        e.fase = MathUtils.random(1f);
        e.vida = tipo == COMUM ? 1 : (tipo == GUERREIRO ? 2 : 3);
        if (tipo == BARBA) {
            // o barba cinza chega pela lateral da tela
            boolean esq = MathUtils.randomBoolean();
            e.x = esq ? -120 : 800;
            e.y = MathUtils.random(Y_MIN, Y_MAX);
            e.estado = ANDANDO;
        } else {
            // nasce em qualquer ponto da areia, a uma distância mínima do pirata
            float x = 0, y = 0;
            for (int i = 0; i < 25; i++) {
                x = MathUtils.random(X_MIN, X_MAX);
                y = MathUtils.random(Y_MIN, Y_MAX);
                float dx = x - px, dy = (y - py) * 1.5f;
                if (Math.sqrt(dx * dx + dy * dy) >= 230) break;
            }
            e.x = x;
            e.y = y;
            e.estado = NASCENDO;
        }
        esqueletos.add(e);
    }

    private float velocidade(Esqueleto e) {
        float p = progresso();
        if (e.tipo == BARBA) return 130;
        if (e.tipo == GUERREIRO) return 55 + 25 * p;
        return 70 + 40 * p;
    }

    private void atualizaEsqueletos(float delta) {
        Rectangle corpo = new Rectangle(px + 35, py, 50, 110);
        for (Iterator<Esqueleto> it = esqueletos.iterator(); it.hasNext(); ) {
            Esqueleto e = it.next();
            e.t += delta;
            e.recuperacao -= delta;
            switch (e.estado) {
                case NASCENDO:
                    if (e.t >= 1.05f) { e.estado = ANDANDO; e.t = 0; }
                    break;
                case ANDANDO: {
                    float alvoX = px, alvoY = py;
                    float dx = alvoX - e.x, dy = alvoY - e.y;
                    float dist = (float) Math.sqrt(dx * dx + dy * dy);
                    e.viradoDireita = dx > 0;
                    if (e.recuperacao <= 0 && dist > 1) {
                        float v = velocidade(e) * delta;
                        e.x += dx / dist * v;
                        e.y += dy / dist * v;
                    }
                    // encostou de verdade no pirata?
                    if (invulneravel <= 0 && e.recuperacao <= 0) {
                        boolean horizontal = e.x + 35 < corpo.x + corpo.width && e.x + 85 > corpo.x;
                        boolean vertical = Math.abs(e.y - py) <= 30;
                        if (horizontal && vertical) {
                            vida--;
                            labelV.setText("" + Math.max(0, vida));
                            invulneravel = 1.5f;
                            e.recuperacao = 0.9f;
                            e.x += e.viradoDireita ? -50 : 50;
                            colisaoSound.play(0.5f * Config.audioFx);
                        }
                    }
                    break;
                }
                case OSSOS: {
                    // pisar nos ossos destrói de vez
                    Rectangle pes = new Rectangle(px + 30, py, 60, 25);
                    Rectangle pilha = new Rectangle(e.x + 25, e.y, 70, 30);
                    if (pes.overlaps(pilha)) {
                        game.pontos += 5;
                        colisaoSound.play(0.3f * Config.audioFx);
                        it.remove();
                        continue;
                    }
                    if (!e.remontou && e.t >= 4f) { e.estado = REMONTANDO; e.t = 0; }
                    break;
                }
                case REMONTANDO:
                    if (e.t >= 0.6f) {
                        e.estado = ANDANDO;
                        e.remontou = true;
                        e.vida = 1;
                        e.t = 0;
                    }
                    break;
                default:
                    it.remove();
            }
        }
    }

    private void coracoes(float delta) {
        proxCoracao -= delta;
        if (proxCoracao <= 0) {
            Coracao c = new Coracao();
            c.x = MathUtils.random(40f, 700f);
            c.y = MathUtils.random(10f, 190f);
            coracoes.add(c);
            proxCoracao = MathUtils.random(18f, 26f);
        }
        Rectangle corpo = new Rectangle(px + 25, py, 70, 100);
        for (Iterator<Coracao> it = coracoes.iterator(); it.hasNext(); ) {
            Coracao c = it.next();
            c.t += delta;
            if (new Rectangle(c.x, c.y, 48, 40).overlaps(corpo)) {
                vidaSound.play(Config.audioFx);
                if (vida < MAX_VIDAS) {
                    vida++;
                    labelV.setText("" + vida);
                } else {
                    game.pontos += 5;
                }
                it.remove();
            } else if (c.t > 12f) {
                it.remove();
            }
        }
    }

    // ------------------------------------------------------------------ desenho

    private Texture texturaDoEsqueleto(Esqueleto e) {
        int[] seq = {1, 0, 2, 0};
        int idx = seq[((int) ((tempo + e.fase) / FRAME)) % 4];
        switch (e.estado) {
            case NASCENDO:
                return levantando[Math.min(2, (int) (e.t / 0.35f))];
            case OSSOS:
                return e.t > 3f && !e.remontou ? remonta0Tex : ossosTex;
            case REMONTANDO:
                return remonta1Tex;
            default:
                if (e.tipo == BARBA) {
                    int[] s2 = {0, 1, 2, 1};
                    int i2 = s2[((int) ((tempo + e.fase) / FRAME)) % 4];
                    return e.viradoDireita ? barbaD[i2] : barbaE[i2];
                }
                if (e.tipo == GUERREIRO) {
                    if (escudoLevantado(e)) return e.viradoDireita ? guerBloqD : guerBloqE;
                    return e.viradoDireita ? guerD[idx] : guerE[idx];
                }
                return e.viradoDireita ? comumD[idx] : comumE[idx];
        }
    }

    private void desenhaEsqueleto(Esqueleto e) {
        game.batch.setColor(Color.WHITE);
        if (e.recuperacao > 0 && e.estado == ANDANDO) {
            game.batch.setColor(1f, 0.7f, 0.7f, 1f); // leva dano: fica avermelhado
        }
        game.batch.draw(texturaDoEsqueleto(e), e.x, e.y);
        game.batch.setColor(Color.WHITE);
    }

    private void desenhaPirata() {
        if (invulneravel > 0 && ((int) (invulneravel * 10)) % 2 != 0) return;
        if (atacando()) {
            if (ladoDireito) {
                game.batch.draw(espadaTex, px + 64 + 40, py + 64);
                game.batch.draw(pirataAtaqueD, px, py);
            } else {
                game.batch.draw(espadaTex, px, py + 64);
                game.batch.draw(pirataAtaqueE, px, py);
            }
        } else if (andando) {
            TextureRegion f = (ladoDireito ? pirataAniD : pirataAniE).getKeyFrame(tempo, true);
            game.batch.draw(f, px, py);
        } else {
            game.batch.draw(ladoDireito ? pirataParadoD : pirataParadoE, px, py);
        }
    }

    private void desenha() {
        game.batch.begin();
        game.batch.draw(fundoTex, -80, 0);
        if (estado == BAU && bauFrame > 0) game.batch.draw(bauTex[bauFrame], 640, 40);
        game.batch.draw(vidaTex, 50, 430);

        // corações no chão
        for (Coracao c : coracoes) {
            boolean some = c.t > 9f && ((int) (c.t * 6)) % 2 == 0;
            if (!some) game.batch.draw(vidaTex, c.x, c.y, 48, 40);
        }

        // ordem de profundidade: quem está mais abaixo na tela aparece na frente
        java.util.ArrayList<Esqueleto> lista = toList(esqueletos);
        Collections.sort(lista, new Comparator<Esqueleto>() {
            @Override
            public int compare(Esqueleto a, Esqueleto b) {
                return Float.compare(b.y, a.y);
            }
        });
        boolean pirataDesenhado = false;
        for (Esqueleto e : lista) {
            if (!pirataDesenhado && e.y <= py) {
                desenhaPirata();
                pirataDesenhado = true;
            }
            desenhaEsqueleto(e);
        }
        if (!pirataDesenhado) desenhaPirata();

        if (avisoCerco > 0) {
            font.setColor(Color.WHITE);
            font.draw(game.batch, "O CERCO!", 330, 330);
        }
        game.batch.end();
    }

    private java.util.ArrayList<Esqueleto> toList(Array<Esqueleto> a) {
        java.util.ArrayList<Esqueleto> l = new java.util.ArrayList<Esqueleto>();
        for (Esqueleto e : a) l.add(e);
        return l;
    }

    // --------------------------------------------------------------- final

    private void bau(float delta) {
        tempoBau += delta;
        // o baú se abre: quadros a cada 0,3 s a partir de 1,2 s; depois uma pausa com ele aberto
        int novo = tempoBau < 1.2f ? 0 : Math.min(4, 1 + (int) ((tempoBau - 1.2f) / 0.3f));
        if (novo != bauFrame) {
            if (novo == 1 || novo == 4) vidaSound.play(Config.audioFx);
            bauFrame = novo;
        }
        desenha();
        // o baú brilha cada vez mais forte
        float a = MathUtils.clamp(tempoBau / 3f, 0f, 1f);
        if (bauFrame >= 2) a = 0.5f; // com o baú aberto o brilho é mais suave
        float pulsa = 0.5f + 0.5f * MathUtils.sin(tempoBau * 8f);
        game.batch.begin();
        game.batch.setColor(1f, 0.9f, 0.4f, 0.15f + 0.45f * a * pulsa);
        game.batch.draw(brancoTex, 649, 25, 150, 130);
        game.batch.setColor(1f, 1f, 0.8f, 0.5f * a);
        game.batch.draw(brancoTex, 685, 55, 80, 70);
        game.batch.setColor(Color.WHITE);
        game.batch.end();
        stage.act(delta);
        stage.draw();
        if (tempoBau > 5.2f) {
            estado = VITORIA;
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
        game.batch.draw(gameOverTex, 0, 0);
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
        instrTex.dispose();
        sound.stop();
        sound.dispose();
        gameoverSound.dispose();
        colisaoSound.dispose();
        ataqueSound.dispose();
        vidaSound.dispose();
        fundoTex.dispose();
        for (int i = 1; i <= 4; i++) bauTex[i].dispose();
        vidaTex.dispose();
        gameOverTex.dispose();
        finalTex.dispose();
        espadaTex.dispose();
        brancoTex.dispose();
        pirataParadoD.dispose();
        pirataParadoE.dispose();
        pirataAtaqueD.dispose();
        pirataAtaqueE.dispose();
        pirataSheetD.dispose();
        pirataSheetE.dispose();
        for (int i = 0; i < 3; i++) {
            comumE[i].dispose();
            comumD[i].dispose();
            guerE[i].dispose();
            guerD[i].dispose();
            levantando[i].dispose();
            barbaE[i].dispose();
            barbaD[i].dispose();
        }
        guerBloqE.dispose();
        guerBloqD.dispose();
        ossosTex.dispose();
        remonta0Tex.dispose();
        remonta1Tex.dispose();
        font.dispose();
        stage.dispose();
        stagepts.dispose();
    }
}
