package com.battleships;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.Observable;
import java.util.Observer;

//view class is the gui for the game
public class View extends JFrame implements Observer {
    private Model model;
    private Controller controller;
    private JButton[][] boardButtons;//buttons representing the game board
    private JButton newGameButton;//starts a new game
    private JButton loadGameButton;//loads a game config
    private JLabel statusLabel;//displays the game status e.g. game over, hit, miss, ship sunk
    private JPanel boardPanel;
    private JPanel controlPanel;

    public View(Model model, Controller controller){
        super("Battleships game");

        assert model != null : "model cannot be null";
        assert controller != null : "controller cannot be null";

        this.model = model;
        this.controller = controller;

        model.addObserver(this);

        initialiseUI();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 700);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    //initialises the interface
    private void initialiseUI(){
        setLayout(new BorderLayout());

        //creates a board panel to hold the grid and coordinate labels
        boardPanel = new JPanel(new GridLayout(11,11));
        boardButtons = new JButton[10][10];
        boardPanel.add(new JLabel(""));

        //adds the column labels 1-10
        for (int i = 0; i < 10; i++){
            JLabel colLabel = new JLabel(String.valueOf(i + 1), SwingConstants.CENTER);
            boardPanel.add(colLabel);
        }

        //add row labels a-j and initialise buttons
        for (int i = 0; i < 10; i++){
            JLabel rowLabel = new JLabel(String.valueOf((char)('A' + i)), SwingConstants.CENTER);
            boardPanel.add(rowLabel);

            for (int j = 0; j < 10; j++){
                boardButtons[i][j] = new JButton("*");
                boardButtons[i][j].setFont(new Font("Arial", Font.BOLD, 16));

                //Add tooltip
                boardButtons[i][j].setToolTipText("Attack " + (char)('A' + i) + "" + (j + 1));

                final int row = i;
                final int col = j;

                boardButtons[i][j].addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e){
                        controller.handleCellClick(row, col);
                    }
                });

                boardPanel.add(boardButtons[i][j]);
            }
        }

        controlPanel = new JPanel(new FlowLayout());

        newGameButton = new JButton("New Game");
        newGameButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                controller.newGame();
            }
        });

        loadGameButton = new JButton("Load from File");
        loadGameButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                JFileChooser fileChooser = new JFileChooser();
                int result = fileChooser.showOpenDialog(View.this);

                if (result == JFileChooser.APPROVE_OPTION){
                    File selectedFile = fileChooser.getSelectedFile();
                    controller.loadBoardFromFile(selectedFile);
                }
            }
        });

        statusLabel = new JLabel("This is Battleships! Click on a cell to attack");

        controlPanel.add(newGameButton);
        controlPanel.add(loadGameButton);
        //add the panels to the frame
        add(boardPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.NORTH);
        add(statusLabel, BorderLayout.SOUTH);
    }

    //updates the view when the model changes
    @Override
    public void update(Observable o, Object arg){
        String[][] boardDisplay = model.getBoardDisplay();

        for (int i = 0; i < 10; i++){
            for (int j = 0; j < 10; j++){
                boardButtons[i][j].setText(boardDisplay[i][j]);
                
                if (boardDisplay[i][j].equals("H")) {
                    boardButtons[i][j].setBackground(Color.GREEN);
                    boardButtons[i][j].setForeground(Color.WHITE);
                } else if (boardDisplay[i][j].equals("M")) {
                    boardButtons[i][j].setBackground(Color.RED);
                    boardButtons[i][j].setForeground(Color.WHITE);
                } else {
                    boardButtons[i][j].setBackground(null);
                    boardButtons[i][j].setForeground(Color.BLACK);
                }
            }
        }
    }

    public void showMessage(String message){
        statusLabel.setText(message);
    }

    public void updateGameOverState(){
        for (int i = 0; i < 10; i++){
            for (int j = 0; j < 10; j++){
                boardButtons[i][j].setEnabled(false);
            }
        }
    }
    //updates the view on new game start
    public void updateNewGameState(){
        for (int i = 0; i < 10; i++){
            for (int j = 0; j < 10; j++){
                boardButtons[i][j].setEnabled(true);
                boardButtons[i][j].setText("*");
                boardButtons[i][j].setBackground(null);
                boardButtons[i][j].setForeground(Color.BLACK);
            }
        }

        statusLabel.setText("New Game Started. Click on a cell to attack");
    }
}
