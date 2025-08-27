package com.battleships;
import java.io.File;
import java.util.Scanner;


    //command line interface for the battleship game
public class CLI {
    private Model model;
    private Scanner scanner;


    public CLI(){
        assert model != null : "Model cannot be null";

        model = new Model();
        scanner = new Scanner(System.in);
    }

    //starts the game loop process
    public void start(){
        System.out.println("Battleships CLI version");
        System.out.println("Enter coordinates in the format 'A1', 'J10', etc.");
        System.out.println("'*' = Unexplored, 'H' = Hit, 'M' = Miss");
        System.out.println("Type 'quit' to exit, 'new' for a new game, or 'load filename' to load a board from file.");

        printBoard();

        boolean running = true;

        while (running) {
            System.out.println("Enter Coordinates: ");
            String input = scanner.nextLine().trim();

            //different input for differnet results, quit to end game, new to start new game, load a config file
            if (input.equalsIgnoreCase("quit")){
                running = false;
                System.out.println("Game ended");
            } else if (input.equalsIgnoreCase("new")){
                model.resetGame();
                System.out.println("New game started!");
                printBoard();
            } else if (input.toLowerCase().startsWith("load ")){
                String filename = input.substring(5).trim();

                boolean success = model.loadFromFile(filename);
                if (success){
                    System.out.println("Board loaded successfully!");
                    printBoard();
                } else {
                    System.out.println("Error loading board from file.");
                }
            } else {
                String result = processCoordinate(input);
                System.out.println(result);
                printBoard();

                if (model.isGameOver()){
                    System.out.println("Game Over! You needed " + model.getTryCount() + " tries to sink all ships!");
                    System.out.println("Enter 'new' to start a new game or 'quit' to exit.");
                }
            }

        }

        scanner.close();
    }

    //processes a coordinate input from cli
    public String processCoordinate(String coordinate){
        if (coordinate == null || coordinate.length() < 2 || coordinate.length() > 3) {
            return "Invalid coordinate format. Use format like 'A1' or 'J10'";
        }

        //normalises the letter input
        coordinate = coordinate.toUpperCase();
        int row = coordinate.charAt(0) - 'A';
        int col;

        try {
            col = Integer.parseInt(coordinate.substring(1)) - 1;
        } catch (NumberFormatException e){
            return "Invalid coordinate format";
        }
        //makes sure coordinates are in bounds
        if (row < 0 || row >= 10 || col < 0 || col >= 10){
            return "Coordinates are out of bounds";
        }

        String result = model.attack(row, col);

        if (model.isGameOver()){
            return result + "\nGame Over! You needed " + model.getTryCount() + " tries to sink all ships!";
        }

        return result;
    }


    //displays the current state of the baord
    private void printBoard(){
        String[][] board = model.getBoardDisplay();

        assert board != null : "Board cannot be null";

        System.out.print("  ");

        for (int i = 0; i < 10; i++){
            System.out.print((i + 1) + " ");
        }
        System.out.println();

        for (int i = 0; i < 10; i++){
            System.out.print((char)('A' + i) + " ");
            for (int j = 0; j < 10; j++){
                System.out.print(board[i][j] + " ");
            }

            System.out.println();
        }

    }

    //main to run the cli
    public static void main(String[] args){
        CLI cli = new CLI();
        cli.start();
    }
}
