package com.battleships;
import java.util.Observable;
import java.util.Random;

/**
 * Model class manages the game state and logic
 * 
 * @inv boardDisplay is a 10x10 grid where each cell contains "*", "H" or "M"
 * @inv gameBoard != null
 * @inv tryCount >= 0
 */
public class Model extends Observable {
    private String[][] boardDisplay;
    private Board gameBoard;
    private boolean gameOver;
    private int tryCount;

    /**
     * @post boardDisplay is initialised as a 10x10 grid containing "*"
     * @post gameBoard is initialised with random ship palcements
     * @post gameOver is false
     * @post trycount is 0
     */
    public Model(){
        gameBoard = new Board();
        boardDisplay = new String[10][10];
        gameOver = false;
        tryCount = 0;
        initialiseBoard();
        randomiseShips();

        assert !gameOver : "Game should not start in game over state";
        assert tryCount == 0 : "Try count should start at 0";
    }

    /**
     * initialises the board display
     * @post all cells contain "*"
     */
    public void initialiseBoard() {
        for (int i = 0; i < 10; i++){
            for (int j = 0; j < 10; j++){
                boardDisplay[i][j] = "*";
            }
        }
    }

    /**
     * places a ship on the board
     * @pre x >= 0 && x < 10
     * @pre y >= 0 && y < 10
     * @post if true a ship of the specified length is placed on the board
     */
    public boolean placeShip(int x, int y, boolean vertical, int length){
        assert x >= 0 && x < 10 : "Row must be within board bounds";
        assert y >= 0 && y < 10 : "Col must be within board bounds";
        assert length > 0 : "Ship length must be positive";

        Ship ship = new Ship(length, x, y, vertical);

        if (gameBoard.isValidPlacement(ship)){
            gameBoard.placeShip(ship);
            setChanged();
            notifyObservers();
            return true;
        }
        return false;
    }

    /**
     * Attacks a cell on the board
     * @pre x >= 0 && x < 10
     * @pre y >= 0 && y < 10
     * @pre !gameOver
     * @post if hit boardDisplay[x][y] is changed to "H"
     * @post if miss boardDisplay[x][y] is cahnged to "M"
     * @post if this attack sinks all the ships the game is over
     * @post if cell was not previously attacked trycount is increased
     */
    public String attack(int x, int y){
        if (gameOver){
            return "Game is already over!";
        }

        if (x < 0 || x >= 10 || y < 0 || y >= 10) {
            return "Invalid coordinates!";
        }

        if (!boardDisplay[x][y].equals("*")) {
            return boardDisplay[x][y];
        }

        tryCount++;
        String result = gameBoard.makeGuess(x, y);

        switch (result) {
            case "hit":
                boardDisplay[x][y] = "H";
                break;
            case "miss":
                boardDisplay[x][y] = "M";
                break;
            case "sunk":
                boardDisplay[x][y] = "H";
                break;
        }

        if (gameBoard.allSunk()){
            gameOver = true;

            assert gameOver : "Game should be over when all ships are sunk";
        }

        setChanged();
        notifyObservers();

        return result;
    }
    /**
     * randomises ship placements on the board
     * @post 5 ships are placed on the board of correct lengths
     */
    private void randomiseShips(){
        Random rand = new Random();
        int[] shipLengths = {5, 4, 3, 2, 2};

        for (int length : shipLengths) {
            boolean placed = false;

            while (!placed) {
                int row = rand.nextInt(10);
                int col = rand.nextInt(10);
                boolean vertical = rand.nextBoolean();

                if (placeShip(row, col, vertical, length)){
                    placed = true;
                }
            }
        }

        assert gameBoard.getShips().size() == 5 : "board should have 5 ships";
    }

    /**
     * loads a board from a config file
     * @pre filename != null
     * @post if return is true the board is reset and the config file is loaded
     * @post if return is true gameover is false and trycount is 0
     */
    public boolean loadFromFile(String filename){
        assert filename != null : "filename cannot be null";

        //reset before loading
        gameBoard.reset();
        initialiseBoard();
        gameOver = false;
        tryCount = 0;

        boolean result = gameBoard.loadFromFile(filename);

        if (result) {
            setChanged();
            notifyObservers();

            assert !gameOver : "game should not be done after loading";
            assert tryCount == 0 : "trycount should be reset to 0 after load";
        }
        return result;
    }

    public boolean isGameOver(){
        return gameOver;
    }

    public int getTryCount() {
        return tryCount;
    }

    public String[][] getBoardDisplay() {
        return boardDisplay;
    }

    public Board getGameBoard() {
        return gameBoard;
    }

    /**
     * resets the game with a new randomised board
     * @post gameBoard is reset and initialized with random ships
     * @post boardDisplay is reset to all "*"
     * @post gameOver is false
     * @post tryCount is 0
     */
    public void resetGame(){
        gameBoard = new Board();
        initialiseBoard();
        gameOver = false;
        tryCount = 0;
        randomiseShips();

        assert !gameOver : "game should not be over after reset";
        assert tryCount == 0 : "try count should be reset to 0";
        setChanged();
        notifyObservers();
    }
}