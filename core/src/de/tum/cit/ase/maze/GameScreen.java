package de.tum.cit.ase.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

import java.awt.*;

/**
 * The GameScreen class is responsible for rendering the gameplay screen.
 * It handles the game logic and rendering of the game elements.
 */
public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private final Player player;

    private ShapeRenderer shapeRenderer;

    private final OrthographicCamera camera;
    private TextureRegion[][] mazeMap;
    private final BitmapFont font;

    private float sinusInput = 0f;

    /**
     * Constructor for GameScreen. Sets up the camera and font.
     *
     * @param game The main game class, used to access global resources and methods.
     */
    public GameScreen(MazeRunnerGame game, TextureRegion[][] mazeMap, Player player) {
        this.game = game;
        this.mazeMap = mazeMap;
        this.player = player;

        shapeRenderer = new ShapeRenderer();

        // Create and configure the camera for the game view
        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 1.0f;

        // Get the font from the game's skin
        font = game.getSkin().getFont("font");

        player.loadCharacterAnimation();
    }


    // Screen interface methods with necessary functionality
    @Override
    public void render(float delta) {
        // Check for escape key press to go back to the menu
        player.handlerInput();
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToMenu();
        }

        ScreenUtils.clear(0, 0, 0, 1); // Clear the screen

        camera.update(); // Update the camera

        // Move text in a circular path to have an example of a moving object
        sinusInput += delta;
        float textX = (float) (camera.position.x + Math.sin(sinusInput) * 100);
        float textY = (float) (camera.position.y + Math.cos(sinusInput) * 100);

        // Set up and begin drawing with the sprite batch
        game.getSpriteBatch().setProjectionMatrix(camera.combined);

        game.getSpriteBatch().begin(); // Important to call this before drawing anything


        drawMazeElements();

        // Draw the character next to the text :) / We can reuse sinusInput here
        game.getSpriteBatch().draw(
                player.getCharacterWalkingAnimation().getKeyFrame(sinusInput, true),
                player.getPlayerX(), player.getPlayerY(), player.getPlayerWidth(), player.getPlayerHeight()
        );


        game.getSpriteBatch().end(); // Important to call this after drawing everything
        // Render the hitbox
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(
                player.getPlayerX() + (float) player.getPlayerWidth() /10, player.getPlayerY() + (float) player.getPlayerHeight() /5, player.getPlayerWidth() - (float) player.getPlayerWidth() /5, (float) player.getPlayerHeight() /2
        );
        shapeRenderer.end();
    }

    private void drawMazeElements() {
        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                game.getSpriteBatch().draw(mazeMap[r][c], c * 60, r * 60, 60, 60);
            }
        }
    }


    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void show() {

    }


    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
    }

    // Additional methods and logic can be added as needed for the game screen
}
