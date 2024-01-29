package de.tum.cit.ase.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Class for everything while in the game screen
 */
public class GameScreen implements Screen {

    //Other classes
    private final MazeRunnerGame game;
    private final Player player;
    private final Enemy[][] enemies;

    //Maze objects
    private final TextureRegion[][] mazeMap;
    private final TextureRegion[][] mazeMap2;

    //Graphic
    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;

    //Render time
    private float sinusInput;

    //New spawned in game
    private boolean spawn;

    //For pause
    private boolean paused;

    private final Stage stage;
    private final Batch batch;
    TextButton goToGameButton;
    TextButton continueGameButton;

    /**
     * Constructor to initialize all attributes
     * @param game
     * @param mazeMap
     * @param mazeMap2
     * @param player
     * @param enemies
     */
    public GameScreen(MazeRunnerGame game, TextureRegion[][] mazeMap, TextureRegion[][] mazeMap2, Player player, Enemy[][] enemies) {

        this.game = game;
        this.player = player;
        this.enemies = enemies;
        this.mazeMap = mazeMap;
        this.mazeMap2 = mazeMap2;

        shapeRenderer = new ShapeRenderer();

        // Create and configure the camera for the game view
        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 1.0f;

        //New spawned
        spawn = true;

        //Animations of player and enemy
        player.loadCharacterAnimation();
        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                if (MazeLoader.getMazeMapType()[r][c] == 5) {
                    enemies[r][c].loadEnemyAnimation();
                }
            }
        }

        paused = false;

        //Paused
        var camera = new OrthographicCamera();
        camera.zoom = 1.0f;

        Viewport viewport = new ScreenViewport(camera);
        stage = new Stage(viewport, MazeRunnerGame.getSpriteBatch());
        batch = new SpriteBatch();

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // Create and adds buttons to go to the pause
        goToGameButton = new TextButton("Go to Menu", game.getSkin());
        table.add(goToGameButton).width(300).padBottom(20).row();

        continueGameButton = new TextButton("Continue Game", game.getSkin());
        table.add(continueGameButton).width(300).padBottom(20).row();
    }

    /**
     * Updates all positions and status and draws all objects
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {

        //Check for escape key press to go back to the menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
        }

        if (!paused) {
            //Player key handler
            player.handlerInput();

            //If player has no lives left
            if (player.getPlayerHealth() == 0) {
                game.getMusics().getBackgroundMusic().stop();
                game.getMusics().getLosingMusic().play();
                game.goToLosingScreen();
            }

            //Enemy movement
            for (int r = 0; r < mazeMap.length; r++) {
                for (int c = 0; c < mazeMap[0].length; c++) {
                    if (MazeLoader.getMazeMapType()[r][c] == 5) {
                        enemies[r][c].enemyMovement();
                    }
                }
            }

            //Camera centered on player
            camera.position.x = player.getPlayerX();
            camera.position.y = player.getPlayerY();
            //Camera update
            ScreenUtils.clear(0, 0, 0, 1);
            MazeRunnerGame.getSpriteBatch().setProjectionMatrix(camera.combined);
            camera.update();

            sinusInput += delta;

            //Start drawing
            MazeRunnerGame.getSpriteBatch().begin();

            //Draws maze
            drawMazeElements();

            //Draws player
            if (!player.isAttacksDuration()) {
                MazeRunnerGame.getSpriteBatch().draw(
                        player.getCharacterAnimation().getKeyFrame(sinusInput, true),
                        player.getPlayerX(), player.getPlayerY(), player.getPlayerWidth(), player.getPlayerHeight()
                );
            } else {
                MazeRunnerGame.getSpriteBatch().draw(
                        player.getCharacterAnimation().getKeyFrame(sinusInput, true),
                        player.getPlayerX() - (float) player.getPlayerWidth() / 2, player.getPlayerY(), player.getPlayerWidth() * 2, player.getPlayerHeight()
                );
            }

            //Draws player health
            for (int i = 0; i < player.getPlayerHealth(); i++) {
                MazeRunnerGame.getSpriteBatch().draw(
                        player.getCharacterHealthAnimation().getKeyFrame(sinusInput, true),
                        (camera.position.x - (float) Gdx.graphics.getWidth() / 2) + i * 100 + 10, (camera.position.y + (float) Gdx.graphics.getHeight() / 2) - 100, 100, 100
                );
            }

            //Draws player key-status
            if (player.isHasKey()) {
                MazeRunnerGame.getSpriteBatch().draw(player.getCharacterKeyStatusAnimation().getKeyFrame(sinusInput, true),
                        (camera.position.x - (float) Gdx.graphics.getWidth() / 2) + player.getPlayerHealth() * 100, (camera.position.y + (float) Gdx.graphics.getHeight() / 2) - 100, 100, 100);
            }

            //Draws enemies
            for (int r = 0; r < mazeMap.length; r++) {
                for (int c = 0; c < mazeMap[0].length; c++) {
                    if (MazeLoader.getMazeMapType()[r][c] == 5) {
                        if (enemies[r][c].isAlive()) {
                            MazeRunnerGame.getSpriteBatch().draw(
                                    enemies[r][c].getEnemyAnimation().getKeyFrame(sinusInput, true),
                                    enemies[r][c].getEnemyX(), enemies[r][c].getEnemyY(), enemies[r][c].getEnemyWidth(), enemies[r][c].getEnemyHeight()
                            );
                        }
                    }
                }
            }

            MazeRunnerGame.getSpriteBatch().end();

            //Render the hitbox Player
            if (player.isHitboxVisible()) {
                shapeRenderer.setColor(Color.RED);
                shapeRenderer.setProjectionMatrix(camera.combined);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                shapeRenderer.rect(
                        player.getPlayerX() + (float) player.getPlayerWidth() / 10, player.getPlayerY() + (float) player.getPlayerHeight() / 5, player.getPlayerWidth() - (float) player.getPlayerWidth() / 5, (float) player.getPlayerHeight() / 3
                );
                shapeRenderer.end();
            }

            //Render the hitbox Wall
            if (player.isHitboxVisible()) {
                shapeRenderer.setProjectionMatrix(camera.combined);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                shapeRenderer.setColor(Color.BLUE);
                for (int r = 0; r < mazeMap.length; r++) {
                    for (int c = 0; c < mazeMap[0].length; c++) {
                        if (MazeLoader.getMazeMapType()[r][c] == 1) {
                            float rectX = c * 60;
                            float rectY = r * 60;
                            float rectWidth = 60;
                            float rectHeight = 60;
                            shapeRenderer.rect(rectX, rectY, rectWidth, rectHeight);
                        }
                    }
                }
                shapeRenderer.end();
            }

            //Render the hitbox Entry
            if (player.isHitboxVisible()) {
                shapeRenderer.setProjectionMatrix(camera.combined);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                shapeRenderer.setColor(Color.YELLOW);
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
            } else {
                for (int r = 0; r < mazeMap.length; r++) {
                    for (int c = 0; c < mazeMap[0].length; c++) {
                        if (MazeLoader.getMazeMapType()[r][c] == 2) {
                            float rectX = c * 60;
                            float rectY = r * 60;
                            if (spawn) {
                                player.setPlayerX((int) rectX);
                                player.setPlayerY((int) rectY - 10);
                                spawn = false;
                            }
                        }
                    }
                }
            }

            //Render the hitbox Exit
            if (player.isHitboxVisible()) {
                shapeRenderer.setProjectionMatrix(camera.combined);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                shapeRenderer.setColor(Color.GREEN);
                for (int r = 0; r < mazeMap.length; r++) {
                    for (int c = 0; c < mazeMap[0].length; c++) {
                        if (MazeLoader.getMazeMapType()[r][c] == 3) {
                            float rectX = c * 60 + 10;
                            float rectY = r * 60 + 10;
                            float rectWidth = 40;
                            float rectHeight = 40;
                            shapeRenderer.rect(rectX, rectY, rectWidth, rectHeight);

                        }
                    }
                }
                shapeRenderer.end();
            }

            //Render the hitbox Trap
            if (player.isHitboxVisible()) {
                shapeRenderer.setProjectionMatrix(camera.combined);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                shapeRenderer.setColor(Color.PINK);
                for (int r = 0; r < mazeMap.length; r++) {
                    for (int c = 0; c < mazeMap[0].length; c++) {
                        if (MazeLoader.getMazeMapType()[r][c] == 4) {
                            float rectX = c * 60;
                            float rectY = r * 60;
                            float rectWidth = 60;
                            float rectHeight = 60;
                            shapeRenderer.rect(rectX, rectY, rectWidth, rectHeight);

                            if (isPlayerTouchingHitbox(player.getPlayerX() + player.getPlayerWidth() / 10, player.getPlayerY() + player.getPlayerHeight() / 5, player.getPlayerWidth() - player.getPlayerWidth() / 5, player.getPlayerHeight() / 3, (int) rectX, (int) rectY, (int) rectWidth, (int) rectHeight) && player.isCanTakeDamage()) {
                                player.setPlayerHealth(player.getPlayerHealth() - 1);
                                game.getMusics().getLostHealth().play();
                                player.setCanTakeDamage(false);
                            }


                        }
                    }
                }
                shapeRenderer.end();
            } else {
                for (int r = 0; r < mazeMap.length; r++) {
                    for (int c = 0; c < mazeMap[0].length; c++) {
                        if (MazeLoader.getMazeMapType()[r][c] == 4) {
                            float rectX = c * 60;
                            float rectY = r * 60;
                            float rectWidth = 60;
                            float rectHeight = 60;
                            if (isPlayerTouchingHitbox(player.getPlayerX() + player.getPlayerWidth() / 10, player.getPlayerY() + player.getPlayerHeight() / 5, player.getPlayerWidth() - player.getPlayerWidth() / 5, player.getPlayerHeight() / 3, (int) rectX, (int) rectY, (int) rectWidth, (int) rectHeight) && player.isCanTakeDamage()) {
                                player.setPlayerHealth(player.getPlayerHealth() - 1);
                                game.getMusics().getLostHealth().play();
                                player.setCanTakeDamage(false);
                            }

                        }
                    }
                }
            }

            //Render the hitbox Enemy
            if (player.isHitboxVisible()) {
                shapeRenderer.setProjectionMatrix(camera.combined);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                shapeRenderer.setColor(Color.PURPLE);
                for (int r = 0; r < mazeMap.length; r++) {
                    for (int c = 0; c < mazeMap[0].length; c++) {
                        if (MazeLoader.getMazeMapType()[r][c] == 5) {
                            if (enemies[r][c].isAlive()) {
                                float rectX = enemies[r][c].getEnemyX() + 10;
                                float rectY = enemies[r][c].getEnemyY() + 10;
                                float rectWidth = (float) enemies[r][c].getEnemyWidth() / 3 * 2;
                                float rectHeight = (float) enemies[r][c].getEnemyHeight() / 3 * 2;
                                shapeRenderer.rect(rectX, rectY, rectWidth, rectHeight);
                                if (isPlayerTouchingHitbox(player.getPlayerX() + player.getPlayerWidth() / 10, player.getPlayerY() + player.getPlayerHeight() / 5, player.getPlayerWidth() - player.getPlayerWidth() / 5, player.getPlayerHeight() / 3, (int) rectX, (int) rectY, (int) rectWidth, (int) rectHeight) && player.isCanTakeDamage()) {
                                    if (!player.isAttacksDuration()) {
                                        player.setPlayerHealth(player.getPlayerHealth() - 1);
                                        game.getMusics().getLostHealth().play();
                                        player.setCanTakeDamage(false);
                                    } else {
                                        enemies[r][c].setAlive(false);
                                    }
                                }
                            }

                        }
                    }
                }
                shapeRenderer.end();
            } else {
                for (int r = 0; r < mazeMap.length; r++) {
                    for (int c = 0; c < mazeMap[0].length; c++) {
                        if (MazeLoader.getMazeMapType()[r][c] == 5) {
                            if (enemies[r][c].isAlive()) {
                                float rectX = enemies[r][c].getEnemyX() + 10;
                                float rectY = enemies[r][c].getEnemyY() + 10;
                                float rectWidth = (float) enemies[r][c].getEnemyWidth() / 3 * 2;
                                float rectHeight = (float) enemies[r][c].getEnemyHeight() / 3 * 2;
                                if (isPlayerTouchingHitbox(player.getPlayerX() + player.getPlayerWidth() / 10, player.getPlayerY() + player.getPlayerHeight() / 5, player.getPlayerWidth() - player.getPlayerWidth() / 5, player.getPlayerHeight() / 3, (int) rectX, (int) rectY, (int) rectWidth, (int) rectHeight) && player.isCanTakeDamage()) {
                                    if (!player.isAttacksDuration()) {
                                        player.setPlayerHealth(player.getPlayerHealth() - 1);
                                        game.getMusics().getLostHealth().play();
                                        player.setCanTakeDamage(false);
                                    } else {
                                        enemies[r][c].setAlive(false);
                                    }
                                }
                            }

                        }
                    }
                }
            }

            //Render the hitbox Key
            if (!player.isHasKey()) {
                if (player.isHitboxVisible()) {
                    shapeRenderer.setProjectionMatrix(camera.combined);
                    shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                    shapeRenderer.setColor(Color.CYAN);
                    for (int r = 0; r < mazeMap.length; r++) {
                        for (int c = 0; c < mazeMap[0].length; c++) {
                            if (MazeLoader.getMazeMapType()[r][c] == 6) {
                                float rectX = c * 60 + 10;
                                float rectY = r * 60 + 10;
                                float rectWidth = 40;
                                float rectHeight = 40;
                                shapeRenderer.rect(rectX, rectY, rectWidth, rectHeight);
                                if (isPlayerTouchingHitbox(player.getPlayerX() + player.getPlayerWidth() / 10, player.getPlayerY() + player.getPlayerHeight() / 5, player.getPlayerWidth() - player.getPlayerWidth() / 5, player.getPlayerHeight() / 3, (int) rectX, (int) rectY, (int) rectWidth, (int) rectHeight) && player.isCanTakeDamage()) {
                                    player.setHasKey(true);
                                    game.getMusics().getKeyCollected().play();
                                }
                            }
                        }
                    }
                    shapeRenderer.end();
                } else {
                    for (int r = 0; r < mazeMap.length; r++) {
                        for (int c = 0; c < mazeMap[0].length; c++) {
                            if (MazeLoader.getMazeMapType()[r][c] == 6) {
                                float rectX = c * 60 + 10;
                                float rectY = r * 60 + 10;
                                float rectWidth = 40;
                                float rectHeight = 40;
                                if (isPlayerTouchingHitbox(player.getPlayerX() + player.getPlayerWidth() / 10, player.getPlayerY() + player.getPlayerHeight() / 5, player.getPlayerWidth() - player.getPlayerWidth() / 5, player.getPlayerHeight() / 3, (int) rectX, (int) rectY, (int) rectWidth, (int) rectHeight) && player.isCanTakeDamage()) {
                                    player.setHasKey(true);
                                    game.getMusics().getKeyCollected().play();
                                }
                            }
                        }
                    }
                }
            }

            //Damage cooldown
            if (!player.isCanTakeDamage() && player.getDamageTimer() < player.getDamageCooldown()) {
                player.setDamageTimer(player.getDamageTimer() + 1);
            } else {
                player.setCanTakeDamage(true);
                player.setDamageTimer(0);
            }

            //Attack cooldown
            if (player.isAttacks() && player.getAttackTimer() < player.getAttackCooldown()) {
                player.setAttackTimer(player.getAttackTimer() + 1);
            } else if (player.isAttacks() && player.getAttackTimer() == player.getAttackCooldown()) {
                player.setAttacks(true);
                player.setAttackTimer(0);
            }

            //AttackDuration
            if (player.isAttacksDuration() && player.getAttackDurationTimer() < player.getAttackDurationCooldown()) {
                player.setAttackDurationTimer(player.getAttackDurationTimer() + 1);
            } else if (player.isAttacksDuration() && player.getAttackDurationTimer() == player.getAttackDurationCooldown()) {
                player.setAttacksDuration(false);
                player.setAttackDurationTimer(0);
            }
            //Paused
        } else {

            goToGameButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    game.goToMenu();
                }
            });

            continueGameButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    paused = false;

                }
            });

            //Filter
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0, 0, 0, 0.02f);
            shapeRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            shapeRenderer.end();

            batch.setProjectionMatrix(stage.getCamera().combined);
            stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
            stage.draw();

            Gdx.gl.glDisable(GL20.GL_BLEND);

        }
    }

    /**
     * Draws all maze elements
     */
    private void drawMazeElements() {
        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                if (player.isHasKey() && MazeLoader.getMazeMapType()[r][c] == 6) {
                    MazeRunnerGame.getSpriteBatch().draw(mazeMap2[r][c], c * 60, r * 60, 60, 60);
                } else {
                    MazeRunnerGame.getSpriteBatch().draw(mazeMap2[r][c], c * 60, r * 60, 60, 60);
                    MazeRunnerGame.getSpriteBatch().draw(mazeMap[r][c], c * 60, r * 60, 60, 60);
                }
            }
        }
    }

    /**
     * Checks if two hitboxes are touching
     * @param pX
     * @param pY
     * @param pW
     * @param pH
     * @param wX
     * @param wY
     * @param wW
     * @param wH
     * @return
     */
    public static boolean isPlayerTouchingHitbox(int pX, int pY, int pW, int pH, int wX, int wY, int wW, int wH) {
        return pX < wX + wW && pY < wY + wH && pX + pW > wX && pY + pH > wY;
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
