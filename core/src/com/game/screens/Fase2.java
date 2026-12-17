package com.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

import com.game.PlayGame;
import com.game.classes.Config;

import java.util.ArrayList;
import java.util.Iterator;

import static com.game.PlayGame.HEIGHT;
import static com.game.PlayGame.WIDTH;
import static com.game.classes.Functions.readHighScore;
import static com.game.classes.Functions.saveHighScore;

public class Fase2 implements Screen {
    //Global
    private Stage stage;
    private Stage stagepts;
    private OrthographicCamera camera;
    private PlayGame game;
    private Viewport gamePort;
    private com.game.classes.PauseMenu pausa;
    private boolean carrega;

    private static  final int FRAME_COLS = 3, FRAME_ROWS =1;
    private static final float FRAME_TIME = 0.12f;
    private static final int PONTOS_VITORIA = 150;
    private static final float DURACAO_ATAQUE = 0.25f;
    private static final float INTERVALO_ATAQUE = 0.15f;

    // Cada aperto de Espaço = um ataque. Segurar a tecla não repete o ataque.
    private boolean atacando = false;
    private float ataqueTempo = -1f;

    /** Progresso na Fase 2: 0 (começo, 50 pontos) até 250 (nos 150 pontos do fim). */
    private int progresso() {
        float p = (game.pontos - 50) * 250f / (PONTOS_VITORIA - 50);
        return Math.max(0, Math.min(250, Math.round(p)));
    }

    /** Inimigo com defesa: o forte (Inimigo 3) precisa de 2 golpes. */
    private static class Inimigo extends Rectangle {
        float fase = MathUtils.random(1f);
        boolean forte;
        int vida = 1;
        float recuperacao;
        boolean morrendo;   // acabou de morrer: pisca branco por um instante e some
        float tempoMorte;
    }

    /** Ordem dos quadros da folha: passo, parado, passo, parado (anda mais fluido). */
    private static TextureRegion[] ordena(TextureRegion[] f) {
        return new TextureRegion[]{f[1], f[0], f[2], f[0]};
    }

    //Textures
    private String textura;
    private String texturaLeftEnemy;
    private String texturaRightEnemy;
    private Texture backGroundTexture;
    private Texture finalTexture;
    private Texture vidaIconTexture;
    private Texture instrucoesTexture;
    private Texture gameoverTexture;
    private Texture pirataEsqParadoTexture;
    private Texture pirataDirParadoTexture;
    private Texture pirataAtaqueLTexture;
    private Texture pirataAtaqueRTexture;
    private Texture espadaTexture;
    private float danoTempo; // pirata piscando em vermelho ao levar dano
    private Texture moedaTexture;
    private Sound moedaSound;
    private boolean moedaAtiva;
    private float moedaX, moedaVida, moedaProx = 6f, moedaT;
    private BitmapFont font;
    private Texture pirataTexture;
    private Texture enemyLeftTexture;
    private Texture enemyRightTexture;

    //Variaveis
    private int vidas;
    private long lastEnemyTime;
    private int cont;
    private int contEnemy;
    private boolean lado;
    private float att;
    private float attIni;
    private int highScore;
    private boolean parado;
    private boolean instruction;

    //Espada
    private Rectangle espada;

    //inimigos
    private ArrayList<Inimigo> iniLeft;
    private ArrayList<Inimigo> iniRight;
    private Texture[] inimigo3Tex;
    private Animation<TextureRegion> forteParaEsquerda;
    private Animation<TextureRegion> forteParaDireita;

    //player
    private Rectangle pirata;

    //Labels
    private Label lblPontos;
    private Label lblPt;
    private Label lblVidas;
    private float stateTime;
    private Label labelMpts;
    private Label labelPontucao;

    //Animação
    private Animation<TextureRegion> walkAnimation;
    private Texture walkSheet;
    private Texture leftWalk;
    private Animation<TextureRegion>iniLeftWalk;
    private Texture pirataRightWalk;
    private Animation<TextureRegion>pirataRightAni;
    private Texture pirataLeftWalk;
    private Animation<TextureRegion>pirataLeftAni;
    private int contM;
    private int cont2;

    //Musica
    Sound sound = Gdx.audio.newSound(Gdx.files.internal("Soundtrack-level3.wav"));
    Sound gameoverSound = Gdx.audio.newSound(Gdx.files.internal("gameOverSond.wav"));



    public Fase2(PlayGame game) {
        this.game = game;

        parado = true;

        //Global
        camera = new OrthographicCamera();
        camera.setToOrtho(false, WIDTH, HEIGHT);
        gamePort = new FitViewport(WIDTH, HEIGHT, camera);
        pausa = new com.game.classes.PauseMenu(game, camera);
        stage = new Stage(new ScreenViewport());
        stagepts = new Stage(new ScreenViewport());

        //Texturas
        backGroundTexture = new Texture("Mapa.png");

        //Texturas que eram recarregadas a cada frame no render()
        finalTexture = new Texture("final.png");
        vidaIconTexture = new Texture("vida.png");
        instrucoesTexture = new Texture("instrucoesFase2.png");
        gameoverTexture = new Texture("gameover.png");
        pirataEsqParadoTexture = new Texture("pirataEsquerda0.png");
        pirataDirParadoTexture = new Texture("pirataDireita0.png");
        pirataAtaqueLTexture = new Texture("pirataAtaqueL.png");
        pirataAtaqueRTexture = new Texture("pirataAtaqueR.png");
        espadaTexture = new Texture("espada.png");
        moedaTexture = new Texture("moeda_ouro.png");
        moedaSound = Gdx.audio.newSound(Gdx.files.internal("Effect - Pulo.wav"));

        textura = "pirataDireita0.png";
        pirataTexture = new Texture(textura);

        texturaRightEnemy = "ini2Direita0.png";
        enemyRightTexture = new Texture(texturaRightEnemy);

        texturaLeftEnemy = "ini2Esquerda0.png";
        enemyLeftTexture = new Texture(texturaLeftEnemy);

        carrega = true;

        highScore = readHighScore();

        //Pirata
        pirata = new Rectangle();
        pirata.x = 400;
        pirata.y = 200;
        pirata.width = 20;
        pirata.height = 160;

        //Espada
        espada = new Rectangle();
        espada.x = pirata.x ;
        espada.y = 0;

        //Inimigos
        iniRight = new ArrayList<Inimigo>();
        spawEnemyRight();
        iniLeft = new ArrayList<Inimigo>();
        spawEnemyLeft();

        //variaveis

        cont = 0;
        contEnemy = 0;
        lado = true;
        att = 0;
        attIni = 0;
        cont2 =1;
        contM = 1;

        //Labels

        com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle labelStyle = new com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle();
        font = new BitmapFont(Gdx.files.internal("fonte.fnt"));
        labelStyle.font = font;
        labelStyle.fontColor = Color.RED;

        lblPontos = new com.badlogic.gdx.scenes.scene2d.ui.Label(""+game.pontos, labelStyle);
        lblPontos.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth()/12);
        lblPontos.setPosition(720,435);
        stage.addActor(lblPontos);

        lblPt = new com.badlogic.gdx.scenes.scene2d.ui.Label("Pontos",labelStyle);
        lblPt.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth()/12);
        lblPt.setPosition(600,435);
        stage.addActor(lblPt);

        lblVidas = new com.badlogic.gdx.scenes.scene2d.ui.Label(""+vidas,labelStyle);
        lblVidas.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth()/12);
        lblVidas.setPosition(90,430);
        stage.addActor(lblVidas);

        labelMpts = new Label("High-Score "+ highScore,labelStyle);

        labelMpts.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth()/12);
        labelMpts.setPosition(210,150);
        stagepts.addActor(labelMpts);

        labelPontucao = new Label("Score "+ game.pontos,labelStyle);
        labelPontucao.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth()/12);
        labelPontucao.setPosition(210,200);
        stagepts.addActor(labelPontucao);

        //##############################################################################################
        walkSheet = new Texture(Gdx.files.internal("animation.png"));
        TextureRegion[][] tmp = TextureRegion.split(walkSheet,
                walkSheet.getWidth()/FRAME_COLS,
                walkSheet.getHeight()/FRAME_ROWS);
        TextureRegion[] walkFrames = new TextureRegion[FRAME_COLS*FRAME_ROWS];
        int index = 0;
        for (int i = 0; i < FRAME_ROWS; i++) {
            for (int j = 0; j < FRAME_COLS; j++) {
                walkFrames[index++] = tmp[i][j];
            }
        }
        walkAnimation = new Animation<TextureRegion>(FRAME_TIME, ordena(walkFrames));
        //#####################################################################################
        leftWalk = new Texture(Gdx.files.internal("animation2.png"));
        TextureRegion[][] tmp2 = TextureRegion.split(leftWalk,
                leftWalk.getWidth()/FRAME_COLS,
                leftWalk.getHeight()/FRAME_ROWS);
        TextureRegion[] walkFrames2 = new TextureRegion[FRAME_COLS*FRAME_ROWS];
        int index2 = 0;
        for (int i = 0; i < FRAME_ROWS; i++) {
            for (int j = 0; j < FRAME_COLS; j++) {
                walkFrames2[index2++] = tmp2[i][j];
            }
        }
        iniLeftWalk = new Animation<TextureRegion>(FRAME_TIME, ordena(walkFrames2));

        //#####################################################################################
        pirataRightWalk = new Texture(Gdx.files.internal("pirataAnimationD.png"));
        TextureRegion[][] tmp3 = TextureRegion.split(pirataRightWalk,
                pirataRightWalk.getWidth()/FRAME_COLS,
                pirataRightWalk.getHeight()/FRAME_ROWS);
        TextureRegion[] walkFrames3 = new TextureRegion[FRAME_COLS*FRAME_ROWS];
        int index3 = 0;
        for (int i = 0; i < FRAME_ROWS; i++) {
            for (int j = 0; j < FRAME_COLS; j++) {
                walkFrames3[index3++] = tmp3[i][j];
            }
        }
        pirataRightAni= new Animation<TextureRegion>(FRAME_TIME, ordena(walkFrames3));

        //#####################################################################################
        pirataLeftWalk = new Texture(Gdx.files.internal("pirataAnimationE.png"));
        TextureRegion[][] tmp4 = TextureRegion.split(pirataLeftWalk,
                pirataLeftWalk.getWidth()/FRAME_COLS,
                pirataLeftWalk.getHeight()/FRAME_ROWS);
        TextureRegion[] walkFrames4 = new TextureRegion[FRAME_COLS*FRAME_ROWS];
        int index4 = 0;
        for (int i = 0; i < FRAME_ROWS; i++) {
            for (int j = 0; j < FRAME_COLS; j++) {
                walkFrames4[index4++] = tmp4[i][j];
            }
        }
        pirataLeftAni = new Animation<TextureRegion>(FRAME_TIME, ordena(walkFrames4));

        //Inimigo 3 (barba cinza): usa todos os quadros dele
        inimigo3Tex = new Texture[6];
        String[] nomes3 = {"Inimigo3Direita", "Inimigo3Parado", "Inimigo3Esquerda",
                "Inimigo3DireitaEspelhado-ok", "Inimigo3ParadoEspelhado", "Inimigo3EsquerdaEspelhado"};
        for (int k = 0; k < 6; k++) inimigo3Tex[k] = new Texture("Inimigos/" + nomes3[k] + ".png");
        forteParaEsquerda = new Animation<TextureRegion>(FRAME_TIME, new TextureRegion(inimigo3Tex[0]),
                new TextureRegion(inimigo3Tex[1]), new TextureRegion(inimigo3Tex[2]), new TextureRegion(inimigo3Tex[1]));
        forteParaDireita = new Animation<TextureRegion>(FRAME_TIME, new TextureRegion(inimigo3Tex[3]),
                new TextureRegion(inimigo3Tex[4]), new TextureRegion(inimigo3Tex[5]), new TextureRegion(inimigo3Tex[4]));

        //#####################################################################################################

        vidas =5;
        stateTime = 0f;

        instruction = false;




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
                lastEnemyTime += d;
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
        parado =true;

        //ataque: um aperto de Espaço dispara um golpe curto, seguido de uma pequena pausa
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && ataqueTempo <= -INTERVALO_ATAQUE) {
            ataqueTempo = DURACAO_ATAQUE;
        }
        ataqueTempo -= Gdx.graphics.getDeltaTime();
        danoTempo -= Gdx.graphics.getDeltaTime();
        atacando = ataqueTempo > 0;

        if(Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)){
            game.pontos += 80;
        }

        if(cont2 ==1 && instruction){
            pausa.setMusica(sound, sound.play(Config.audiomusica));
            cont2++;
        }

        if(game.pontos >= PONTOS_VITORIA && vidas > 0){
            //terminou a Fase 2: o barco volta ao mar na Fase 3
            carrega = false;
            sound.stop();
            game.setScreen(new Fase3(game));
            return;
        }

        //ANIMAÇÂO
        stateTime += Gdx.graphics.getDeltaTime();
        if(carrega) {
            game.batch.begin();
            game.batch.draw(backGroundTexture, -80, 0);
            game.batch.draw(vidaIconTexture, 50, 428);
            //game.batch.draw(pirataTexture, pirata.x, pirata.y);
            game.batch.end();
        }
        lblVidas.setText(""+vidas);
        lblPontos.setText(""+game.pontos);

        if(!instruction){
            game.batch.begin();
            game.batch.draw(instrucoesTexture,0,0);
            game.batch.end();

            if(Gdx.input.isKeyPressed(Input.Keys.ENTER)){
                instruction = true;
            }
        }


        if(vidas>0 && instruction && carrega) {

            // vermelho enquanto o pirata está levando dano
            if (danoTempo > 0) game.batch.setColor(1f, 0.25f, 0.25f, 1f);

            if (!atacando) {
                espada.y = 0;
            }

            if (lado == false && (! Gdx.input.isKeyPressed(Input.Keys.LEFT) && (! atacando))) {
                game.batch.begin();
                game.batch.draw(pirataEsqParadoTexture, pirata.x, pirata.y);
                espada.y = pirata.y + 64;
                game.batch.end();
            }

            if (lado == true && (! Gdx.input.isKeyPressed(Input.Keys.RIGHT) ) && (! atacando)) {
                game.batch.begin();
                game.batch.draw(pirataDirParadoTexture, pirata.x, pirata.y);espada.y = pirata.y + 64;
                game.batch.end();
            }

                //movimentação
                if ((Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) && Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
                    if (lado == false) {
                        espada.y = pirata.y + 64;
                        /*game.batch.begin();
                        game.batch.draw(pirataAtaqueLTexture, pirata.x, pirata.y);espada.y = pirata.y + 64;
                        game.batch.end();*/
                    }
                    if (lado == true ) {
                        espada.y = pirata.y + 64;
                        game.batch.begin();
                        game.batch.draw(pirataAtaqueRTexture, pirata.x, pirata.y);espada.y = pirata.y + 64;
                        game.batch.end();
                    }
                }

                if (Gdx.input.isKeyPressed(Input.Keys.LEFT) ) {
                    pirata.x -= 200 * Gdx.graphics.getDeltaTime();
                    espada.x = pirata.x;
                    parado = false;
                    //textura = "pirataEsquerda0.png";
                    lado = false;

                    if(! atacando) {
                        TextureRegion currentFrame = pirataLeftAni.getKeyFrame(stateTime, true);
                        game.batch.begin();
                        game.batch.draw(currentFrame, pirata.x, pirata.y);
                        game.batch.end();
                        parado = false;
                    }

                }

                if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
                    pirata.x += 200 * Gdx.graphics.getDeltaTime();
                    espada.x = pirata.x + 64;
                    //textura = "pirataDireita0.png";
                    lado = true;

                    if(! atacando) {
                        TextureRegion currentFrame = pirataRightAni.getKeyFrame(stateTime, true);
                        game.batch.begin();
                        game.batch.draw(currentFrame, pirata.x, pirata.y);
                        game.batch.end();
                    }

                }

                if (atacando) {
                    if (lado == false) {
                        game.batch.begin();
                        game.batch.draw(espadaTexture, espada.x, espada.y);
                        game.batch.draw(pirataAtaqueLTexture, pirata.x, pirata.y);
                        game.batch.end();
                        espada.y = pirata.y + 64;
                    }
                    if (lado == true) {

                        game.batch.begin();
                        game.batch.draw(espadaTexture, espada.x + 40, espada.y);
                        game.batch.draw(pirataAtaqueRTexture, pirata.x, pirata.y);espada.y = pirata.y + 64;
                        game.batch.end();
                        espada.y = pirata.y + 64;
                    }
                }

                //Limitação da tela
                if (pirata.x < 100) pirata.x = 100;
                if (pirata.x > 600 - 64) pirata.x = 600 - 64;
                att = 0;
            //}
            game.batch.setColor(Color.WHITE);

        }

        if(vidas <=0){
            game.batch.begin();
            game.batch.draw(gameoverTexture,0,0);
            game.batch.end();

            labelPontucao.setText("Score "+game.pontos);
            if (game.pontos > highScore){
                labelMpts.setText("High-Score "+ game.pontos);
                saveHighScore(game.pontos);
                highScore = game.pontos;
            }

            if(cont == 1){
                gameoverSound.play(.5f * Config.audioFx);
                cont ++;
            }

            stagepts.act(delta);
            stagepts.draw();

            if (Gdx.input.isKeyPressed(Input.Keys.ENTER)){

                game.setScreen(new MenuScreen(game));

            }

            sound.stop();
        }

        if(vidas>0 && instruction && carrega) {
            //gera os inimigos
            geraInimigos();
        };

        if(instruction) {
            for (Iterator<Inimigo> iter = iniLeft.iterator(); iter.hasNext(); ) {
                Inimigo enemy = iter.next();
                if (enemy.morrendo) {
                    enemy.tempoMorte -= Gdx.graphics.getDeltaTime();
                    if (enemy.tempoMorte <= 0) iter.remove();
                    continue;
                }
                enemy.x += velocidade(enemy) * Gdx.graphics.getDeltaTime();
                enemy.recuperacao -= Gdx.graphics.getDeltaTime();

                //pulo
                if (enemy.x < 80) {
                    //System.out.println("entrou");
                    enemy.y = 200;
                }

                //colisão com o pirata
                if (enemy.overlaps(pirata) && (!atacando && (espada.overlaps(enemy)))) {
                    vidas--;
                    danoTempo = 0.35f;
                    iter.remove();
                    continue;
                }

                //Colisão do ataque do pirata
                if (espada.overlaps(enemy) && (atacando) && enemy.recuperacao <= 0) {
                    enemy.vida--;
                    if (enemy.vida <= 0) {
                        game.pontos += enemy.forte ? 20 : 10;
                        enemy.morrendo = true;
                        enemy.tempoMorte = 0.15f;
                    } else {
                        enemy.recuperacao = 0.35f;
                        enemy.x -= 40;
                    }
                }

            }
        }

        if(vidas>0 && instruction && carrega) {
            //Renderização do inimigos da DIREITA

            for (Inimigo ini : iniRight) {

                TextureRegion currentFrame = (ini.forte ? forteParaEsquerda : walkAnimation).getKeyFrame(stateTime + ini.fase, true);
                desenhaInimigo(currentFrame, ini);
            }
        }

        //Movimentação dos inimigos da DIREITA

        if(instruction) {
            for (Iterator<Inimigo> iter = iniRight.iterator(); iter.hasNext(); ) {
                Inimigo enemy = iter.next();
                if (enemy.morrendo) {
                    enemy.tempoMorte -= Gdx.graphics.getDeltaTime();
                    if (enemy.tempoMorte <= 0) iter.remove();
                    continue;
                }
                enemy.x -= velocidade(enemy) * Gdx.graphics.getDeltaTime();
                enemy.recuperacao -= Gdx.graphics.getDeltaTime();

                //colisão com o pirata
                if (enemy.overlaps(pirata) && (!atacando)) {
                    vidas--;
                    danoTempo = 0.35f;
                    iter.remove();
                    continue;
                }

                //pulo
                if (enemy.x < 550) {
                    //System.out.println("entrou");
                    enemy.y = 200;
                }


                //Colisão do ataque do pirata (só conta se estiver atacando, igual aos inimigos da esquerda)
                if (espada.overlaps(enemy) && atacando && enemy.recuperacao <= 0) {
                    enemy.vida--;
                    if (enemy.vida <= 0) {
                        game.pontos += enemy.forte ? 20 : 10;
                        enemy.morrendo = true;
                        enemy.tempoMorte = 0.15f;
                    } else {
                        enemy.recuperacao = 0.35f;
                        enemy.x += 40;
                    }
                }

            }
        }

        if(vidas>0 && instruction && carrega) {
            //Renderização do inimigos da DIREITA

            for (Inimigo ini : iniLeft) {

                TextureRegion currentFrame = (ini.forte ? forteParaDireita : iniLeftWalk).getKeyFrame(stateTime + ini.fase, true);
                desenhaInimigo(currentFrame, ini);
            }
        }

        if(vidas>0 && instruction && carrega){
            atualizaMoeda(delta);
            stage.act(delta);
            stage.draw();
        }

    }

    /** Moeda de ouro no convés: aparece poucas vezes, fica uns segundos e vale 15 pontos. */
    private void atualizaMoeda(float delta) {
        moedaT += delta;
        if (!moedaAtiva) {
            moedaProx -= delta;
            if (moedaProx <= 0) {
                moedaAtiva = true;
                moedaX = MathUtils.random(110, 540);
                moedaVida = 7f;
            }
            return;
        }
        moedaVida -= delta;
        float y = pirata.y + 30 + 6 * MathUtils.sinDeg(moedaT * 200);
        if (moedaX + 32 > pirata.x && moedaX < pirata.x + 90) {
            moedaSound.play(Config.audioFx);
            game.pontos += 15;
            moedaAtiva = false;
            moedaProx = MathUtils.random(10f, 16f);
            return;
        }
        if (moedaVida <= 0) {
            moedaAtiva = false;
            moedaProx = MathUtils.random(8f, 12f);
            return;
        }
        if (moedaVida < 2f && ((int) (moedaVida * 8)) % 2 == 0) return; // pisca no fim
        float larg = 32 * Math.abs(MathUtils.cosDeg(moedaT * 240));
        game.batch.begin();
        game.batch.draw(moedaTexture, moedaX + 16 - larg / 2, y, larg, 32);
        game.batch.end();
    }

    /** Desenha o inimigo; com um brilho branco por cima quando acabou de levar um golpe. */
    private void desenhaInimigo(TextureRegion frame, Inimigo ini) {
        game.batch.begin();
        game.batch.draw(frame, ini.x, ini.y);
        if (ini.morrendo || ini.recuperacao > 0.2f) {
            game.batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            game.batch.setColor(1f, 1f, 1f, 0.85f);
            game.batch.draw(frame, ini.x, ini.y);
            game.batch.setColor(Color.WHITE);
            game.batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        }
        game.batch.end();
    }

    private void geraInimigos() {
        // começa com um inimigo a cada ~3,4 s e chega a ~1,6 s perto dos 300 pontos,
        // com um limite de inimigos vivos na tela (2 no início, até 4 no fim)
        int vivos = 0;
        for (Inimigo e : iniLeft) if (!e.morrendo) vivos++;
        for (Inimigo e : iniRight) if (!e.morrendo) vivos++;
        int limite = 2 + (int) (progresso() / 90f);
        if (vivos < limite && TimeUtils.nanoTime() - lastEnemyTime > 3400000000L - progresso() * 7200000L) {

            int r = MathUtils.random(2);
            switch (r) {
                case 1:
                    spawEnemyLeft();
                    break;
                case 2:
                    spawEnemyRight();
                    break;
            }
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
        font.dispose();
        stage.dispose();
        stagepts.dispose();
        backGroundTexture.dispose();
        pirataTexture.dispose();
        moedaSound.dispose();
        moedaTexture.dispose();
        enemyLeftTexture.dispose();
        enemyRightTexture.dispose();
        walkSheet.dispose();
        leftWalk.dispose();
        pirataLeftWalk.dispose();
        pirataRightWalk.dispose();
        finalTexture.dispose();
        vidaIconTexture.dispose();
        instrucoesTexture.dispose();
        gameoverTexture.dispose();
        pirataEsqParadoTexture.dispose();
        pirataDirParadoTexture.dispose();
        pirataAtaqueLTexture.dispose();
        pirataAtaqueRTexture.dispose();
        espadaTexture.dispose();
        for (Texture t : inimigo3Tex) t.dispose();
    }

    /** Velocidade em px/s: sobe de 65 até ~95 conforme os pontos; o forte é 25% mais rápido. */
    private float velocidade(Inimigo e) {
        float v = 65 + progresso() * 0.12f;
        return e.forte ? v * 1.25f : v;
    }

    private Inimigo novoInimigo() {
        Inimigo e = new Inimigo();
        if (game.pontos >= 80 && MathUtils.random() < Math.min(0.4f, 0.15f + (game.pontos - 80) * 0.004f)) {
            e.forte = true;
            e.vida = 2;
        }
        return e;
    }

    public void spawEnemyLeft(){
        Inimigo enemy = novoInimigo();
        enemy.x = 0;
        enemy.y = 250;
        enemy.width = 120;
        enemy.height = 160;
        iniLeft.add(enemy);
        lastEnemyTime = TimeUtils.nanoTime();
    }

    public void spawEnemyRight(){
        Inimigo enemy = novoInimigo();
        enemy.x = 800;
        enemy.y = 250;
        enemy.width = 120;
        enemy.height = 160;
        iniRight.add(enemy);
        lastEnemyTime = TimeUtils.nanoTime();
    }

}
