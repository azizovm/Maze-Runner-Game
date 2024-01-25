package de.tum.cit.ase.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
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

    private boolean spawn;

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
        this.spawn = true;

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

        camera.position.x = player.getPlayerX();
        camera.position.y = player.getPlayerY();

        ScreenUtils.clear(0, 0, 0, 1); // Clear the screen
        MazeRunnerGame.getSpriteBatch().setProjectionMatrix(camera.combined);
        camera.update(); // Update the camera

        // Move text in a circular path to have an example of a moving object
        sinusInput += delta;
        float textX = (float) (camera.position.x + Math.sin(sinusInput) * 100);
        float textY = (float) (camera.position.y + Math.cos(sinusInput) * 100);

        // Set up and begin drawing with the sprite batch
        camera.update();
        game.getSpriteBatch().setProjectionMatrix(camera.combined);
        game.getSpriteBatch().begin(); // Important to call this before drawing anything

        drawMazeElements();

        //Player
        game.getSpriteBatch().draw(
                player.getCharacterWalkingAnimation().getKeyFrame(sinusInput, true),
                player.getPlayerX(), player.getPlayerY(), player.getPlayerWidth(), player.getPlayerHeight()
        );

        //Player Health
        for (int i = 0; i < player.getPlayerHealth(); i++) {
            game.getSpriteBatch().draw(
                    player.getCharacterHealthAnimation().getKeyFrame(sinusInput, true),
                    player.getPlayerX() + i * 100 - 750, player.getPlayerY() + 300, 100, 100
            );
        }

        game.getSpriteBatch().end(); // Important to call this after drawing everything

        // Render the hitbox Player
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        if(player.isHitboxShowOn()){
            shapeRenderer.setColor(Color.RED);
        }else{
            shapeRenderer.setColor(Color.PURPLE);
        }
        shapeRenderer.rect(
                player.getPlayerX() + (float) player.getPlayerWidth() / 10, player.getPlayerY() + (float) player.getPlayerHeight() / 5, player.getPlayerWidth() - (float) player.getPlayerWidth() / 5, (float) player.getPlayerHeight() / 3
        );
        shapeRenderer.end();

        // Render the hitbox Wall
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        if(player.isHitboxShowOn()){
            shapeRenderer.setColor(Color.BLUE);
        }else{
            shapeRenderer.setColor(Color.PURPLE);
        }
        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                if (MazeLoader.getMazeMapType()[r][c] == 1) {
                    float rectX = c * 60;
                    float rectY = r * 60;
                    float rectWidth = 60;
                    float rectHeight = 60;
                    shapeRenderer.rect(rectX, rectY, rectWidth, rectHeight);

                    if (player.isMovingDown()) {
                        if (isPlayerTouchingHitbox(player.getPlayerX(), player.getPlayerY(), player.getPlayerWidth(), player.getPlayerHeight(), (int) rectX, (int) rectY, (int) rectWidth, (int) rectHeight)) {
                            player.setTouchingDownWall(true);
                        } else {
                            player.setTouchingDownWall(false);
                        }

                    }
                }
            }
        }
        shapeRenderer.end();

        // Render the hitbox Entry
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        if(player.isHitboxShowOn()){
            shapeRenderer.setColor(Color.YELLOW);
        }else{
            shapeRenderer.setColor(Color.PURPLE);
        }
        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                if (MazeLoader.getMazeMapType()[r][c] == 2) {
                    float rectX = c * 60;
                    float rectY = r * 60;
                    float rectWidth = 60;
                    float rectHeight = 60;
                    shapeRenderer.rect(rectX, rectY, rectWidth, rectHeight);
                    if (spawn) {
                        player.setPlayerX((int) rectX);
                        player.setPlayerY((int) rectY - 10);
                        spawn = false;
                    }
                }
            }
        }
        shapeRenderer.end();

        // Render the hitbox Exit
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        if(player.isHitboxShowOn()){
            shapeRenderer.setColor(Color.GREEN);
        }else{
            shapeRenderer.setColor(Color.PURPLE);
        }
        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                if (MazeLoader.getMazeMapType()[r][c] == 3) {
                    float rectX = c * 60;
                    float rectY = r * 60;
                    float rectWidth = 60;
                    float rectHeight = 60;
                    shapeRenderer.rect(rectX, rectY, rectWidth, rectHeight);

                }
            }
        }
        shapeRenderer.end();

        // Render the hitbox Trap
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        if(player.isHitboxShowOn()){
            shapeRenderer.setColor(Color.PINK);
        }else{
            shapeRenderer.setColor(Color.PURPLE);
        }
        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                if (MazeLoader.getMazeMapType()[r][c] == 4) {
                    float rectX = c * 60;
                    float rectY = r * 60;
                    float rectWidth = 60;
                    float rectHeight = 60;
                    shapeRenderer.rect(rectX, rectY, rectWidth, rectHeight);

                    if (isPlayerTouchingHitbox(player.getPlayerX(), player.getPlayerY(), player.getPlayerWidth(), player.getPlayerHeight(), (int) rectX, (int) rectY, (int) rectWidth, (int) rectHeight) && player.isCanTakeDamage()) {
                        player.setPlayerHealth(player.getPlayerHealth() - 1);
                        player.setCanTakeDamage(false);
                    }

                }
            }
        }
        shapeRenderer.end();

        // Render the hitbox Enemy
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        if(player.isHitboxShowOn()){
            shapeRenderer.setColor(Color.PURPLE);
        }else{
            shapeRenderer.setColor(Color.PURPLE);
        }
        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                if (MazeLoader.getMazeMapType()[r][c] == 5) {
                    float rectX = c * 60;
                    float rectY = r * 60;
                    float rectWidth = 60;
                    float rectHeight = 60;
                    shapeRenderer.rect(rectX, rectY, rectWidth, rectHeight);

                    if (isPlayerTouchingHitbox(player.getPlayerX(), player.getPlayerY(), player.getPlayerWidth(), player.getPlayerHeight(), (int) rectX, (int) rectY, (int) rectWidth, (int) rectHeight) && player.isCanTakeDamage()) {
                        player.setPlayerHealth(player.getPlayerHealth() - 1);
                        player.setCanTakeDamage(false);
                    }

                }
            }
        }
        shapeRenderer.end();
        // Render the hitbox Key
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        if(player.isHitboxShowOn()){
            shapeRenderer.setColor(Color.CYAN);
        }else{
            shapeRenderer.setColor(Color.PURPLE);
        }
        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                if (MazeLoader.getMazeMapType()[r][c] == 6) {
                    float rectX = c * 60;
                    float rectY = r * 60;
                    float rectWidth = 60;
                    float rectHeight = 60;
                    shapeRenderer.rect(rectX, rectY, rectWidth, rectHeight);
                }
            }
        }
        shapeRenderer.end();

        if(!player.isCanTakeDamage() && player.getDamageTimer() < 100){
            player.setDamageTimer(player.getDamageTimer()+1);
        }else{
            player.setCanTakeDamage(true);
            player.setDamageTimer(0);
        }

    }

    private void drawMazeElements() {
        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                game.getSpriteBatch().draw(mazeMap[r][c], c * 60, r * 60, 60, 60);
            }
        }
    }

    private boolean isPlayerTouchingHitbox(int pX, int pY, int pW, int pH, int wX, int wY, int wW, int wH) {
        return pX < wX + wW && pY < wY + wH && pX + pW > wX && pY + pH > wY;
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
