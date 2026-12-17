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
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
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


public class Fase1  implements Screen {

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
    private Texture gameOverTexture;
    private Texture moedaTexture;
    private Texture vidaTexture;
    private Texture instrucoesTexture;
    private BitmapFont font;

    //Objetos
    private Rectangle barco;
    private Rectangle vidaObject;
    private Array<Pedra> pedrasArray;

    //Variaveis
    private long lastPedraTime;
    private int vida;
    private Label label;
    public boolean gameOver = false;
    private Label labelV;
    private Label labelPt;
    private Label labelMpts;
    private Label labelPontucao;
    private float timeMoeda;
    private float timeSound;
    public int cont = 1;
    private int highScore;
    private boolean instruction;
    private int cont2;

    //Musica
    Sound sound = Gdx.audio.newSound(Gdx.files.internal("SoundTrack-Level2.wav"));
    Sound gameoverSound = Gdx.audio.newSound(Gdx.files.internal("gameOverSond.wav"));
    Sound colisaoSound = Gdx.audio.newSound(Gdx.files.internal("colisao.wav"));
    //Constutor da janela
    public Fase1(PlayGame game){
        this.game = game;

        //Global
        camera = new OrthographicCamera();
        camera.setToOrtho(false,WIDTH, HEIGHT);
        gamePort = new FitViewport(WIDTH, HEIGHT, camera);
        pausa = new com.game.classes.PauseMenu(game, camera);
        stage = new Stage(new ScreenViewport());
        stagepts = new Stage(new ScreenViewport());

        timeMoeda = 0;
        timeSound = 0;

        //Carrega texturas
        backGroundTexture = new Texture("mar2.png");
        pedraTexture = new Texture("pedra.png");
        pedra1Texture = new Texture("Pedra1.png");
        pedra2Texture = new Texture("Pedra2.png");
        barcoTexture = new Texture("barcoCima.png");
        gameOverTexture = new Texture("gameover.png");
        moedaTexture = new Texture("moeda.png");
        vidaTexture = new Texture ("vida.png");
        instrucoesTexture = new Texture("instrucoesFase1.png");

        vida = 3;

        highScore = readHighScore();

        //Cria o barco

        barco = new Rectangle();
        barco.x = WIDTH/2-64/2;
        barco.y = 20;
        barco.width = 100;
        barco.height = 130;

        //Criação das pedras

        pedrasArray = new Array<Pedra>();
        spawPedra();

        //Label

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        font = new BitmapFont(Gdx.files.internal("fonte.fnt"));
        labelStyle.font = font;
        labelStyle.fontColor = Color.RED;

        labelPt = new Label(""+game.pontos, labelStyle);
        labelPt.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth()/12);
        labelPt.setPosition(560,435);
        stage.addActor(labelPt);

        label = new Label("Pontos",labelStyle);
        label.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth()/12);
        label.setPosition(450,435);
        stage.addActor(label);

        labelV = new Label(""+vida,labelStyle);
        labelV.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth()/12);
        labelV.setPosition(90,428);
        stage.addActor(labelV);



        labelMpts = new Label("High-Score "+ highScore,labelStyle);

        labelMpts.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth()/12);
        labelMpts.setPosition(210,150);
        stagepts.addActor(labelMpts);

        labelPontucao = new Label("Score "+ game.pontos,labelStyle);
        labelPontucao.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth()/12);
        labelPontucao.setPosition(210,200);
        stagepts.addActor(labelPontucao);


        //toca a musica

        //sound.play(1.0f);

        cont2=1;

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
                lastPedraTime += d;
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

            if(cont2 ==1 && instruction){
                pausa.setMusica(sound, sound.play(Config.audiomusica));
                cont2++;
            }

            camera.update();

        if(!instruction){
            game.batch.begin();
            game.batch.draw(instrucoesTexture,0,0);
            game.batch.end();

            if(Gdx.input.isKeyPressed(Input.Keys.ENTER)){
                instruction = true;
            }
        }

        if(Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)){
            game.pontos +=40;
        }



            if(vida>0 && instruction) {
                if(game.pontos > 50){
                    sound.stop();
                    game.setScreen(new Fase2(game));
                }


                game.batch.begin();
                game.batch.draw(backGroundTexture, 0, 0);
                game.batch.draw(vidaTexture, 50, 430);
                game.batch.draw(barcoTexture, barco.x, barco.y);
                game.batch.end();

                // gera moedas
                /*timeMoeda += delta;
                if(timeMoeda >2){
                    spawMoeda();
                    timeMoeda = 0;
                }*/


                //movimentação
                if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
                    barco.x -= 200 * Gdx.graphics.getDeltaTime();

                }
                if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
                    barco.x += 200 * Gdx.graphics.getDeltaTime();
                }
                if (Gdx.input.isKeyPressed(Input.Keys.UP)){
                    barco.y += 200 * Gdx.graphics.getDeltaTime();
                }
                if (Gdx.input.isKeyPressed(Input.Keys.DOWN)){
                    barco.y -= 200 * Gdx.graphics.getDeltaTime();
                }

                //limitação de tela
                if (barco.x < 0) barco.x = 0;
                if (barco.x > 800 - 64) barco.x = 800 - 64;
                if(barco.y < 0) barco.y = 0;
                if(barco.y > 330) {
                    barco.y = 396-64;
                }

                //gera as pedras
                if (TimeUtils.nanoTime() - lastPedraTime > Math.max(800000000L, 1200000000L - Math.min(game.pontos, 50) * 8000000L)) {
                    spawPedra();
                    spawPedra();
                }

                // movimentação das pedras
                float velPedra = 200 + Math.min(game.pontos, 50) * 2;
                for (Iterator<Pedra> iter = pedrasArray.iterator(); iter.hasNext(); ) {
                    Pedra pedra = iter.next();
                    pedra.y -= velPedra * Gdx.graphics.getDeltaTime();
                    //remover a pedra quando ela sair da tela
                    if (pedra.y + 64 < 0) {
                        iter.remove();
                        // incrementar pontuação
                        game.pontos++;
                        // label1.setText("Pontos " + pontos);
                    }
                    //colisão
                    if (pedra.overlaps(barco)) {
                        colisaoSound.play(0.5f * Config.audioFx);
                        vida -= 1;
                        labelV.setText(""+vida);
                        iter.remove();
                    }
                }
                //renderização das pedras
                game.batch.begin();
                game.batch.draw(barcoTexture, barco.x, barco.y);
                //teste
                game.batch.end();
                for (Pedra pedra : pedrasArray) {
                    //teste
                    game.batch.begin();
                    game.batch.draw(pedra.textura == 1 ? pedra1Texture : (pedra.textura == 2 ? pedra2Texture : pedraTexture), pedra.x, pedra.y);
                    //teste
                    game.batch.end();
                }

            }


            if(vida<=0){
                labelPontucao.setText("Score "+game.pontos);
                if (game.pontos > highScore){
                    labelMpts.setText("High-Score "+ game.pontos);
                    saveHighScore(game.pontos);
                    highScore = game.pontos;
                }

                if(cont == 1){
                    gameoverSound.play(Config.audioFx);
                    cont ++;
                }

                game.batch.begin();
                game.batch.draw(gameOverTexture,0,0);
                game.batch.end();
                stagepts.act(delta);
                stagepts.draw();

                sound.stop();

                if (Gdx.input.isKeyPressed(Input.Keys.ENTER)){

                    game.setScreen(new MenuScreen(game));

                }


            }

        labelPt.setText(""+game.pontos);

        if(vida>0 && instruction){
            stage.act(delta);
            stage.draw();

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
        pedraTexture.dispose();
        pedra1Texture.dispose();
        pedra2Texture.dispose();
        backGroundTexture.dispose();
        barcoTexture.dispose();
        gameOverTexture.dispose();
        moedaTexture.dispose();
        vidaTexture.dispose();
        instrucoesTexture.dispose();
        font.dispose();
        stage.dispose();
        stagepts.dispose();
    }

    /** Pedra com o tipo de imagem sorteado (0 = pedra.png, 1 = Pedra1.png, 2 = Pedra2.png). */
    private static class Pedra extends Rectangle {
        int textura;
    }

    private void spawPedra(){
        Pedra pedra = new Pedra();
        pedra.textura = MathUtils.random(2);
        pedra.x = MathUtils.random(0,800-64);
        pedra.y = 480;
        pedra.width = 50;
        pedra.height = 50;
        pedrasArray.add(pedra);
        lastPedraTime = TimeUtils.nanoTime();
    }

    private void spawMoeda(){
        Rectangle moeda = new Rectangle();
        moeda.x = MathUtils.random(0,800-64);
        moeda.y = MathUtils.random(0,480-64);
        moeda.width = 64;
        moeda.height = 64;
        game.batch.begin();
        game.batch.draw(moedaTexture,moeda.x,moeda.y);
        game.batch.end();
    }

}
