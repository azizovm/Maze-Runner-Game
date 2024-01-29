package de.tum.cit.ase.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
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
    private MapScreen mapScreen;
    private WinningScreen winningScreen;
    private LosingScreen losingScreen;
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

        goToMenu();
    }

    /**
     * Called when going to the menu
     */
    public void goToMenu() {
        this.setScreen(new MenuScreen(this));
        if (gameScreen != null) {
            gameScreen.dispose();
            gameScreen = null;
        }
    }

    /**
     * Called when going to the map chooser
     */
    public void goToMap() {
        this.mapScreen = new MapScreen(this); // Initialisieren Sie mapScreen
        this.setScreen(mapScreen);
        if (menuScreen != null) {
            menuScreen.dispose();
            menuScreen = null;
        }
    }

    /**
     * Called when going into a game, also creates all enemies
     * @param mazeMap
     * @param mazeMap2
     */
    public void goToGame(TextureRegion[][] mazeMap, TextureRegion[][] mazeMap2) {
        Enemy[][] enemies = new Enemy[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                if (MazeLoader.getMazeMapType()[r][c] == 5) {
                    enemies[r][c] = new Enemy(c*60, r * 60, 60, 60, MenuScreen.enemySpeed);
                }
            }
        }
        this.setScreen(new GameScreen(this, mazeMap, mazeMap2, new Player(this, 0, 0, 55, 110, MenuScreen.playerHealth, 3, 60, 100, 20), enemies)); // Set the current screen to GameScreen
        if (menuScreen != null) {
            menuScreen.dispose(); // Dispose the menu screen if it exists
            menuScreen = null;
        }
        if (mapScreen != null) {
            mapScreen.dispose(); // Dispose the menu screen if it exists
            mapScreen = null;
        }
        if (mapScreen != null) {
            mapScreen.dispose();
            mapScreen = null;
        }
        if (winningScreen != null) {
            winningScreen.dispose(); // Dispose the menu screen if it exists
            winningScreen = null;
        }
        if (losingScreen != null) {
            losingScreen.dispose(); // Dispose the menu screen if it exists
            losingScreen = null;
        }
    }

    /**
     * Called when losing the game
     */
    public void goToLosingScreen() {
        this.setScreen(new LosingScreen(this));
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the game screen if it exists
            gameScreen = null;
        }
    }

    /**
     * Called when winning the game
     */
    public void goToWinningScreen() {

        this.setScreen(new WinningScreen(this));
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the game screen if it exists
            gameScreen = null;
        }
    }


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
