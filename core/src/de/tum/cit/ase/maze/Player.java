package de.tum.cit.ase.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

import java.awt.*;

public class Player {

    private int playerX;
    private int playerY;
    private int playerPrevX;
    private int playerWidth;
    private int playerHeight;
    private int playerHealth;
    private int playerSpeed;

    private boolean touchingUpWall;
    private boolean touchingRightWall;
    private boolean touchingDownWall;
    private boolean touchingLeftWall;

    private boolean isSprinting;

    Rectangle hitbox;


    // Character animation Walk
    private Animation<TextureRegion> characterStandingAnimation;
    private Animation<TextureRegion> characterWalkingAnimation;
    private Animation<TextureRegion> characterDownAnimation;
    private Animation<TextureRegion> characterRightAnimation;
    private Animation<TextureRegion> characterUpAnimation;
    private Animation<TextureRegion> characterLeftAnimation;

    public Player(int playerX, int playerY, int playerWidth, int playerHeight, int playerHealth, int playerSpeed) {
        this.playerX = playerX;
        this.playerY = playerY;
        this.playerWidth = playerWidth;
        this.playerHeight = playerHeight;
        this.playerHealth = playerHealth;
        this.playerSpeed = playerSpeed;

        touchingUpWall = false;
        touchingRightWall = false;
        touchingDownWall = false;
        touchingLeftWall = false;

        isSprinting = false;

        this.hitbox = new Rectangle(getPlayerX(), getPlayerY(), getPlayerWidth(), getPlayerHeight());

    }

    void loadCharacterAnimation() {
        Texture walkSheet = new Texture(Gdx.files.internal("character.png"));

        int frameWidth = 16;
        int frameHeight = 32;
        int animationFrames = 4;

        //Walk
        Array<TextureRegion> standingFrames = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkFrames = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkFramesDown = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkFramesRight = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkFramesUp = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkFramesLeft = new Array<>(TextureRegion.class);

        // Add frames for moving
        for (int col = 0; col < 1; col++) {
            standingFrames.add(new TextureRegion(walkSheet, col * frameWidth, 0, frameWidth, frameHeight));
        }
        // Add frames for moving
        for (int col = 0; col < 1; col++) {
            walkFrames.add(new TextureRegion(walkSheet, col * frameWidth, 0, frameWidth, frameHeight));
        }
        // Add frames for moving down
        for (int col = 0; col < animationFrames; col++) {
            walkFramesDown.add(new TextureRegion(walkSheet, col * frameWidth, 0, frameWidth, frameHeight));
        }
        // Add frames for moving right
        for (int col = 0; col < animationFrames; col++) {
            walkFramesRight.add(new TextureRegion(walkSheet, col * frameWidth, frameHeight, frameWidth, frameHeight));
        }
        // Add frames for moving up
        for (int col = 0; col < animationFrames; col++) {
            walkFramesUp.add(new TextureRegion(walkSheet, col * frameWidth, frameHeight * 2, frameWidth, frameHeight));
        }
        // Add frames for moving left
        for (int col = 0; col < animationFrames; col++) {
            walkFramesLeft.add(new TextureRegion(walkSheet, col * frameWidth, frameHeight * 3, frameWidth, frameHeight));
        }

        characterStandingAnimation = new Animation<>(0.1f, standingFrames);
        characterWalkingAnimation = new Animation<>(0.1f, walkFrames);
        characterDownAnimation = new Animation<>(0.1f, walkFramesDown);
        characterRightAnimation = new Animation<>(0.1f, walkFramesRight);
        characterUpAnimation = new Animation<>(0.1f, walkFramesUp);
        characterLeftAnimation = new Animation<>(0.1f, walkFramesLeft);
    }

    public void handlerInput() {
        //Walking
        //Down
        if (!touchingDownWall) {
            if (Gdx.input.isKeyPressed(Input.Keys.S) && !Gdx.input.isKeyPressed(Input.Keys.W)) {
                if (!Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                    //Animation Down
                    setCharacterWalkingAnimation(getCharacterDownAnimation());
                    setPlayerY(getPlayerY() - getPlayerSpeed());
                    setTouchingUpWall(false);
                } else {
                    setPlayerY(getPlayerY() - (getPlayerSpeed() - 1));
                    setTouchingUpWall(false);
                }
            }
        }
        //Right
        if (!touchingRightWall) {
            if (Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                //Animation Right
                setCharacterWalkingAnimation(getCharacterRightAnimation());
                if (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {
                    setPlayerX(getPlayerX() + getPlayerSpeed());
                    setTouchingLeftWall(false);
                } else {
                    setPlayerX(getPlayerX() + (getPlayerSpeed() - 1));
                    setTouchingLeftWall(false);
                }

            }
        }
        //Up
        if (!touchingUpWall) {
            if (Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {
                if (!Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                    //Animation Up
                    setCharacterWalkingAnimation(getCharacterUpAnimation());
                    setPlayerY(getPlayerY() + getPlayerSpeed());
                    setTouchingDownWall(false);
                } else {
                    setPlayerY(getPlayerY() + (getPlayerSpeed() - 1));
                    setTouchingDownWall(false);
                }
            }
        }
        //Left
        if (!touchingLeftWall) {
            if (Gdx.input.isKeyPressed(Input.Keys.A) && !Gdx.input.isKeyPressed(Input.Keys.D)) {
                //Animation Left
                setCharacterWalkingAnimation(getCharacterLeftAnimation());
                if (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {
                    setPlayerX(getPlayerX() - getPlayerSpeed());
                    setTouchingRightWall(false);
                } else {
                    setPlayerX(getPlayerX() - (getPlayerSpeed() - 1));
                    setTouchingRightWall(false);
                }
            }
        }
        //Walking
        //Down
        if (!touchingDownWall) {
            if (Gdx.input.isKeyPressed(Input.Keys.DOWN) && !Gdx.input.isKeyPressed(Input.Keys.UP)) {
                if (!Gdx.input.isKeyPressed(Input.Keys.RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
                    //Animation Down
                    setCharacterWalkingAnimation(getCharacterDownAnimation());
                    setPlayerY(getPlayerY() - getPlayerSpeed());
                    setTouchingUpWall(false);
                } else {
                    setPlayerY(getPlayerY() - (getPlayerSpeed() - 1));
                    setTouchingUpWall(false);
                }
            }
        }
        //Right
        if (!touchingRightWall) {
            if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
                //Animation Right
                setCharacterWalkingAnimation(getCharacterRightAnimation());
                if (!Gdx.input.isKeyPressed(Input.Keys.UP) && !Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
                    setPlayerX(getPlayerX() + getPlayerSpeed());
                    setTouchingLeftWall(false);
                } else {
                    setPlayerX(getPlayerX() + (getPlayerSpeed() - 1));
                    setTouchingLeftWall(false);
                }

            }
        }
        //Up
        if (!touchingUpWall) {
            if (Gdx.input.isKeyPressed(Input.Keys.UP) && !Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
                if (!Gdx.input.isKeyPressed(Input.Keys.RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
                    //Animation Up
                    setCharacterWalkingAnimation(getCharacterUpAnimation());
                    setPlayerY(getPlayerY() + getPlayerSpeed());
                    setTouchingDownWall(false);
                } else {
                    setPlayerY(getPlayerY() + (getPlayerSpeed() - 1));
                    setTouchingDownWall(false);
                }
            }
        }
        //Left
        if (!touchingLeftWall) {
            if (Gdx.input.isKeyPressed(Input.Keys.LEFT) && !Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
                //Animation Left
                setCharacterWalkingAnimation(getCharacterLeftAnimation());
                if (!Gdx.input.isKeyPressed(Input.Keys.UP) && !Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
                    setPlayerX(getPlayerX() - getPlayerSpeed());
                    setTouchingRightWall(false);
                } else {
                    setPlayerX(getPlayerX() - (getPlayerSpeed() - 1));
                    setTouchingRightWall(false);
                }
            }
        }
        //Standing
        if (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.S) && !Gdx.input.isKeyPressed(Input.Keys.A) && !Gdx.input.isKeyPressed(Input.Keys.UP) && !Gdx.input.isKeyPressed(Input.Keys.RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.DOWN) && !Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            setCharacterWalkingAnimation(getCharacterStandingAnimation());
        }

        //Sprint
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT) && !isSprinting) {
            setPlayerSpeed(getPlayerSpeed() + 2);
            isSprinting = true;
        }
        if (!Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT) && isSprinting) {
            setPlayerSpeed(getPlayerSpeed() - 2);
            isSprinting = false;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) && !isSprinting) {
            setPlayerSpeed(getPlayerSpeed() + 2);
            isSprinting = true;
        }
        if (!Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) && isSprinting) {
            setPlayerSpeed(getPlayerSpeed() - 2);
            isSprinting = false;
        }

    }

    public int getPlayerX() {
        return playerX;
    }

    public int getPlayerY() {
        return playerY;
    }

    public int getPlayerWidth() {
        return playerWidth;
    }

    public int getPlayerHeight() {
        return playerHeight;
    }

    public int getPlayerHealth() {
        return playerHealth;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public Animation<TextureRegion> getCharacterDownAnimation() {
        return characterDownAnimation;
    }

    public Animation<TextureRegion> getCharacterRightAnimation() {
        return characterRightAnimation;
    }

    public Animation<TextureRegion> getCharacterUpAnimation() {
        return characterUpAnimation;
    }

    public Animation<TextureRegion> getCharacterLeftAnimation() {
        return characterLeftAnimation;
    }

    public void setPlayerX(int playerX) {
        this.playerX = playerX;
    }

    public void setPlayerY(int playerY) {
        this.playerY = playerY;
    }

    public void setPlayerHealth(int playerHealth) {
        this.playerHealth = playerHealth;
    }

    public Animation<TextureRegion> getCharacterWalkingAnimation() {
        return characterWalkingAnimation;
    }

    public void setCharacterWalkingAnimation(Animation<TextureRegion> characterWalkingAnimation) {
        this.characterWalkingAnimation = characterWalkingAnimation;
    }

    public void setCharacterDownAnimation(Animation<TextureRegion> characterDownAnimation) {
        this.characterDownAnimation = characterDownAnimation;
    }

    public void setCharacterRightAnimation(Animation<TextureRegion> characterRightAnimation) {
        this.characterRightAnimation = characterRightAnimation;
    }

    public void setCharacterUpAnimation(Animation<TextureRegion> characterUpAnimation) {
        this.characterUpAnimation = characterUpAnimation;
    }

    public void setCharacterLeftAnimation(Animation<TextureRegion> characterLeftAnimation) {
        this.characterLeftAnimation = characterLeftAnimation;
    }

    public void setCharacterStandingAnimation(Animation<TextureRegion> characterStandingAnimation) {
        this.characterStandingAnimation = characterStandingAnimation;
    }

    public Animation<TextureRegion> getCharacterStandingAnimation() {
        return characterStandingAnimation;
    }

    public void setPlayerSpeed(int playerSpeed) {
        this.playerSpeed = playerSpeed;
    }

    public int getPlayerSpeed() {
        return playerSpeed;
    }

    public boolean isTouchingUpWall() {
        return touchingUpWall;
    }

    public boolean isTouchingRightWall() {
        return touchingRightWall;
    }

    public boolean isTouchingDownWall() {
        return touchingDownWall;
    }

    public boolean isTouchingLeftWall() {
        return touchingLeftWall;
    }

    public void setTouchingUpWall(boolean touchingUpWall) {
        this.touchingUpWall = touchingUpWall;
    }

    public void setTouchingRightWall(boolean touchingRightWall) {
        this.touchingRightWall = touchingRightWall;
    }

    public void setTouchingDownWall(boolean touchingDownWall) {
        this.touchingDownWall = touchingDownWall;
    }

    public void setTouchingLeftWall(boolean touchingLeftWall) {
        this.touchingLeftWall = touchingLeftWall;
    }
}
