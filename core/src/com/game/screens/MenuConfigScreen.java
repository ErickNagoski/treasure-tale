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
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.game.PlayGame;
import com.game.classes.Config;

import static com.game.PlayGame.HEIGHT;
import static com.game.PlayGame.WIDTH;


public class MenuConfigScreen implements Screen {

    private Stage stage;
    private OrthographicCamera camera;
    private PlayGame game;
    private Viewport gamePort;

    private Texture imagemFundo;
    private BitmapFont fonteValor;
    private GlyphLayout layout = new GlyphLayout();
    private boolean saiDaTela = false;

    private Texture botaoMaisMusica;
    private Texture botaoMenosMusica;
    private Texture botaoMaisFx;
    private Texture botaoMenosFx;

    private Rectangle botaoMaisMusicaR;
    private Rectangle botaoMenosMusicaR;
    private Rectangle botaoMaisFxR;
    private Rectangle botaoMenosFxR;

    private Rectangle acao;
    private Rectangle botaoVoltarR;   // o X vermelho desenhado no canto da imagem de fundo

    //Pre-escuta dos volumes: musica em loop (ajusta ao vivo) e um efeito de exemplo
    private Sound musica;
    private long musicaId;
    private Sound efeito;


    public MenuConfigScreen(PlayGame game){
        stage = new Stage(new ScreenViewport());
        this.game = game;

        camera = new OrthographicCamera();
        camera.setToOrtho(false,WIDTH,HEIGHT);
        gamePort = new FitViewport(WIDTH, HEIGHT,camera);

        imagemFundo = new Texture(Gdx.files.internal("ImagemFundoConfig.png"));
        fonteValor = new BitmapFont(Gdx.files.internal("fonte.fnt"));
        fonteValor.getData().setScale(0.6f);
        fonteValor.setColor(1f, 0.9f, 0f, 1f);

        botaoMaisMusicaR = new Rectangle();
        botaoMaisMusicaR.setPosition(520,195);
        botaoMaisMusicaR.setSize(16,16);

        botaoMenosMusicaR = new Rectangle();
        botaoMenosMusicaR.setPosition(420,195);
        botaoMenosMusicaR.setSize(16,16);

        botaoMaisFxR = new Rectangle();
        botaoMaisFxR.setPosition(520,85);
        botaoMaisFxR.setSize(16,16);

        botaoMenosFxR = new Rectangle();
        botaoMenosFxR.setPosition(420,85);
        botaoMenosFxR.setSize(16,16);

        botaoMaisMusica = new Texture(Gdx.files.internal("maisV.png"));
        botaoMenosMusica = new Texture(Gdx.files.internal("menosV.png"));
        botaoMaisFx = new Texture(Gdx.files.internal("maisV.png"));
        botaoMenosFx = new Texture(Gdx.files.internal("menosV.png"));

        acao = new Rectangle();
        acao.width = 1;
        acao.height = 1;

        botaoVoltarR = new Rectangle();
        botaoVoltarR.setPosition(685, 30);
        botaoVoltarR.setSize(85, 75);

        musica = Gdx.audio.newSound(Gdx.files.internal("SoundTrack_level1.wav"));
        musicaId = musica.loop(Config.audiomusica);
        efeito = Gdx.audio.newSound(Gdx.files.internal("colisao.wav"));

        //botaoMaisMusica.getBoundingRectangle()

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

        if (!saiDaTela){

            //desenha fundo
            game.batch.begin();
            game.batch.draw(imagemFundo,0,0);

            game.batch.draw(botaoMaisMusica, botaoMaisMusicaR.x,botaoMaisMusicaR.y);
            game.batch.draw(botaoMenosMusica, botaoMenosMusicaR.x,botaoMenosMusicaR.y);
            game.batch.draw(botaoMaisFx, botaoMaisFxR.x,botaoMaisFxR.y);
            game.batch.draw(botaoMenosFx, botaoMenosFxR.x,botaoMenosFxR.y);
            // valor atual (em %) entre os botoes - e +
            desenhaValor(Config.audiomusica, botaoMenosMusicaR.y);
            desenhaValor(Config.audioFx, botaoMenosFxR.y);
            game.batch.end();

            // converte o mouse (pixels da janela, y para baixo) para coordenadas do jogo
            Vector3 mouse = camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
            acao.setPosition(mouse.x, mouse.y);

            if (Gdx.input.isKeyPressed(Input.Keys.ESCAPE)){

                game.setScreen(new MenuScreen(game));
            }

            if (acao.overlaps(botaoVoltarR) && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)){
                game.setScreen(new MenuScreen(game));
            }

            if (acao.overlaps(botaoMaisMusicaR) && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)){
                Config.audiomusica = MathUtils.clamp(Config.audiomusica + 0.1f, 0f, 1f);
                musica.setVolume(musicaId, Config.audiomusica);
                Config.salva();
                System.out.println(Config.audiomusica);
            }

            if (acao.overlaps(botaoMenosMusicaR) && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)){
                Config.audiomusica = MathUtils.clamp(Config.audiomusica - 0.1f, 0f, 1f);
                musica.setVolume(musicaId, Config.audiomusica);
                Config.salva();
                System.out.println(Config.audiomusica);
            }

            if (acao.overlaps(botaoMaisFxR) && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)){
                Config.audioFx = MathUtils.clamp(Config.audioFx + 0.1f, 0f, 1f);
                efeito.play(0.5f * Config.audioFx);
                Config.salva();
                System.out.println(Config.audioFx);
            }

            if (acao.overlaps(botaoMenosFxR) && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)){
                Config.audioFx = MathUtils.clamp(Config.audioFx - 0.1f, 0f, 1f);
                efeito.play(0.5f * Config.audioFx);
                Config.salva();
                System.out.println(Config.audioFx);
            }

            //if (botaoMaisMusica.getBoundingRectangle()){

            //}
        }
    }

    /** Escreve o volume em porcentagem, centralizado entre os botoes - e +. */
    private void desenhaValor(float volume, float yBotao) {
        String texto = Math.round(volume * 100) + "%";
        layout.setText(fonteValor, texto);
        float centro = (420 + 16 + 520) / 2f;
        fonteValor.draw(game.batch, texto, centro - layout.width / 2, yBotao + 8 + layout.height / 2);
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
        musica.stop();
        musica.dispose();
        efeito.dispose();
        imagemFundo.dispose();
        fonteValor.dispose();
        botaoMaisMusica.dispose();
        botaoMenosMusica.dispose();
        botaoMaisFx.dispose();
        botaoMenosFx.dispose();
        stage.dispose();
    }
}
