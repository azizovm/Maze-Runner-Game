package de.tum.cit.ase.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class MapScreen implements Screen {
    private final Stage stage;
    private Texture bgImage;
    private Batch batch;
    private MazeRunnerGame game;
    private TextureRegion[][] mazeMap;

    /**
     * Constructor for MenuScreen. Sets up the camera, viewport, stage, and UI elements.
     *
     * @param game The main game class, used to access global resources and methods.
     */
    public MapScreen(MazeRunnerGame game) {
        var camera = new OrthographicCamera();
        camera.zoom = 1.0f; // Set camera zoom for a closer view
        this.game = game;
        batch = new SpriteBatch();
        bgImage = new Texture("C:\\Users\\meziz\\IdeaProjects\\fophn2324infun2324projectworkx-thelast\\assets\\6f9d664486ad30e498dd8b0adba500f3.png");        bgImage = new Texture(Gdx.files.internal("6f9d664486ad30e498dd8b0adba500f3.png"));
        Viewport viewport = new ScreenViewport(camera); // Create a viewport with the camera
        stage = new Stage(viewport, game.getSpriteBatch()); // Create a stage for UI elements
        Table table = new Table(); // Create a table for layout
        table.setFillParent(true); // Make the table fill the stage
        stage.addActor(table); // Add the table to the stage

        // Add a label as a title
        table.add(new Label("Choose The Map", game.getSkin(), "title")).padBottom(80).row();

        // Create and add a button to go to the game screen
        TextButton map1Button = new TextButton("Map 1", game.getSkin());
        table.add(map1Button).width(300).padBottom(20).row();

        map1Button.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                MazeLoader.loadMazeData(1);
                mazeMap = MazeLoader.getMazeMap();
                game.goToGame(mazeMap);
            }
        });

        TextButton map2Button = new TextButton("Map 2", game.getSkin());
        table.add(map2Button).width(300).padBottom(20).row();

        map2Button.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                MazeLoader.loadMazeData(2);
                mazeMap = MazeLoader.getMazeMap();
                game.goToGame(mazeMap);
            }
        });

        TextButton map3Button = new TextButton("Map 3", game.getSkin());
        table.add(map3Button).width(300).padBottom(20).row();

        map3Button.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                MazeLoader.loadMazeData(3);
                mazeMap = MazeLoader.getMazeMap();
                game.goToGame(mazeMap);
            }
        });

        TextButton map4Button = new TextButton("Map 4", game.getSkin());
        table.add(map4Button).width(300).padBottom(20).row();

        map4Button.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                MazeLoader.loadMazeData(4);
                mazeMap = MazeLoader.getMazeMap();
                game.goToGame(mazeMap);
            }
        });

        TextButton map5Button = new TextButton("Map 5", game.getSkin());
        table.add(map5Button).width(300).padBottom(20).row();

        map5Button.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                MazeLoader.loadMazeData(5);
                mazeMap = MazeLoader.getMazeMap();
                game.goToGame(mazeMap);
            }
        });

        TextButton loadMapButton = new TextButton("Load Your Map", game.getSkin());
        table.add(loadMapButton).width(300).padBottom(20).row();

        loadMapButton.addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.showFileChooser();
            }
        });

        TextButton returnButton = new TextButton("Return", game.getSkin());
        table.add(returnButton).width(300).padBottom(20).row();

        returnButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
    }

    public TextureRegion[][] getMazeMap() {
        return mazeMap;
    }


        @Override
        public void render(float delta){
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); // Clear the screen
            stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f)); // Update the stage
            batch.setProjectionMatrix(stage.getCamera().combined);
            batch.begin();
            batch.draw(bgImage, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            batch.end();
            stage.draw(); // Draw the stage

        }

        @Override
        public void resize ( int width, int height){
            stage.getViewport().update(width, height, true); // Update the stage viewport on resize
            stage.getCamera().position.set(stage.getCamera().viewportWidth / 2f, stage.getCamera().viewportHeight / 2f, 0);
        }


        @Override
        public void dispose () {
            // Dispose of the stage when screen is disposed
            stage.dispose();
        }

        @Override
        public void show () {
            // Set the input processor so the stage can receive input events
            Gdx.input.setInputProcessor(stage);
        }

        // The following methods are part of the Screen interface but are not used in this screen.
        @Override
        public void pause () {
        }

        @Override
        public void resume () {
        }

        @Override
        public void hide () {
        }
    }


