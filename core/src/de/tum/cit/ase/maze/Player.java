package de.tum.cit.ase.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import java.awt.*;


public class Player {

    //Player position and size
    private int playerX;
    private int playerY;
    private int playerWidth;
    private int playerHeight;

    //Player hitbox position and size
    Rectangle hitbox;
    private int playerHitboxX;
    private int playerHitboxY;
    private int playerHitboxWidth;
    private int playerHitboxHeight;

    //Player Attributes
    private int playerHealth;
    private int playerSpeed;

    private boolean canTakeDamage;
    private int damageTimer;

    private boolean sprinting;
    private boolean hitboxVisible;
    private boolean outOfSpawn;
    private boolean hitWall;
    private boolean hasKey;

    //Maze for collision
    int[][] rectX;
    int[][] rectY;
    int[][] rectWidth;
    int[][] rectHeight;

    // Character animation
    private Animation<TextureRegion> characterAnimation;
    private Animation<TextureRegion> characterStandingAnimation;
    private Animation<TextureRegion> characterDownAnimation;
    private Animation<TextureRegion> characterRightAnimation;
    private Animation<TextureRegion> characterUpAnimation;
    private Animation<TextureRegion> characterLeftAnimation;

    private Animation<TextureRegion> characterHealthAnimation;
    private Animation<TextureRegion> characterKeyStatusAnimation;

    //Constructor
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
        hitbox = new Rectangle(playerHitboxX, playerHitboxY, playerHitboxWidth, playerHitboxHeight);

        canTakeDamage = true;
        damageTimer = 0;

        sprinting = false;
        hitboxVisible = false;
        outOfSpawn = false;
        hitWall = false;
        hasKey = false;

         rectX = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
         rectY = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
         rectWidth = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
         rectHeight = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];

    }

    void loadCharacterAnimation() {
        Texture walkSheet = new Texture(Gdx.files.internal("character.png"));
        Texture walkSheet2 = new Texture(Gdx.files.internal("objects.png"));
        Texture walkSheet3 = new Texture(Gdx.files.internal("basictiles.png"));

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
        Array<TextureRegion> keyStatusFrames = new Array<>(TextureRegion.class);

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
        // Add frames for KeyStatus
        keyStatusFrames.add(new TextureRegion(walkSheet3, 48, 8 * 16, 16, 16));

        characterStandingAnimation = new Animation<>(0.1f, standingFrames);
        characterAnimation = new Animation<>(0.1f, walkFrames);
        characterDownAnimation = new Animation<>(0.1f, walkFramesDown);
        characterRightAnimation = new Animation<>(0.1f, walkFramesRight);
        characterUpAnimation = new Animation<>(0.1f, walkFramesUp);
        characterLeftAnimation = new Animation<>(0.1f, walkFramesLeft);

        characterHealthAnimation = new Animation<>(0.1f, healthFrames);
        characterKeyStatusAnimation = new Animation<>(0.1f, keyStatusFrames);
    }

    public void handlerInput() {
        //Walking
        //Down
        if (Gdx.input.isKeyPressed(Input.Keys.S) && !Gdx.input.isKeyPressed(Input.Keys.W)) {
            if (!Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                //Animation Down
                setCharacterAnimation(getCharacterDownAnimation());
                if (isValidMove(0, -5)) {
                    setPlayerY(getPlayerY() - getPlayerSpeed());
                }
            } else {
                if (isValidMove(0, -5)) {
                    setPlayerY(getPlayerY() - (getPlayerSpeed() - 1));
                }

            }
        }
        if (!Gdx.input.isKeyPressed(Input.Keys.S)) {
        }
        //Right
        if (Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {

            //Animation Right
            setCharacterAnimation(getCharacterRightAnimation());
            if (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {
                if (isValidMove(5, 0)) {
                    setPlayerX(getPlayerX() + getPlayerSpeed());
                }
            } else {
                if (isValidMove(5, 0)) {
                    setPlayerX(getPlayerX() + (getPlayerSpeed() - 1));
                }

            }
        }
        //Up

        if (Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {

            if (!Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                //Animation Up
                setCharacterAnimation(getCharacterUpAnimation());
                if (isValidMove(0, 5)) {
                    setPlayerY(getPlayerY() + getPlayerSpeed());
                }
            } else {
                if (isValidMove(0, 5)) {
                    setPlayerY(getPlayerY() + (getPlayerSpeed() - 1));
                }
            }
        }
        //Left

        if (Gdx.input.isKeyPressed(Input.Keys.A) && !Gdx.input.isKeyPressed(Input.Keys.D)) {

            //Animation Left
            setCharacterAnimation(getCharacterLeftAnimation());
            if (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {
                if (isValidMove(-5, 0)) {
                    setPlayerX(getPlayerX() - getPlayerSpeed());
                }
            } else {
                if (isValidMove(-5, 0)) {
                    setPlayerX(getPlayerX() - (getPlayerSpeed() - 1));
                }

            }
        }
        //Walking
        //Down

        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) && !Gdx.input.isKeyPressed(Input.Keys.UP)) {
            if (!Gdx.input.isKeyPressed(Input.Keys.RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
                //Animation Down
                setCharacterAnimation(getCharacterDownAnimation());
                if (isValidMove(0, -5)) {
                    setPlayerY(getPlayerY() - getPlayerSpeed());
                }
            } else {
                if (isValidMove(0, -5)) {
                    setPlayerY(getPlayerY() - (getPlayerSpeed() - 1));
                }

            }
        }
        //Right

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            //Animation Right
            setCharacterAnimation(getCharacterRightAnimation());
            if (!Gdx.input.isKeyPressed(Input.Keys.UP) && !Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
                if (isValidMove(5, 0)) {
                    setPlayerX(getPlayerX() + getPlayerSpeed());
                }
            } else {
                if (isValidMove(5, 0)) {
                    setPlayerX(getPlayerX() + (getPlayerSpeed() - 1));
                }

            }
        }
        //Up

        if (Gdx.input.isKeyPressed(Input.Keys.UP) && !Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            if (!Gdx.input.isKeyPressed(Input.Keys.RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
                //Animation Up
                setCharacterAnimation(getCharacterUpAnimation());
                if (isValidMove(0, 5)) {
                    setPlayerY(getPlayerY() + getPlayerSpeed());
                }
            } else {
                if (isValidMove(0, 5)) {
                    setPlayerY(getPlayerY() + (getPlayerSpeed() - 1));
                }
            }

        }
        //Left

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) && !Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            //Animation Left
            setCharacterAnimation(getCharacterLeftAnimation());
            if (!Gdx.input.isKeyPressed(Input.Keys.UP) && !Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
                if (isValidMove(-5, 0)) {
                    setPlayerX(getPlayerX() - getPlayerSpeed());
                }
            } else {
                if (isValidMove(-5, 0)) {
                    setPlayerX(getPlayerX() - (getPlayerSpeed() - 1));
                }

            }
        }
        //Standing
        if (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.S) && !Gdx.input.isKeyPressed(Input.Keys.A) && !Gdx.input.isKeyPressed(Input.Keys.UP) && !Gdx.input.isKeyPressed(Input.Keys.RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.DOWN) && !Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            setCharacterAnimation(getCharacterStandingAnimation());
        }

        //Sprint
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT) && !sprinting) {
            setPlayerSpeed(getPlayerSpeed() + 2);
            sprinting = true;
        }
        if (!Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT) && sprinting) {
            setPlayerSpeed(getPlayerSpeed() - 2);
            sprinting = false;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) && !sprinting) {
            setPlayerSpeed(getPlayerSpeed() + 2);
            sprinting = true;
        }
        if (!Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) && sprinting) {
            setPlayerSpeed(getPlayerSpeed() - 2);
            sprinting = false;
        }

        //Hitbox show
        if (Gdx.input.isKeyJustPressed(Input.Keys.H)) {
            if (!hitboxVisible) {
                hitboxVisible = true;
            } else {
                hitboxVisible = false;
            }
        }

    }

    private boolean isValidMove(int x, int y) {
        hitWall = false;
        for (int r = 0; r < MazeLoader.getMazeMap().length; r++) {
            if (hitWall) {
                break;
            }
            for (int c = 0; c < MazeLoader.getMazeMap()[0].length; c++) {
                if (MazeLoader.getMazeMapType()[r][c] == 1) {
                    rectX[r][c] = c * 60;
                    rectY[r][c] = r * 60;
                    rectWidth[r][c] = 60;
                    rectHeight[r][c] = 60;
                    if (GameScreen.isPlayerTouchingHitbox(getPlayerX() + getPlayerWidth() / 10 + x, getPlayerY() + getPlayerHeight() / 5 + y, getPlayerWidth() - getPlayerWidth() / 5, getPlayerHeight() / 3, rectX[r][c], rectY[r][c], rectWidth[r][c], rectHeight[r][c])) {
                        hitWall = true;
                        break;
                    } else {
                        hitWall = false;
                    }
                }
                if (MazeLoader.getMazeMapType()[r][c] == 2) {
                    rectX[r][c] = c * 60;
                    rectY[r][c] = r * 60;
                    rectWidth[r][c] = 60;
                    rectHeight[r][c] = 60;
                    if (!GameScreen.isPlayerTouchingHitbox(getPlayerX() + getPlayerWidth() / 10 + x, getPlayerY() + getPlayerHeight() / 5 + y, getPlayerWidth() - getPlayerWidth() / 5, getPlayerHeight() / 3, rectX[r][c], rectY[r][c], rectWidth[r][c], rectHeight[r][c])) {
                        outOfSpawn = true;
                    }
                    if (outOfSpawn) {
                        if (GameScreen.isPlayerTouchingHitbox(getPlayerX() + getPlayerWidth() / 10 + x, getPlayerY() + getPlayerHeight() / 5 + y, getPlayerWidth() - getPlayerWidth() / 5, getPlayerHeight() / 3, rectX[r][c], rectY[r][c], rectWidth[r][c], rectHeight[r][c])) {
                            hitWall = true;
                            break;
                        } else {
                            hitWall = false;
                        }
                    }
                }
                if (MazeLoader.getMazeMapType()[r][c] == 3) {
                    rectX[r][c] = c * 60;
                    rectY[r][c] = r * 60;
                    rectWidth[r][c] = 60;
                    rectHeight[r][c] = 60;
                    if (!hasKey) {
                        if (GameScreen.isPlayerTouchingHitbox(getPlayerX() + getPlayerWidth() / 10 + x, getPlayerY() + getPlayerHeight() / 5 + y, getPlayerWidth() - getPlayerWidth() / 5, getPlayerHeight() / 3, rectX[r][c], rectY[r][c], rectWidth[r][c], rectHeight[r][c])) {
                            hitWall = true;
                            break;
                        } else {
                            hitWall = false;
                        }
                    }
                }

            }
        }
        return !hitWall;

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

    public Rectangle getHitbox() {
        return hitbox;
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

    public int getPlayerHealth() {
        return playerHealth;
    }

    public int getPlayerSpeed() {
        return playerSpeed;
    }

    public boolean isCanTakeDamage() {
        return canTakeDamage;
    }

    public int getDamageTimer() {
        return damageTimer;
    }

    public boolean isSprinting() {
        return sprinting;
    }

    public boolean isHitboxVisible() {
        return hitboxVisible;
    }

    public boolean isOutOfSpawn() {
        return outOfSpawn;
    }

    public boolean isHitWall() {
        return hitWall;
    }

    public boolean isHasKey() {
        return hasKey;
    }

    public int[][] getRectX() {
        return rectX;
    }

    public int[][] getRectY() {
        return rectY;
    }

    public int[][] getRectWidth() {
        return rectWidth;
    }

    public int[][] getRectHeight() {
        return rectHeight;
    }

    public Animation<TextureRegion> getCharacterStandingAnimation() {
        return characterStandingAnimation;
    }

    public Animation<TextureRegion> getCharacterAnimation() {
        return characterAnimation;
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

    public Animation<TextureRegion> getCharacterHealthAnimation() {
        return characterHealthAnimation;
    }

    public Animation<TextureRegion> getCharacterKeyStatusAnimation() {
        return characterKeyStatusAnimation;
    }

    public void setPlayerX(int playerX) {
        this.playerX = playerX;
    }

    public void setPlayerY(int playerY) {
        this.playerY = playerY;
    }

    public void setPlayerWidth(int playerWidth) {
        this.playerWidth = playerWidth;
    }

    public void setPlayerHeight(int playerHeight) {
        this.playerHeight = playerHeight;
    }

    public void setHitbox(Rectangle hitbox) {
        this.hitbox = hitbox;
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

    public void setPlayerHealth(int playerHealth) {
        this.playerHealth = playerHealth;
    }

    public void setPlayerSpeed(int playerSpeed) {
        this.playerSpeed = playerSpeed;
    }

    public void setCanTakeDamage(boolean canTakeDamage) {
        this.canTakeDamage = canTakeDamage;
    }

    public void setDamageTimer(int damageTimer) {
        this.damageTimer = damageTimer;
    }

    public void setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
    }

    public void setHitboxVisible(boolean hitboxVisible) {
        this.hitboxVisible = hitboxVisible;
    }

    public void setOutOfSpawn(boolean outOfSpawn) {
        this.outOfSpawn = outOfSpawn;
    }

    public void setHitWall(boolean hitWall) {
        this.hitWall = hitWall;
    }

    public void setHasKey(boolean hasKey) {
        this.hasKey = hasKey;
    }

    public void setRectX(int[][] rectX) {
        this.rectX = rectX;
    }

    public void setRectY(int[][] rectY) {
        this.rectY = rectY;
    }

    public void setRectWidth(int[][] rectWidth) {
        this.rectWidth = rectWidth;
    }

    public void setRectHeight(int[][] rectHeight) {
        this.rectHeight = rectHeight;
    }

    public void setCharacterStandingAnimation(Animation<TextureRegion> characterStandingAnimation) {
        this.characterStandingAnimation = characterStandingAnimation;
    }

    public void setCharacterAnimation(Animation<TextureRegion> characterAnimation) {
        this.characterAnimation = characterAnimation;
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

    public void setCharacterHealthAnimation(Animation<TextureRegion> characterHealthAnimation) {
        this.characterHealthAnimation = characterHealthAnimation;
    }

    public void setCharacterKeyStatusAnimation(Animation<TextureRegion> characterKeyStatusAnimation) {
        this.characterKeyStatusAnimation = characterKeyStatusAnimation;
    }

    public void setHitAWall(boolean hitAWall) {
        this.hitAWall = hitAWall;
    }

    public void setHasKey(boolean hasKey) {
        this.hasKey = hasKey;
    }

    public void setRectX(int[][] rectX) {
        this.rectX = rectX;
    }

    public void setRectY(int[][] rectY) {
        this.rectY = rectY;
    }

    public void setRectWidth(int[][] rectWidth) {
        this.rectWidth = rectWidth;
    }

    public void setRectHeight(int[][] rectHeight) {
        this.rectHeight = rectHeight;
    }

    public boolean isHitAWall() {
        return hitAWall;
    }

    public boolean isHasKey() {
        return hasKey;
    }

    public int[][] getRectX() {
        return rectX;
    }

    public int[][] getRectY() {
        return rectY;
    }

    public int[][] getRectWidth() {
        return rectWidth;
    }

    public int[][] getRectHeight() {
        return rectHeight;
    }

    public Animation<TextureRegion> getCharacterKeyStatusAnimation() {
        return characterKeyStatusAnimation;
    }
}
