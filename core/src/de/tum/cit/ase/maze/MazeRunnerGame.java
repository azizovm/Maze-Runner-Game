package de.tum.cit.ase.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;
import games.spooky.gdx.nativefilechooser.NativeFileChooserCallback;
import games.spooky.gdx.nativefilechooser.NativeFileChooserConfiguration;


/**
 * The MazeRunnerGame class represents the core of the Maze Runner game.
 * It manages the screens and global resources like SpriteBatch and Skin.
 */
public class MazeRunnerGame extends Game {
    // Screens
    private MenuScreen menuScreen;
    private GameScreen gameScreen;
    private Player player;
    private int lastX;
    private int lastY;
    public boolean esc = false;

    public boolean isEsc() {
        return esc;
    }

    public void setEsc(boolean esc) {
        this.esc = esc;
    }

    private Musics musics;

    // Sprite Batch for rendering
    private static SpriteBatch spriteBatch;

    // UI Skin
    private Skin skin;
    private NativeFileChooser fileChooser;


    /**
     * Constructor for MazeRunnerGame.
     *
     * @param fileChooser The file chooser for the game, typically used in desktop environment.
     */
    public MazeRunnerGame(NativeFileChooser fileChooser) {
        super();
        this.fileChooser = fileChooser;
        this.musics = new Musics();
    }

    public void showFileChooser() {
        NativeFileChooserConfiguration conf = new NativeFileChooserConfiguration();
        conf.directory = Gdx.files.internal("");
        fileChooser.chooseFile(conf, new NativeFileChooserCallback() {
            @Override
            public void onFileChosen(FileHandle file) {
                MazeLoader.loadMap(file.path());
                goToGame(MazeLoader.getMazeMap(), MazeLoader.getMazeMap2());
            }

            @Override
            public void onCancellation() {

            }

            @Override
            public void onError(Exception exception) {

            }
        });
    }

    /**
     * Called when the game is created. Initializes the SpriteBatch and Skin.
     */
    @Override
    public void create() {
        spriteBatch = new SpriteBatch(); // Create SpriteBatch
        skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json")); // Load UI skin
        musics.loadMusic();
        musics.getBackgroundMusic().play();
        // Load character animation

        // Play some background music
        // Background sound

        /*
        Music backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("C:\\Users\\meziz\\IdeaProjects\\fophn2324infun2324projectworkx-thelast\\assets\\Musics\\background.mp3"));
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.04f);
        backgroundMusic.play();
*/
        goToMenu(); // Navigate to the menu screen
    }

    /**
     * Switches to the menu screen.
     */
    public void goToMenu() {
        this.setScreen(new MenuScreen(this)); // Set the current screen to MenuScreen
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the game screen if it exists
            gameScreen = null;
        }
    }


    public void goToGame(TextureRegion[][] mazeMap, TextureRegion[][] mazeMap2) {

        Enemy[][] enemies = new Enemy[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                if (MazeLoader.getMazeMapType()[r][c] == 5) {
                    enemies[r][c] = new Enemy(c*60, r * 60, 60, 60, MenuScreen.enemySpeed, mazeMap);
                }
            }
        }


        this.setScreen(new GameScreen(this, mazeMap, mazeMap2, new Player(this, 0, 0, 55, 110, MenuScreen.playerHealth, 3, 60, 100, 20), enemies)); // Set the current screen to GameScreen
        if (menuScreen != null) {
            menuScreen.dispose(); // Dispose the menu screen if it exists
            menuScreen = null;
        }
    }


    public void goToLosingScreen() {
        this.setScreen(new LosingScreen(this));
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the game screen if it exists
            gameScreen = null;
        }
    }

    public void goToWinningScreen() {

        this.setScreen(new WinningScreen(this));
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the game screen if it exists
            gameScreen = null;
        }
    }
    /*public void returnToGame(){
        if (gameScreen != null){
            new
            gameScreen = null;
        }
        this.setScreen(GameScreen.pausedScreen);
    }
*/
    /**
     * Cleans up resources when the game is disposed.
     */
    @Override
    public void dispose() {
        getScreen().hide(); // Hide the current screen
        getScreen().dispose(); // Dispose the current screen
        spriteBatch.dispose(); // Dispose the spriteBatch
        skin.dispose(); // Dispose the skin
    }

    // Getter methods
    public Skin getSkin() {
        return skin;
    }


    public static SpriteBatch getSpriteBatch() {
        return spriteBatch;
    }

    public Musics getMusics() {
        return musics;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public int getLastX() {
        return lastX;
    }

    public void setLastX(int lastX) {
        this.lastX = lastX;
    }

    public int getLastY() {
        return lastY;
    }

    public void setLastY(int lastY) {
        this.lastY = lastY;
    }
}
