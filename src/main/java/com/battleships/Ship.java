package com.battleships;
import java.util.*;

//this class represents a ship in the game
public class Ship {
    private int length;
    private int[][] coordinates;//2d array storing coordinates the ship occupies row,col
    private Set<String> hits;//coords that have been hit
    private boolean vertical;//true if ship is vertical, false if horizontal



    public Ship(int length, int startRow, int startCol, boolean vertical){
        assert length > 0 : "Ship length must be positive";
        assert startRow >= 0 : "Starting row must be a non negative number";
        assert startCol >= 0 : "Starting col must be a non negative number";

        this.length = length;
        this.vertical = vertical;
        this.coordinates = new int[length][2];
        this.hits = new HashSet<>();


        //calculates all the coordinates the ship will occupy based on its starting col,row and orientation
        for (int i = 0; i < length; i++){
            int row;
            int col;
            if (vertical) {
                row = startRow + i;
                col = startCol;
            } else {
                row = startRow;
                col = startCol + i;
            }

            coordinates[i][0] = row;
            coordinates[i][1] = col;
        }
    }
    //records a hit on the ship at a specified coordinate
    public boolean isHit(int row, int col){
        assert row >= 0 : "Row must be non negative";
        assert col >= 0 : "col must be non negative";
        

        for (int[] coord : coordinates){
            if (coord[0] == row && coord[1] == col) {
                String key = row + "," + col;
                hits.add(key);
                return true;
            }
        }
        return false;
    }

    //checks if the ship is sunk
    public boolean isSunk() {
        return hits.size() == length;
    }

    public int getLength() {
        return length;
    }

    public int[][] getCoordinates(){
        return coordinates;
    }

    //checks if the ship occupies specified coordinates
    public boolean occupies(int row, int col){
        assert row >= 0 : "Row must be non negative";
        assert col >= 0 : "col must be non negative";

        for (int[] coord : coordinates){
            if (coord[0] == row && coord[1] == col) {
                return true;
            }
        }
        return false;
    }

    public boolean isVertical(){
        return vertical;
    }

    public Set<String> getHits(){
        return hits;
    }
}
