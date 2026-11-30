package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The map is drawn as a small text picture, 20 rows by 20 columns, where {@code #} is a wall and {@code .} is empty.
 * One method turns every text map into wall positions, so adding a new map is just typing it out. Wrong dimensions
 * are rejected
 *
 * @author Tanay Hilesh Shah
 */
public enum GameMap {

    /**
     * The classic game with no walls.
     */
    OPEN("Open", "No Walls.", emptyLayout()),

    /**
     * Four blocks near the corners
     */
    PILLARS("Pillars", "Four blocks to steer around.", new String[]{
            "....................",
            "....................",
            "....................",
            "...###........###...",
            "...###........###...",
            "...###........###...",
            "....................",
            "....................",
            "....................",
            "....................",
            "....................",
            "....................",
            "....................",
            "....................",
            "...###........###...",
            "...###........###...",
            "...###........###...",
            "....................",
            "....................",
            "...................."
    }),

    /**
     * Two long walls to split the board into lanes
     */
    CORRIDORS("Corridors", "Two long walls to split the board into lanes.", new String[]{
            "....................",
            "....................",
            "....................",
            "....................",
            "....................",
            "...##############...",
            "....................",
            "....................",
            "....................",
            "....................",
            "....................",
            "....................",
            "....................",
            "....................",
            "...##############...",
            "....................",
            "....................",
            "....................",
            "....................",
            "...................."
    }),

    /**
     * Wall around the edge with gaps on each side
     */
    BOX("Box", "Wall around the edge with gaps on each side.", new String[]{
            "########....########",
            "#..................#",
            "#..................#",
            "#..................#",
            "#..................#",
            "#..................#",
            "#..................#",
            "#..................#",
            "....................",
            "....................",
            "....................",
            "....................",
            "#..................#",
            "#..................#",
            "#..................#",
            "#..................#",
            "#..................#",
            "#..................#",
            "#..................#",
            "########....########"
    }),

    /**
     * Two walls with doorways dividing the board into rooms
     */
    ROOMS("Rooms", "Two walls with doorways dividing the board into rooms.", new String[]{
            "......#......#......",
            "......#......#......",
            "......#......#......",
            "......#......#......",
            "......#......#......",
            "......#......#......",
            "......#......#......",
            "......#......#......",
            "....................",
            "....................",
            "....................",
            "....................",
            "......#......#......",
            "......#......#......",
            "......#......#......",
            "......#......#......",
            "......#......#......",
            "......#......#......",
            "......#......#......",
            "......#......#......"
    }),

    /**
     * Rings of walls with gaps. Find your way through
     */
    MAZE("Maze", "Rings of walls with gaps. Find your way through.", new String[]{
            "....................",
            "....................",
            "..################..",
            "..#..............#..",
            "..#..............#..",
            "..#..####..####..#..",
            "..#..#........#..#..",
            "..#..#........#..#..",
            "..#..#........#..#..",
            ".....#........#.....",
            ".....#........#.....",
            "..#..#........#..#..",
            "..#..#........#..#..",
            "..#..#........#..#..",
            "..#..####..####..#..",
            "..#..............#..",
            "..#..............#..",
            "..################..",
            "....................",
            "...................."
    });

    /**
     * Every map os drawn for a board that fits this many wells wide and tall
     */
    public static final int size = 20;

    private final String name;
    private final String description;
    private final List<Point> walls;

    /**
     * Sets up a map from its name, description and text picture
     * @param name          the name shown in the menu
     * @param description   a short explanations shown under the menu
     * @param layout        the map drawn as 20x20
     */
    GameMap(String name, String description, String[] layout){
        this.name = name;
        this.description = description;
        this.walls = Collections.unmodifiableList(parse(layout));
    }

    /**
     * Gets the name shown in the menu
     * @return the display name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the short explanation shown under the map menu
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets the positions of this map's walls
     * <p>
     * Returns copies, so nothing outside this class can move or remove a wall
     * @return a new list of wall positions
     */
    public List<Point> getWalls() {
        List<Point> copy = new ArrayList<>();
        for (Point wall: walls){
            copy.add(new Point(wall));
        }
        return copy;
    }

    /**
     * Turns a text picture into a list of wall positions
     * <p>
     * Left package private so tests can check that bad layouts are rejected
     * @param layout the map drawn as rows of {@code #} and {@code .}
     * @return the position of every {@code #}
     * @throws IllegalArgumentException if the layout isn't 20x20 or contains any other character
     */
    static List<Point> parse(String[] layout){
        if (layout.length != size){
            throw new IllegalArgumentException("Map must have " + size + "rows, but has " + layout.length);
        }
        List<Point> walls = new ArrayList<>();
        for (int y = 0; y < size; y++){
            String row = layout[y];
            if (row.length() != size){
                throw new IllegalArgumentException("Row " + y + " must be " + size + " characters, but is " + row.length());
            }
            for (int x = 0; x < size; x++){
                char cell = row.charAt(x);
                if (cell == '#'){
                    walls.add(new Point(x, y));
                } else if (cell != '.'){
                    throw new IllegalArgumentException("Unknown character '" + cell + "' at (" + x +", " + y +")");
                }
            }
        }
        return walls;
    }

    /**
     * Builds a layout with no walls, used for open map
     * @return 20 rows of empty cells
     */
    private static String[] emptyLayout(){
        String[] rows = new String[size];
        Arrays.fill(rows, ".".repeat(size));
        return rows;
    }

    /**
     * Returns the display name, so the menu dropdown shows 'Pillars' instead of {@code PILLARS}
     * @return the display name
     */
    @Override
    public String toString(){
        return getName();
    }
}