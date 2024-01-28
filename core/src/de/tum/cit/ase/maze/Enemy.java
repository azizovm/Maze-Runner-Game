package de.tum.cit.ase.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.awt.*;

public class Enemy {

    //Player position and size
    private int[][] enemyX;
    private int[][] enemyY;
    private final int[][] enemyWidth;
    private final int[][] enemyHeight;

    //Enemy Attributes
    private int enemySpeed;
    private boolean[][] alive;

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

    //Constructor
    public Enemy(int enemySpeed, TextureRegion[][] mazeMap) {

        this.mazeMap = mazeMap;

        enemyX = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
        enemyY = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
        enemyWidth = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
        enemyHeight = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
        alive = new boolean[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];

        for (int r = 0; r < this.mazeMap.length; r++) {
            for (int c = 0; c < this.mazeMap[0].length; c++) {
                if (MazeLoader.getMazeMapType()[r][c] == 5) {
                    enemyX[r][c] = c * 60;
                    enemyY[r][c] = r * 60;
                    this.enemyWidth[r][c] = 60;
                    this.enemyHeight[r][c] = 60;
                    alive[r][c] = true;
                }
            }
        }

        this.enemySpeed = enemySpeed;

        rectX = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
        rectY = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
        rectWidth = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
        rectHeight = new int[MazeLoader.getMazeMap().length][MazeLoader.getMazeMap().length];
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
        walkFrames.add(new TextureRegion(walkSheetEnemy, 0, 0, frameWidth, 2 * frameHeight));

        //Add frames for moving down
        for (int col = 9; col < animationFrames + 9; col++) {
            walkDownFrames.add(new TextureRegion(walkSheetEnemy, col * frameWidth, 0, frameWidth, frameHeight));
        }

        //Add frames for moving left
        for (int col = 9; col < animationFrames + 9; col++) {
            walkLeftFrames.add(new TextureRegion(walkSheetEnemy, col * frameWidth, 2 * frameHeight, frameWidth, frameHeight));
        }

        //Add frames for moving right
        for (int col = 9; col < animationFrames + 9; col++) {
            waldRightFrames.add(new TextureRegion(walkSheetEnemy, col * frameWidth, 4 * frameHeight, frameWidth, frameHeight));
        }

        //Add frames for moving up
        for (int col = 9; col < animationFrames + 9; col++) {
            walkUpFrames.add(new TextureRegion(walkSheetEnemy, col * frameWidth, 6 * frameHeight, frameWidth, frameHeight));
        }

        enemyAnimation = new Animation<>(frameDuration, walkFrames);
        enemyDownAnimation = new Animation<>(frameDuration, walkDownFrames);
        enemyLeftAnimation = new Animation<>(frameDuration, walkLeftFrames);
        enemyRightAnimation = new Animation<>(frameDuration, waldRightFrames);
        enemyUpAnimation = new Animation<>(frameDuration, walkUpFrames);
    }


    public void setEnemyAnimation(Animation<TextureRegion> enemyAnimation) {
        this.enemyAnimation = enemyAnimation;
    }

    public void setEnemyUpAnimation(Animation<TextureRegion> enemyUpAnimation) {
        this.enemyUpAnimation = enemyUpAnimation;
    }

    public void setEnemyRightAnimation(Animation<TextureRegion> enemyRightAnimation) {
        this.enemyRightAnimation = enemyRightAnimation;
    }

    public void setEnemyDownAnimation(Animation<TextureRegion> enemyDownAnimation) {
        this.enemyDownAnimation = enemyDownAnimation;
    }

    public void setEnemyLeftAnimation(Animation<TextureRegion> enemyLeftAnimation) {
        this.enemyLeftAnimation = enemyLeftAnimation;
    }

    public Animation<TextureRegion> getEnemyAnimation() {
        return enemyAnimation;
    }

    public Animation<TextureRegion> getEnemyUpAnimation() {
        return enemyUpAnimation;
    }

    public Animation<TextureRegion> getEnemyRightAnimation() {
        return enemyRightAnimation;
    }

    public Animation<TextureRegion> getEnemyDownAnimation() {
        return enemyDownAnimation;
    }

    public Animation<TextureRegion> getEnemyLeftAnimation() {
        return enemyLeftAnimation;
    }

    public void setEnemyX(int[][] enemyX) {
        this.enemyX = enemyX;
    }

    public void setEnemyY(int[][] enemyY) {
        this.enemyY = enemyY;
    }


    public void setEnemySpeed(int enemySpeed) {
        this.enemySpeed = enemySpeed;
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

    public int[][] getEnemyX() {
        return enemyX;
    }

    public int[][] getEnemyY() {
        return enemyY;
    }

    public int[][] getEnemyWidth() {
        return enemyWidth;
    }

    public int[][] getEnemyHeight() {
        return enemyHeight;
    }

    public int getEnemySpeed() {
        return enemySpeed;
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

    public boolean[][] getAlive() {
        return alive;
    }

    public void setAlive(boolean[][] alive) {
        this.alive = alive;
    }
}
