package com.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.game.PlayGame;
import com.game.classes.Config;

import static com.game.PlayGame.*;

public class MenuScreen implements Screen {
    private Stage stage;
    private OrthographicCamera camera;
    private PlayGame game;
    private Viewport gamePort;

    private Texture imagemFundo;

    private Texture bauIniciarFechado;
    private Texture bauIniciarAberto;
    private Texture bauConfiguracoesFechado;
    private Texture bauConfiguracoesAberto;
    private Texture bauSairFechado;
    private Texture bauSairAberto;

    private Rectangle bauIniciarRect;
    private Rectangle bauConfiguracoesRect;
    private Rectangle bauSairRect;
    private Rectangle acao;

    Sound sound;

    private boolean saiDaTela = false;

    public MenuScreen(PlayGame game){

        stage = new Stage(new ScreenViewport());
        this.game = game;

        camera = new OrthographicCamera();
        camera.setToOrtho(false,WIDTH,HEIGHT);
        gamePort = new FitViewport(WIDTH, HEIGHT,camera);



        imagemFundo = new Texture(Gdx.files.internal("ImagemFundo.png"));

        bauIniciarRect = new Rectangle();
        bauIniciarRect.x = 150;
        bauIniciarRect.y = 100;
        bauIniciarRect.width = 128;
        bauIniciarRect.height = 128;

        bauConfiguracoesRect = new Rectangle();
        bauConfiguracoesRect.x = 340;
        bauConfiguracoesRect.y = 100;
        bauConfiguracoesRect.width = 128;
        bauConfiguracoesRect.height = 128;

        bauSairRect = new Rectangle();
        bauSairRect.x = 530;
        bauSairRect.y = 100;
        bauSairRect.width = 128;
        bauSairRect.height = 128;

        acao = new Rectangle();
        acao.width = 1;
        acao.height = 1;

        bauIniciarFechado = new Texture(Gdx.files.internal("BauFechado.png"));
        bauIniciarAberto = new Texture(Gdx.files.internal("BauIniciarAberto-legivel.png"));

        bauConfiguracoesFechado = new Texture(Gdx.files.internal("BauFechado.png"));
        bauConfiguracoesAberto = new Texture(Gdx.files.internal("BauConfiguracoesAberto-legivel.png"));

        bauSairFechado = new Texture(Gdx.files.internal("BauFechado.png"));
        bauSairAberto = new Texture(Gdx.files.internal("BauSairAberto-legivel.png"));

        if(sound == null){
             sound = Gdx.audio.newSound(Gdx.files.internal("SoundTrack_level1.wav"));
        }

        sound.play(Config.audiomusica);



    }

    @Override
    public void show() {

    }

    @Override
    public void render(float v) {
        Gdx.gl.glClearColor(0,0,0.2f,1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        game.batch.setProjectionMatrix(camera.combined);

        camera.update();

        if (! saiDaTela) {
            // desenha fundo
            game.batch.begin();
            game.batch.draw(imagemFundo, 0, 0);
            game.batch.end();

            //desenha baus
            game.batch.begin();
            game.batch.draw(bauIniciarFechado, bauIniciarRect.x, bauIniciarRect.y);
            game.batch.draw(bauConfiguracoesFechado, bauConfiguracoesRect.x, bauConfiguracoesRect.y);
            game.batch.draw(bauSairFechado, bauSairRect.x, bauSairRect.y);
            game.batch.end();

            acao.setPosition(Gdx.input.getX(),Gdx.input.getY() - 170);

            if (acao.overlaps(bauIniciarRect)){

                game.batch.begin();
                game.batch.draw(bauIniciarAberto, bauIniciarRect.x, bauIniciarRect.y);
                game.batch.end();
            }

            if (acao.overlaps(bauConfiguracoesRect)) {
                game.batch.begin();
                game.batch.draw(bauConfiguracoesAberto, bauConfiguracoesRect.x, bauConfiguracoesRect.y);
                game.batch.end();
            }

            if (acao.overlaps(bauSairRect)) {
                game.batch.begin();
                game.batch.draw(bauSairAberto, bauSairRect.x, bauSairRect.y);
                game.batch.end();
            }

            if (acao.overlaps(bauIniciarRect) && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)){
                iniciaJogo();
            }

            if (acao.overlaps(bauConfiguracoesRect) && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)){
                iniciaConfig();
            }

            if (acao.overlaps(bauSairRect) && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)){
                sair();
            }
        }




    }

    public void iniciaJogo(){
        sound.pause();
        PlayGame.pontos = 0;
        game.setScreen(new Fase1(game));
    }

    public void iniciaConfig(){
        sound.pause();
        game.setScreen(new MenuConfigScreen(game));
    }

    public void sair(){
        System.exit(-1);
    }

    @Override
    public void resize(int i, int i1) {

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
        sound.stop();
        sound.dispose();
        imagemFundo.dispose();
        bauIniciarFechado.dispose();
        bauIniciarAberto.dispose();
        bauConfiguracoesFechado.dispose();
        bauConfiguracoesAberto.dispose();
        bauSairFechado.dispose();
        bauSairAberto.dispose();
        stage.dispose();
    }
}
