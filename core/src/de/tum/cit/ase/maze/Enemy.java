package de.tum.cit.ase.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.awt.*;
import java.util.Random;

public class Enemy {

    //Player position and size
    private int enemyX;
    private int enemyY;
    private final int enemyWidth;
    private final int enemyHeight;

    //Enemy Attributes
    private int enemySpeed;
    private boolean alive;

    private boolean hitAnything;
    private int direction;
    private int distance;

    //Maze for collision
    int[][] rectX;
    int[][] rectY;
    int[][] rectWidth;
    int[][] rectHeight;

    private final TextureRegion[][] mazeMap;

    //Enemy animation
    private Animation<TextureRegion> enemyAnimation;
    private Animation<TextureRegion> enemyDownAnimation;
    private Animation<TextureRegion> enemyLeftAnimation;
    private Animation<TextureRegion> enemyRightAnimation;
    private Animation<TextureRegion> enemyUpAnimation;

    Random random;

    //Constructor
    public Enemy(int enemyX, int enemyY, int enemyWidth, int enemyHeight, int enemySpeed, TextureRegion[][] mazeMap) {

        this.enemyX = enemyX;
        this.enemyY = enemyY;
        this.enemyWidth = enemyWidth;
        this.enemyHeight = enemyHeight;

        this.enemySpeed = enemySpeed;
        alive = true;

        hitAnything = false;
        direction = 0;
        distance = 0;

        this.mazeMap = mazeMap;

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

        System.out.println(enemyX / 60 + " " + enemyY / 60);

        random = new Random();
    }

    //Loads enemy animation
    void loadEnemyAnimation() {

        //Files
        Texture walkSheetEnemy = new Texture(Gdx.files.internal("mobs.png"));

        int frameWidth = 16;
        int frameHeight = 16;
        int animationFrames = 3;
        float frameDuration = 0.2f;

        //Frames
        Array<TextureRegion> walkFrames = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkDownFrames = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkLeftFrames = new Array<>(TextureRegion.class);
        Array<TextureRegion> waldRightFrames = new Array<>(TextureRegion.class);
        Array<TextureRegion> walkUpFrames = new Array<>(TextureRegion.class);

        //Add frames for moving
        walkFrames.add(new TextureRegion(walkSheetEnemy, 10 * frameWidth, 0, frameWidth, frameHeight));

        //Add frames for moving down
        for (int col = 9; col < animationFrames + 9; col++) {
            walkDownFrames.add(new TextureRegion(walkSheetEnemy, col * frameWidth, 0, frameWidth, frameHeight));
        }

        //Add frames for moving left
        for (int col = 9; col < animationFrames + 9; col++) {
            walkLeftFrames.add(new TextureRegion(walkSheetEnemy, col * frameWidth, frameHeight, frameWidth, frameHeight));
        }

        //Add frames for moving right
        for (int col = 9; col < animationFrames + 9; col++) {
            waldRightFrames.add(new TextureRegion(walkSheetEnemy, col * frameWidth, 2 * frameHeight, frameWidth, frameHeight));
        }

        //Add frames for moving up
        for (int col = 9; col < animationFrames + 9; col++) {
            walkUpFrames.add(new TextureRegion(walkSheetEnemy, col * frameWidth, 3 * frameHeight, frameWidth, frameHeight));
        }

        enemyAnimation = new Animation<>(frameDuration, walkFrames);
        enemyDownAnimation = new Animation<>(frameDuration, walkDownFrames);
        enemyLeftAnimation = new Animation<>(frameDuration, walkLeftFrames);
        enemyRightAnimation = new Animation<>(frameDuration, waldRightFrames);
        enemyUpAnimation = new Animation<>(frameDuration, walkUpFrames);
    }

    //Moves enemy
    public void enemyMovement() {

        //Random direction and distance
        if (distance < 0) {
            distance = random.nextInt(100) + 50;
            direction = 0;
        }
        if (direction == 0) {
            direction = random.nextInt(5) + 1;
        }

        //Up
        if (direction == 1) {
            if (isValidMove(0, enemySpeed)) {
                enemyY += enemySpeed;
                distance -= enemySpeed;
                setEnemyAnimation(enemyUpAnimation);
            } else {
                distance = -1;
                direction = 0;
            }
            //Right
        } else if (direction == 2) {
            if (isValidMove(enemySpeed, 0)) {
                enemyX += enemySpeed;
                distance -= enemySpeed;
                setEnemyAnimation(enemyRightAnimation);
            } else {
                distance = -1;
                direction = 0;
            }
            //Down
        } else if (direction == 3) {
            if (isValidMove(0, -enemySpeed)) {
                enemyY -= enemySpeed;
                distance -= enemySpeed;
                setEnemyAnimation(enemyDownAnimation);
            } else {
                distance = -1;
                direction = 0;
            }
            //Left
        } else if (direction == 4) {
            if (isValidMove(-enemySpeed, 0)) {
                enemyX -= enemySpeed;
                distance -= enemySpeed;
                setEnemyAnimation(enemyLeftAnimation);
            } else {
                distance = -1;
                direction = 0;
            }
        }


    }

    private boolean isValidMove(int x, int y) {

        hitAnything = false;

        for (int r = 0; r < MazeLoader.getMazeMap().length; r++) {

            if (hitAnything) break;

            for (int c = 0; c < MazeLoader.getMazeMap()[0].length; c++) {

                //Hit anything
                if (MazeLoader.getMazeMapType()[r][c] == 1 || MazeLoader.getMazeMapType()[r][c] == 2 || MazeLoader.getMazeMapType()[r][c] == 3 || MazeLoader.getMazeMapType()[r][c] == 4 || MazeLoader.getMazeMapType()[r][c] == 5) {
                    if (GameScreen.isPlayerTouchingHitbox(getEnemyX() + getEnemyWidth() / 10 + x, getEnemyY() + getEnemyHeight() / 5 + y, getEnemyWidth() - getEnemyWidth() / 5, getEnemyHeight() / 3, rectX[r][c], rectY[r][c], rectWidth[r][c], rectHeight[r][c])) {
                        hitAnything = true;
                        break;
                    }
                }
            }
        }
        return !hitAnything;
    }


    public int getEnemyX() {
        return enemyX;
    }

    public int getEnemyY() {
        return enemyY;
    }

    public int getEnemyWidth() {
        return enemyWidth;
    }

    public int getEnemyHeight() {
        return enemyHeight;
    }

    public int getEnemySpeed() {
        return enemySpeed;
    }

    public boolean isAlive() {
        return alive;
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

    public TextureRegion[][] getMazeMap() {
        return mazeMap;
    }

    public Animation<TextureRegion> getEnemyAnimation() {
        return enemyAnimation;
    }

    public Animation<TextureRegion> getEnemyDownAnimation() {
        return enemyDownAnimation;
    }

    public Animation<TextureRegion> getEnemyLeftAnimation() {
        return enemyLeftAnimation;
    }

    public Animation<TextureRegion> getEnemyRightAnimation() {
        return enemyRightAnimation;
    }

    public Animation<TextureRegion> getEnemyUpAnimation() {
        return enemyUpAnimation;
    }

    public void setEnemyX(int enemyX) {
        this.enemyX = enemyX;
    }

    public void setEnemyY(int enemyY) {
        this.enemyY = enemyY;
    }

    public void setEnemySpeed(int enemySpeed) {
        this.enemySpeed = enemySpeed;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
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

    public void setEnemyAnimation(Animation<TextureRegion> enemyAnimation) {
        this.enemyAnimation = enemyAnimation;
    }

    public void setEnemyDownAnimation(Animation<TextureRegion> enemyDownAnimation) {
        this.enemyDownAnimation = enemyDownAnimation;
    }

    public void setEnemyLeftAnimation(Animation<TextureRegion> enemyLeftAnimation) {
        this.enemyLeftAnimation = enemyLeftAnimation;
    }

    public void setEnemyRightAnimation(Animation<TextureRegion> enemyRightAnimation) {
        this.enemyRightAnimation = enemyRightAnimation;
    }

    public void setEnemyUpAnimation(Animation<TextureRegion> enemyUpAnimation) {
        this.enemyUpAnimation = enemyUpAnimation;
    }
}
