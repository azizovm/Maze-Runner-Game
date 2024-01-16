package de.tum.cit.ase.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;

public class KeyHandler {

    private Player player;

    public KeyHandler(MazeRunnerGame game) {
    }

    public void handlerInput() {

        //Walking
        //Down
        if (Gdx.input.isKeyPressed(Input.Keys.S) && !Gdx.input.isKeyPressed(Input.Keys.W)) {
            if (!Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                player.setPlayerY(player.getPlayerY() - 5);
                //Animation Down
            }else{
                player.setPlayerY(player.getPlayerY() - 5);
            }
        }
        //Right
        if (Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
            if (!Gdx.input.isKeyPressed(Input.Keys.S) && !Gdx.input.isKeyPressed(Input.Keys.W)) {
                player.setPlayerX(player.getPlayerX() + 5);
                //Animation Right
            }else{
                player.setPlayerX(player.getPlayerX() + 5);
            }
        }
        //Up
        if (Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {
            if (!Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                player.setPlayerY(player.getPlayerY() + 5);
                //Animation Up
            }else{
                player.setPlayerY(player.getPlayerY() + 5);
            }
        }
        //Left
        if (Gdx.input.isKeyPressed(Input.Keys.A) && !Gdx.input.isKeyPressed(Input.Keys.D)) {
            if (!Gdx.input.isKeyPressed(Input.Keys.S) && !Gdx.input.isKeyPressed(Input.Keys.W)) {
                player.setPlayerX(player.getPlayerX() - 5);
                //Animation Left
            }else{
                player.setPlayerX(player.getPlayerX() - 5);
            }
        }

    }

}
