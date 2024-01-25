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

    private int playerHitboxX;
    private int playerHitboxY;
    private int playerHitboxWidth;
    private int playerHitboxHeight;

    private boolean touchingUpWall;
    private boolean touchingRightWall;
    private boolean touchingDownWall;
    private boolean touchingLeftWall;

    private boolean isMovingUp;
    private boolean isMovingRight;
    private boolean isMovingDown;
    private boolean isMovingLeft;

    private boolean canTakeDamage;
    private int damageTimer;

    private boolean isSprinting;

    private boolean isHitboxShowOn;

    Rectangle hitbox;

    // Character animation Walk
    private Animation<TextureRegion> characterStandingAnimation;
    private Animation<TextureRegion> characterWalkingAnimation;
    private Animation<TextureRegion> characterDownAnimation;
    private Animation<TextureRegion> characterRightAnimation;
    private Animation<TextureRegion> characterUpAnimation;
    private Animation<TextureRegion> characterLeftAnimation;

    private Animation<TextureRegion> characterHealthAnimation;

    public Player(int playerX, int playerY, int playerWidth, int playerHeight, int playerHealth, int playerSpeed) {
        this.playerX = playerX;
        this.playerY = playerY;
        this.playerWidth = playerWidth;
        this.playerHeight = playerHeight;
        this.playerHealth = playerHealth;
        this.playerSpeed = playerSpeed;

        playerHitboxX = playerX + playerWidth / 10;
        playerHitboxY = playerY + playerHeight / 5;
        playerHitboxWidth = playerWidth - playerWidth / 5;
        playerHitboxHeight = playerHeight / 3;

        touchingUpWall = false;
        touchingRightWall = false;
        touchingDownWall = false;
        touchingLeftWall = false;

        isMovingDown = false;
        isMovingLeft = false;
        isMovingRight = false;
        isMovingUp = false;

        isSprinting = false;

        canTakeDamage = true;
        damageTimer = 0;

        isHitboxShowOn = false;

        this.hitbox = new Rectangle(getPlayerX(), getPlayerY(), getPlayerWidth(), getPlayerHeight());

    }

    void loadCharacterAnimation() {
        Texture walkSheet = new Texture(Gdx.files.internal("character.png"));
        Texture walkSheet2 = new Texture(Gdx.files.internal("objects.png"));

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

        Array<TextureRegion> healthFrames = new Array<>(TextureRegion.class);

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
        // Add frames for Health
        healthFrames.add(new TextureRegion(walkSheet2, 64, 0, frameWidth, 16));

        characterStandingAnimation = new Animation<>(0.1f, standingFrames);
        characterWalkingAnimation = new Animation<>(0.1f, walkFrames);
        characterDownAnimation = new Animation<>(0.1f, walkFramesDown);
        characterRightAnimation = new Animation<>(0.1f, walkFramesRight);
        characterUpAnimation = new Animation<>(0.1f, walkFramesUp);
        characterLeftAnimation = new Animation<>(0.1f, walkFramesLeft);

        characterHealthAnimation = new Animation<>(0.1f, healthFrames);
    }

    public void handlerInput() {
        //Walking
        //Down

        if (Gdx.input.isKeyPressed(Input.Keys.S) && !Gdx.input.isKeyPressed(Input.Keys.W)) {
            isMovingDown = true;
            if (!Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                //Animation Down
                setCharacterWalkingAnimation(getCharacterDownAnimation());
                if (!isTouchingDownWall()) {
                    setPlayerY(getPlayerY() - getPlayerSpeed());
                }
            } else {
                if (!isTouchingDownWall()) {
                    setPlayerY(getPlayerY() - (getPlayerSpeed() - 1));
                }
            }
        }
        if (!Gdx.input.isKeyPressed(Input.Keys.S)) {
            isMovingDown = false;
        }
        //Right

        if (Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
            isMovingRight = true;
            //Animation Right
            setCharacterWalkingAnimation(getCharacterRightAnimation());
            if (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {
                setPlayerX(getPlayerX() + getPlayerSpeed());

            } else {
                setPlayerX(getPlayerX() + (getPlayerSpeed() - 1));


            }
        }
        //Up

        if (Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {
            isMovingUp = true;
            if (!Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                //Animation Up
                setCharacterWalkingAnimation(getCharacterUpAnimation());
                setPlayerY(getPlayerY() + getPlayerSpeed());
            } else {
                setPlayerY(getPlayerY() + (getPlayerSpeed() - 1));
            }
        }
        //Left

        if (Gdx.input.isKeyPressed(Input.Keys.A) && !Gdx.input.isKeyPressed(Input.Keys.D)) {
            isMovingLeft = true;
            //Animation Left
            setCharacterWalkingAnimation(getCharacterLeftAnimation());
            if (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {
                setPlayerX(getPlayerX() - getPlayerSpeed());

            } else {
                setPlayerX(getPlayerX() - (getPlayerSpeed() - 1));


            }
        }
        //Walking
        //Down

        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) && !Gdx.input.isKeyPressed(Input.Keys.UP)) {
            if (!Gdx.input.isKeyPressed(Input.Keys.RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
                //Animation Down
                setCharacterWalkingAnimation(getCharacterDownAnimation());
                setPlayerY(getPlayerY() - getPlayerSpeed());

            } else {
                setPlayerY(getPlayerY() - (getPlayerSpeed() - 1));


            }
        }
        //Right

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            //Animation Right
            setCharacterWalkingAnimation(getCharacterRightAnimation());
            if (!Gdx.input.isKeyPressed(Input.Keys.UP) && !Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
                setPlayerX(getPlayerX() + getPlayerSpeed());

            } else {
                setPlayerX(getPlayerX() + (getPlayerSpeed() - 1));


            }
        }
        //Up

        if (Gdx.input.isKeyPressed(Input.Keys.UP) && !Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            if (!Gdx.input.isKeyPressed(Input.Keys.RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
                //Animation Up
                setCharacterWalkingAnimation(getCharacterUpAnimation());
                setPlayerY(getPlayerY() + getPlayerSpeed());

            } else {
                setPlayerY(getPlayerY() + (getPlayerSpeed() - 1));

            }

        }
        //Left

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) && !Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            //Animation Left
            setCharacterWalkingAnimation(getCharacterLeftAnimation());
            if (!Gdx.input.isKeyPressed(Input.Keys.UP) && !Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
                setPlayerX(getPlayerX() - getPlayerSpeed());

            } else {
                setPlayerX(getPlayerX() - (getPlayerSpeed() - 1));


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

        //Hitbox show
        if (Gdx.input.isKeyJustPressed(Input.Keys.H)) {
            if (!isHitboxShowOn) {
                isHitboxShowOn = true;
            } else {
                isHitboxShowOn = false;
            }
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

    public Animation<TextureRegion> getCharacterHealthAnimation() {
        return characterHealthAnimation;
    }

    public void setCharacterHealthAnimation(Animation<TextureRegion> characterHealthAnimation) {
        this.characterHealthAnimation = characterHealthAnimation;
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

    public void setPlayerPrevX(int playerPrevX) {
        this.playerPrevX = playerPrevX;
    }

    public void setPlayerWidth(int playerWidth) {
        this.playerWidth = playerWidth;
    }

    public void setPlayerHeight(int playerHeight) {
        this.playerHeight = playerHeight;
    }

    public void setMovingUp(boolean movingUp) {
        isMovingUp = movingUp;
    }

    public void setMovingRight(boolean movingRight) {
        isMovingRight = movingRight;
    }

    public void setMovingDown(boolean movingDown) {
        isMovingDown = movingDown;
    }

    public void setMovingLeft(boolean movingLeft) {
        isMovingLeft = movingLeft;
    }

    public void setSprinting(boolean sprinting) {
        isSprinting = sprinting;
    }

    public void setHitbox(Rectangle hitbox) {
        this.hitbox = hitbox;
    }

    public int getPlayerPrevX() {
        return playerPrevX;
    }

    public boolean isMovingUp() {
        return isMovingUp;
    }

    public boolean isMovingRight() {
        return isMovingRight;
    }

    public boolean isMovingDown() {
        return isMovingDown;
    }

    public boolean isMovingLeft() {
        return isMovingLeft;
    }

    public boolean isSprinting() {
        return isSprinting;
    }

    public void setCanTakeDamage(boolean canTakeDamage) {

        this.canTakeDamage = canTakeDamage;
    }

    public boolean isCanTakeDamage() {
        return canTakeDamage;
    }

    public void setDamageTimer(int damageTimer) {
        this.damageTimer = damageTimer;
    }

    public int getDamageTimer() {
        return damageTimer;
    }

    public int getPlayerHitboxX() {
        return playerHitboxX;
    }

    public int getPlayerHitboxY() {
        return playerHitboxY;
    }

    public int getPlayerHitboxWidth() {
        return playerHitboxWidth;
    }

    public int getPlayerHitboxHeight() {
        return playerHitboxHeight;
    }

    public void setPlayerHitboxX(int playerHitboxX) {
        this.playerHitboxX = playerHitboxX;
    }

    public void setPlayerHitboxY(int playerHitboxY) {
        this.playerHitboxY = playerHitboxY;
    }

    public void setPlayerHitboxWidth(int playerHitboxWidth) {
        this.playerHitboxWidth = playerHitboxWidth;
    }

    public void setPlayerHitboxHeight(int playerHitboxHeight) {
        this.playerHitboxHeight = playerHitboxHeight;
    }

    public void setHitboxShowOn(boolean hitboxShowOn) {
        isHitboxShowOn = hitboxShowOn;
    }

    public boolean isHitboxShowOn() {
        return isHitboxShowOn;
    }
}
