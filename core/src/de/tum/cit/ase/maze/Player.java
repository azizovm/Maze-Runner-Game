package de.tum.cit.ase.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.awt.*;

public class Player {

    MazeRunnerGame game;

    //Player position and size
    private int playerX;
    private int playerY;
    private final int playerWidth;
    private final int playerHeight;

    //Player hitbox
    Rectangle PlayerHitbox;

    //Player Attributes
    private int playerHealth;
    private int playerSpeed;

    //Damage cooldown
    private boolean canTakeDamage;
    private int damageTimer;
    private final int damageCooldown;

    //Attack cooldown
    private boolean attacks;
    private int attackTimer;
    private int attackCooldown;

    private boolean attacksDuration;
    private int attackDurationTimer;
    private int attackDurationCooldown;

    private boolean sprinting;
    private boolean hitboxVisible;
    private boolean outOfEntry;
    private boolean hitWall;
    private boolean hasKey;

    private boolean entryOpenUp;
    private boolean entryOpenRight;
    private boolean entryOpenDown;
    private boolean entryOpenLeft;

    //Maze for collision
    int[][] rectX;
    int[][] rectY;
    int[][] rectWidth;
    int[][] rectHeight;

    //Character animation
    private Animation<TextureRegion> characterAnimation;
    private Animation<TextureRegion> characterStandingAnimation;
    private Animation<TextureRegion> characterUpAnimation;
    private Animation<TextureRegion> characterRightAnimation;
    private Animation<TextureRegion> characterDownAnimation;
    private Animation<TextureRegion> characterLeftAnimation;

    private Animation<TextureRegion> characterAttackAnimation;

    private Animation<TextureRegion> characterHealthAnimation;
    private Animation<TextureRegion> characterKeyStatusAnimation;

    //Constructor
    public Player(MazeRunnerGame game, int playerX, int playerY, int playerWidth, int playerHeight, int playerHealth, int playerSpeed, int damageCooldown, int attackCooldown, int attackDurationCooldown) {

        this.game = game;

        this.playerX = playerX;
        this.playerY = playerY;
        this.playerWidth = playerWidth;
        this.playerHeight = playerHeight;
        this.playerHealth = playerHealth;
        this.playerSpeed = playerSpeed;

        PlayerHitbox = new Rectangle(getPlayerX() + getPlayerWidth() / 10, getPlayerY() + getPlayerHeight() / 5, getPlayerWidth() - getPlayerWidth() / 5, getPlayerHeight() / 3);

        canTakeDamage = true;
        damageTimer = 0;
        this.damageCooldown = damageCooldown;

        attacks = true;
        attackTimer = 0;
        this.attackCooldown = attackCooldown;

        attacksDuration = false;
        attackDurationTimer = 0;
        this.attackDurationCooldown = attackDurationCooldown;

        sprinting = false;
        hitboxVisible = false;
        outOfEntry = false;
        hitWall = false;
        hasKey = false;

        entryOpenUp = false;
        entryOpenRight = false;
        entryOpenDown = false;
        entryOpenLeft = false;

        rectX = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
        rectY = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
        rectWidth = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
        rectHeight = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];

        for (int r = 0; r < MazeLoader.getMazeMap().length; r++) {
            for (int c = 0; c < MazeLoader.getMazeMap()[0].length; c++) {
                rectX[r][c] = c * 60;
                rectY[r][c] = r * 60;
                rectWidth[r][c] = 60;
                rectHeight[r][c] = 60;
            }
        }

    }

    //Loads character animation
    void loadCharacterAnimation() {

        //Files
        Texture walkSheetCharacter = new Texture(Gdx.files.internal("character.png"));
        Texture walkSheetObjects = new Texture(Gdx.files.internal("objects.png"));
        Texture walkSheetBasicTiles = new Texture(Gdx.files.internal("basictiles.png"));

        int frameWidth = 16;
        int frameHeight = 16;
        int animationFrames = 4;
        float frameDuration = 0.1f;

        //Frames
        Array<TextureRegion> walkFrames = new Array<>(TextureRegion.class);
        Array<TextureRegion> standFrames = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkUpFrames = new Array<>(TextureRegion.class);
        Array<TextureRegion> waldRightFrames = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkDownFrames = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkLeftFrames = new Array<>(TextureRegion.class);

        Array<TextureRegion> attackFrames = new Array<>(TextureRegion.class);

        Array<TextureRegion> healthFrames = new Array<>(TextureRegion.class);
        Array<TextureRegion> keyStatusFrames = new Array<>(TextureRegion.class);

        //Add frames for moving
        walkFrames.add(new TextureRegion(walkSheetCharacter, 0, 0, frameWidth, 2 * frameHeight));

        //Add frames for standing
        standFrames.add(new TextureRegion(walkSheetCharacter, 0, 0, frameWidth, 2 * frameHeight));

        //Add frames for moving up
        for (int col = 0; col < animationFrames; col++) {
            walkUpFrames.add(new TextureRegion(walkSheetCharacter, col * frameWidth, 4 * frameHeight, frameWidth, 2 * frameHeight));
        }

        //Add frames for moving right
        for (int col = 0; col < animationFrames; col++) {
            waldRightFrames.add(new TextureRegion(walkSheetCharacter, col * frameWidth, 2 * frameHeight, frameWidth, 2 * frameHeight));
        }

        //Add frames for moving down
        for (int col = 0; col < animationFrames; col++) {
            walkDownFrames.add(new TextureRegion(walkSheetCharacter, col * frameWidth, 0, frameWidth, 2 * frameHeight));
        }

        //Add frames for moving left
        for (int col = 0; col < animationFrames; col++) {
            walkLeftFrames.add(new TextureRegion(walkSheetCharacter, col * frameWidth, 6 * frameHeight, frameWidth, 2 * frameHeight));
        }

        //Add frames for attacking
        for (int col = 0; col < animationFrames; col++) {
            attackFrames.add(new TextureRegion(walkSheetCharacter, col * frameWidth * 2, 8 * frameHeight, frameWidth * 2, 2 * frameHeight));
        }

        //Add frames for Health
        healthFrames.add(new TextureRegion(walkSheetObjects, 4 * frameHeight, 0, frameWidth, frameHeight));

        //Add frames for KeyStatus
        keyStatusFrames.add(new TextureRegion(walkSheetBasicTiles, 3 * frameWidth, 8 * frameHeight, frameWidth, frameHeight));

        characterAnimation = new Animation<>(frameDuration, walkFrames);
        characterStandingAnimation = new Animation<>(frameDuration, standFrames);
        characterUpAnimation = new Animation<>(frameDuration, walkUpFrames);
        characterRightAnimation = new Animation<>(frameDuration, waldRightFrames);
        characterDownAnimation = new Animation<>(frameDuration, walkDownFrames);
        characterLeftAnimation = new Animation<>(frameDuration, walkLeftFrames);

        characterAttackAnimation = new Animation<>(frameDuration, attackFrames);

        characterHealthAnimation = new Animation<>(frameDuration, healthFrames);
        characterKeyStatusAnimation = new Animation<>(frameDuration, keyStatusFrames);
    }

    //Key handler
    public void handlerInput() {

        //Walking WASD and Keys
        //Up
        if ((Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) && (!Gdx.input.isKeyPressed(Input.Keys.S) && !Gdx.input.isKeyPressed(Input.Keys.DOWN))) {
            //Only one animation and diagonal movement
            if (!Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                if (!attacksDuration) setCharacterAnimation(getCharacterUpAnimation());
                if (isValidMove(0, playerSpeed) && !entryOpenUp) setPlayerY(getPlayerY() + getPlayerSpeed());
            } else {
                if (isValidMove(0, playerSpeed) && !entryOpenUp) setPlayerY(getPlayerY() + (getPlayerSpeed() - 1));
            }

        }

        //Right
        if ((Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) && (!Gdx.input.isKeyPressed(Input.Keys.A) && !Gdx.input.isKeyPressed(Input.Keys.LEFT))) {
            //Only one animation and diagonal movement
            if (!attacksDuration) setCharacterAnimation(getCharacterRightAnimation());
            if (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {
                if (isValidMove(playerSpeed, 0) && !entryOpenRight) setPlayerX(getPlayerX() + getPlayerSpeed());
            } else {
                if (isValidMove(playerSpeed, 0) && !entryOpenRight) setPlayerX(getPlayerX() + (getPlayerSpeed() - 1));
            }

        }

        //Down
        if ((Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) && (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.UP))) {
            //Only one animation and diagonal movement
            if (!Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.A)) {
                if (!attacksDuration) setCharacterAnimation(getCharacterDownAnimation());
                if (isValidMove(0, -playerSpeed) && !entryOpenDown) setPlayerY(getPlayerY() - getPlayerSpeed());
            } else {
                if (isValidMove(0, -playerSpeed) && !entryOpenDown) setPlayerY(getPlayerY() - (getPlayerSpeed() - 1));
            }

        }

        //Left
        if ((Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) && (!Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.RIGHT))) {
            //Only one animation and diagonal movement
            if (!attacksDuration) setCharacterAnimation(getCharacterLeftAnimation());
            if (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.S)) {
                if (isValidMove(-playerSpeed, 0) && !entryOpenLeft) setPlayerX(getPlayerX() - getPlayerSpeed());
            } else {
                if (isValidMove(-playerSpeed, 0) && !entryOpenLeft) setPlayerX(getPlayerX() - (getPlayerSpeed() - 1));
            }

        }

        //Standing
        if (!Gdx.input.isKeyPressed(Input.Keys.W) && !Gdx.input.isKeyPressed(Input.Keys.D) && !Gdx.input.isKeyPressed(Input.Keys.S) && !Gdx.input.isKeyPressed(Input.Keys.A) && !Gdx.input.isKeyPressed(Input.Keys.UP) && !Gdx.input.isKeyPressed(Input.Keys.RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.DOWN) && !Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            if (!attacksDuration) setCharacterAnimation(getCharacterStandingAnimation());
        }

        //Sprint
        if ((Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)) && !sprinting) {
            setPlayerSpeed(getPlayerSpeed() + 2);
            sprinting = true;
        } else if (!Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT) && !Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) && sprinting) {
            setPlayerSpeed(getPlayerSpeed() - 2);
            sprinting = false;
        }

        //Show hitbox
        if (Gdx.input.isKeyJustPressed(Input.Keys.H)) hitboxVisible = !hitboxVisible;

        //Attack
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if (attacks) {
                attacks = false;
                attacksDuration = true;
                setCharacterAnimation(getCharacterAttackAnimation());
            }
        }
    }

    private boolean isValidMove(int x, int y) {

        hitWall = false;

        for (int r = 0; r < MazeLoader.getMazeMap().length; r++) {

            if (hitWall) break;

            for (int c = 0; c < MazeLoader.getMazeMap()[0].length; c++) {

                //Hit wall
                if (MazeLoader.getMazeMapType()[r][c] == 1) {
                    if (GameScreen.isPlayerTouchingHitbox(getPlayerX() + getPlayerWidth() / 10 + x, getPlayerY() + getPlayerHeight() / 5 + y, getPlayerWidth() - getPlayerWidth() / 5, getPlayerHeight() / 3, rectX[r][c], rectY[r][c], rectWidth[r][c], rectHeight[r][c])) {
                        hitWall = true;
                        break;
                    }
                }

                //Hit entry
                if (MazeLoader.getMazeMapType()[r][c] == 2) {
                    if (GameScreen.isPlayerTouchingHitbox(getPlayerX() + getPlayerWidth() / 10 + x, getPlayerY() + getPlayerHeight() / 5 + y, getPlayerWidth() - getPlayerWidth() / 5, getPlayerHeight() / 3, rectX[r][c], rectY[r][c], rectWidth[r][c], rectHeight[r][c])) {
                        // Don't walk out of maze
                        if (r == 0) entryOpenUp = true;
                        else if (r == MazeLoader.getMazeMap().length) entryOpenDown = true;
                        else if (c == 0) entryOpenLeft = true;
                        else if (c == MazeLoader.getMazeMap()[0].length) entryOpenRight = true;

                    } else {
                        //Entry becomes solid after leaving
                        outOfEntry = true;
                        entryOpenUp = false;
                        entryOpenRight = false;
                        entryOpenDown = false;
                        entryOpenLeft = false;
                    }
                    if (outOfEntry) {
                        if (GameScreen.isPlayerTouchingHitbox(getPlayerX() + getPlayerWidth() / 10 + x, getPlayerY() + getPlayerHeight() / 5 + y, getPlayerWidth() - getPlayerWidth() / 5, getPlayerHeight() / 3, rectX[r][c], rectY[r][c], rectWidth[r][c], rectHeight[r][c])) {
                            hitWall = true;
                            break;
                        }
                    }
                }

                //Hit exit
                if (MazeLoader.getMazeMapType()[r][c] == 3) {
                    //Exit is solid until key is collected
                    if (!hasKey) {
                        if (GameScreen.isPlayerTouchingHitbox(getPlayerX() + getPlayerWidth() / 10 + x, getPlayerY() + getPlayerHeight() / 5 + y, getPlayerWidth() - getPlayerWidth() / 5, getPlayerHeight() / 3, rectX[r][c], rectY[r][c], rectWidth[r][c], rectHeight[r][c])) {
                            hitWall = true;
                            break;
                        }
                    } else {
                        if (GameScreen.isPlayerTouchingHitbox(getPlayerX() + getPlayerWidth() / 10 + x, getPlayerY() + getPlayerHeight() / 5 + y, getPlayerWidth() - getPlayerWidth() / 5, getPlayerHeight() / 3, rectX[r][c] + 20, rectY[r][c] + 20, rectWidth[r][c] / 2, rectHeight[r][c] / 2)) {
                            game.getMusics().getBackgroundMusic().stop();
                            game.getMusics().getWinningMusic().play();
                            game.goToWinningScreen();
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

    public int getPlayerHealth() {
        return playerHealth;
    }

    public int getPlayerSpeed() {
        return playerSpeed;
    }

    public boolean isCanTakeDamage() {
        return canTakeDamage;
    }

    public int getDamageCooldown() {
        return damageCooldown;
    }


    public boolean isHitboxVisible() {
        return hitboxVisible;
    }

    public boolean isHasKey() {
        return hasKey;
    }

    public Animation<TextureRegion> getCharacterAnimation() {
        return characterAnimation;
    }

    public Animation<TextureRegion> getCharacterStandingAnimation() {
        return characterStandingAnimation;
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

    public void setPlayerHealth(int playerHealth) {
        this.playerHealth = playerHealth;
    }

    public void setPlayerSpeed(int playerSpeed) {
        this.playerSpeed = playerSpeed;
    }

    public void setCanTakeDamage(boolean canTakeDamage) {
        this.canTakeDamage = canTakeDamage;
    }

    public void setHasKey(boolean hasKey) {
        this.hasKey = hasKey;
    }

    public void setCharacterAnimation(Animation<TextureRegion> characterAnimation) {
        this.characterAnimation = characterAnimation;
    }

    public void setDamageTimer(int damageTimer) {
        this.damageTimer = damageTimer;
    }

    public int getDamageTimer() {
        return damageTimer;
    }

    public MazeRunnerGame getGame() {
        return game;
    }

    public Rectangle getPlayerHitbox() {
        return PlayerHitbox;
    }


    public int getAttackTimer() {
        return attackTimer;
    }

    public int getAttackCooldown() {
        return attackCooldown;
    }

    public boolean isAttacks() {
        return attacks;
    }


    public boolean isSprinting() {
        return sprinting;
    }

    public boolean isOutOfEntry() {
        return outOfEntry;
    }

    public boolean isHitWall() {
        return hitWall;
    }

    public boolean isEntryOpenUp() {
        return entryOpenUp;
    }

    public boolean isEntryOpenRight() {
        return entryOpenRight;
    }

    public boolean isEntryOpenDown() {
        return entryOpenDown;
    }

    public boolean isEntryOpenLeft() {
        return entryOpenLeft;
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

    public void setGame(MazeRunnerGame game) {
        this.game = game;
    }

    public void setPlayerHitbox(Rectangle playerHitbox) {
        PlayerHitbox = playerHitbox;
    }


    public void setAttackTimer(int attackTimer) {
        this.attackTimer = attackTimer;
    }

    public void setAttackCooldown(int attackCooldown) {
        this.attackCooldown = attackCooldown;
    }

    public void setAttacks(boolean attacks) {
        this.attacks = attacks;
    }

    public void setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
    }

    public void setHitboxVisible(boolean hitboxVisible) {
        this.hitboxVisible = hitboxVisible;
    }

    public void setOutOfEntry(boolean outOfEntry) {
        this.outOfEntry = outOfEntry;
    }

    public void setHitWall(boolean hitWall) {
        this.hitWall = hitWall;
    }

    public void setEntryOpenUp(boolean entryOpenUp) {
        this.entryOpenUp = entryOpenUp;
    }

    public void setEntryOpenRight(boolean entryOpenRight) {
        this.entryOpenRight = entryOpenRight;
    }

    public void setEntryOpenDown(boolean entryOpenDown) {
        this.entryOpenDown = entryOpenDown;
    }

    public void setEntryOpenLeft(boolean entryOpenLeft) {
        this.entryOpenLeft = entryOpenLeft;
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

    public void setCharacterUpAnimation(Animation<TextureRegion> characterUpAnimation) {
        this.characterUpAnimation = characterUpAnimation;
    }

    public void setCharacterRightAnimation(Animation<TextureRegion> characterRightAnimation) {
        this.characterRightAnimation = characterRightAnimation;
    }

    public void setCharacterDownAnimation(Animation<TextureRegion> characterDownAnimation) {
        this.characterDownAnimation = characterDownAnimation;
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

    public void setAttackDurationTimer(int attackDurationTimer) {
        this.attackDurationTimer = attackDurationTimer;
    }

    public void setAttackDurationCooldown(int attackDurationCooldown) {
        this.attackDurationCooldown = attackDurationCooldown;
    }

    public void setAttacksDuration(boolean attacksDuration) {
        this.attacksDuration = attacksDuration;
    }

    public boolean isAttacksDuration() {
        return attacksDuration;
    }

    public int getAttackDurationTimer() {
        return attackDurationTimer;
    }

    public int getAttackDurationCooldown() {
        return attackDurationCooldown;
    }

    public void setCharacterAttackAnimation(Animation<TextureRegion> characterAttackAnimation) {
        this.characterAttackAnimation = characterAttackAnimation;
    }

    public Animation<TextureRegion> getCharacterAttackAnimation() {
        return characterAttackAnimation;
    }
}
