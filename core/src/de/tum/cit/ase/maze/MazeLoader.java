package de.tum.cit.ase.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.scenes.scene2d.Stage;

import java.util.*;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;

public class MazeLoader {
    // Constants to represent different maze elements
    private static final int WALL = 0;
    private static final int ENTRY_POINT = 1;
    private static final int EXIT = 2;
    private static final int TRAP = 3;
    private static final int ENEMY = 4;
    private static final int KEY = 5;
    private static int[][] intMazeMap;
    private static int[][] mazeMapType;
    // Map to store loaded maze data
    private static TextureRegion[][] mazeMap;
    private static TextureRegion[][] mazeMap2;

    private static ShapeRenderer shapeRenderer;

    // Load the maps
    public static void loadMazeData(int mapNumber) {
        // Load maze data based on the map number
        switch (mapNumber) {
            case 1:
                loadMap("maps/level-1.properties");
                break;
            case 2:
                loadMap("maps/level-2.properties");
                break;
            case 3:
                loadMap("maps/level-3.properties");
                break;
            case 4:
                loadMap("maps/level-4.properties");
                break;
            case 5:
                loadMap("maps/level-5.properties");
                break;
            default:
                // Default to an empty map or handle the case appropriately
                intMazeMap = new int[0][0];
                break;
        }
    }

    public static void loadMap(String filePath) {

        FileHandle file = Gdx.files.internal(filePath);
        Scanner scanner = new Scanner(file.read());
        List<Integer> rows = new ArrayList<>();
        List<Integer> cols = new ArrayList<>();
        List<Integer> types = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            types.add(Integer.valueOf(line.split("=")[1]));
            rows.add(Integer.valueOf(line.split("=")[0].split(",")[1]));
            cols.add(Integer.valueOf(line.split("=")[0].split(",")[0]));

        }
        scanner.close();

        mazeMap = new TextureRegion[Collections.max(rows) + 1][Collections.max(cols) + 1];
        mazeMap2 = new TextureRegion[Collections.max(rows) + 1][Collections.max(cols) + 1];
        mazeMapType = new int[Collections.max(rows) + 1][Collections.max(cols) + 1];
        Texture texture = new Texture(Gdx.files.internal("basictiles.png"));
        Texture texture1 = new Texture(Gdx.files.internal("mobs.png"));

        for (int r = 0; r < mazeMap.length; r++) {
            for (int c = 0; c < mazeMap[0].length; c++) {
                if (mazeMap[r][c] == null) {
                    mazeMap[r][c] = new TextureRegion(texture, 4 * 16, 16, 16, 16);
                    mazeMap2[r][c] = new TextureRegion(texture, 4 * 16, 16, 16, 16);
                    mazeMapType[rows.get(r)][cols.get(c)] = 8;
                }
            }
        }

        for (int i = 0; i < types.size(); i++) {
            switch (types.get(i)) {
                case 0:
                    mazeMap[rows.get(i)][cols.get(i)] = new TextureRegion(texture, 16, 0, 16, 16);
                    mazeMapType[rows.get(i)][cols.get(i)] = 1;
                    break;
                case 1:
                    mazeMap[rows.get(i)][cols.get(i)] = new TextureRegion(texture, 0, 11 * 16, 16, 16);
                    mazeMapType[rows.get(i)][cols.get(i)] = 2;
                    break;
                case 2:
                    mazeMap[rows.get(i)][cols.get(i)] = new TextureRegion(texture, 0, 6 * 16, 16, 16);
                    mazeMapType[rows.get(i)][cols.get(i)] = 3;
                    break;
                case 3:
                    mazeMap[rows.get(i)][cols.get(i)] = new TextureRegion(texture, 7 * 16, 3 * 16, 16, 16);
                    mazeMapType[rows.get(i)][cols.get(i)] = 4;
                    mazeMap2[rows.get(i)][cols.get(i)] = new TextureRegion(texture, 4 * 16, 16, 16, 16);
                    break;
                case 4:
                    mazeMap[rows.get(i)][cols.get(i)] = new TextureRegion(texture1, 10 * 16, 0, 16, 16);
                    mazeMapType[rows.get(i)][cols.get(i)] = 5;
                    break;
                case 5:
                    mazeMap[rows.get(i)][cols.get(i)] = new TextureRegion(texture, 3 * 16, 8 * 16, 16, 16);
                    mazeMapType[rows.get(i)][cols.get(i)] = 6;
                    break;
                default:
                    mazeMap[rows.get(i)][cols.get(i)] = new TextureRegion(texture, 4 * 16, 16, 16, 16);
                    mazeMapType[rows.get(i)][cols.get(i)] = 7;
            }
        }

    }

    public static TextureRegion[][] getMazeMap() {
        return mazeMap;
    }

    public static int[][] getMazeMapType(){
        return mazeMapType;
    }

    public static TextureRegion[][] getMazeMap2() {
        return mazeMap2;
    }
}

