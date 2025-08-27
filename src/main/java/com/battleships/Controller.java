package com.battleships;
import java.io.File;


public class Controller {
    private Model model;
    private View view;

    public Controller(Model model){
        assert model != null : "Model cannot be null";

        this.model = model;
    }

    public void setView(View view){
        assert view != null : "view cannot be null";

        this.view = view;
    }
    //handles the cell click for the gui
    public void handleCellClick(int row, int col){
        assert row >= 0 && row < 10 : "Row must be within board bounds";
        assert col >= 0 && col < 10 : "Col must be within board bounds";

        if (model.isGameOver()){
            view.showMessage("Game is over! Star a new game");
            return;
        }
        //gets the result from attacking a specified cell
        String result = model.attack(row, col);

        //sends message to view
        if (result.equals("hit")){
            view.showMessage("Hit!");
        } else if (result.equals("miss")){
            view.showMessage("Miss!");
        } else if (result.equals("sunk")){
            view.showMessage("You sunk a ship!");
        }

        if (model.isGameOver()){
            view.showMessage("Game Over! You needed " + model.getTryCount() + " tries to sink all ships!");
            view.updateGameOverState();
        }
    }
    //loads board from file
    public void loadBoardFromFile(File file){
        if (file == null){
            view.showMessage("No file selected.");
            return;
        }

        System.out.println("Loading file from: " + file.getAbsolutePath());
        boolean success = model.loadFromFile(file.getAbsolutePath());

        if (success){
            view.showMessage("Board loaded successfully!");
            view.updateNewGameState();
        } else {
            String errorMsg = "Error loading board from file. ";
            if (!file.exists()) errorMsg += "File doesn't exist.";
            else if (file.length() == 0) errorMsg += "File is empty.";
            else errorMsg += "Invalid format.";
            view.showMessage(errorMsg);
        }
        
    }
    
    //starts a new game
    public void newGame(){
        model.resetGame();
        view.updateNewGameState();
        view.showMessage("New game started!");
    }
}
