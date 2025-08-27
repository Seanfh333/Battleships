package com.battleships;
import java.util.*;
import java.io.*;

//represents the game board
public class Board {
    private final int size = 10;//max board size
    private List<Ship> ships; //list of all ships
    private Ship[][] grid = new Ship[size][size];//2d grid recording which ship occupies each cell
    private Map<String, String> guesses;//map tracking all guesses and results made by player

    public Board(){
        ships = new ArrayList<>();
        guesses = new HashMap<>();

    }

    //places ship on the board
    public void placeShip(Ship ship){
        assert ship != null : "Ship cannot be null";
        assert isValidPlacement(ship) : "ship placement must be valid";

        ships.add(ship);
        for (int[] coord : ship.getCoordinates()){
            int row = coord[0];
            int col = coord[1];
            grid[row][col] = ship;
        }
    }

    //checks if a ship placement is valid
    public boolean isValidPlacement(Ship ship){
        assert ship != null : "Ship cannot be null";

        for (int[] coord : ship.getCoordinates()){
            int row = coord[0];
            int col = coord[1];

            // check if coordiantes are in bounds
            if (row < 0 || row >= size || col < 0 || col >= size){
                return false;
            }

            // check if coordinates are occupied
            if ( isOccupied(row, col)){
                return false;
            }
        }
        return true;
    }
    //checks if a cell is occupied by a ship
    public boolean isOccupied(int row, int col){
        assert row >= 0 && row < size : "Row must be within board bounds";
        assert col >= 0 && col < size : "Column must be within board bounds";

        return grid[row][col] != null;
    }

    //records the guess made at a specified coordinate and the result
    public String makeGuess(int row, int col){
        assert row >= 0 && row < size : "Row must be within board bounds";
        assert col >= 0 && col < size : "Column must be within board bounds";

        String key = row + "," + col;

        //return previous result if the cell was already chosen before
        if (guesses.containsKey(key)){
            return guesses.get(key);
        }

        String result;
        // records the result of the guess
        if (isOccupied(row, col)){
            result = "hit";
            Ship ship = grid[row][col];
            ship.isHit(row, col);

            if (ship.isSunk()){
                result = "sunk";
            }

        } else {
            result = "miss";
        }

        guesses.put(key, result);
        return result;
    }

    //checks if all the ships on the board have been sunk
    public boolean allSunk(){
        for (Ship ship : ships){
            if (!ship.isSunk()){
                return false;
            }
        }
        return true;
    }

    public List<Ship> getShips(){
        return ships;
    }

    public int getGuessCount(){
        return guesses.size();
    }

    public Map<String, String> getGuesses(){
        return guesses;
    }

    public int getSize(){
        return size;
    }

    //resets board to an empty state
    public void reset(){
        ships.clear();
        guesses.clear();
        grid = new Ship[size][size];
    }

    //loads a board from a configuration file
    public boolean loadFromFile(String filename){
        assert filename != null : "Filename cannot be null";

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))){
            reset(); //clear exisitng board
            String line;

            //reads each line of loaded file
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");//splits the line of the file into seperate parts

                if (parts.length != 4){
                    return false;//invalid format
                }

                //changes each part of the file into valid variables
                try {
                    int length = Integer.parseInt(parts[0]);
                    int row = Integer.parseInt(parts[1]);
                    int col = Integer.parseInt(parts[2]);
                    boolean vertical = Boolean.parseBoolean(parts[3]);
                    //creates and places ship from file variables
                    Ship ship = new Ship(length, row, col, vertical);

                    if (!isValidPlacement(ship)) {
                        return false;//invalid placement
                    }

                    placeShip(ship);
                } catch (NumberFormatException e){
                    return false;//invalid numbers
                }
                
            }
            //checks if we have the right number of ships
            int count5 = 0, count4 = 0, count3 = 0, count2 = 0;

            for (Ship ship : ships){
                switch (ship.getLength()){
                    case 5: count5++; break;
                    case 4: count4++; break;
                    case 3: count3++; break;
                    case 2: count2++; break;
                }
            }

            return count5 == 1 && count4 == 1 && count3 == 1 && count2 == 2;
        } catch (IOException e) {
            return false;
        }
    }
}
