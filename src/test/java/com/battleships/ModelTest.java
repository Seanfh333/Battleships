package com.battleships;
import org.junit.Test;
import static org.junit.Assert.*;

import org.junit.Before;


public class ModelTest {
    private Model model;

    @Before
    public void setUp(){
        model = new Model();
    }

    /*
     * Test 1: executing attacks and tracking hits and misses
     */
    @Test
    public void testAttack(){
        model.resetGame();
        Board gameBoard = model.getGameBoard();

        Ship testShip = new Ship(3, 2, 2, false);
        gameBoard.placeShip(testShip);

        //attack and verify results
        assertEquals("miss", model.attack(0,0)); //should miss
        assertEquals("hit", model.attack(2,2)); //should hit
        assertEquals("hit", model.attack(2,3)); //should hit
        assertEquals("sunk", model.attack(2,4)); //should hit and sink

        //verify display
        String[][] display = model.getBoardDisplay();
        assertEquals("M", display[0][0]); //Miss
        assertEquals("H", display[2][2]); //Hit
        assertEquals("H", display[2][3]); //Hit
        assertEquals("H", display[2][4]); //Hit

        //verify try count
        assertEquals(4, model.getTryCount());
    }

    /*
     * Test 2: checks ship placements
     */
    @Test
    public void testShipPlacement(){
        model.resetGame();

        //clear exisitng ships
        model.getGameBoard().reset();

        //valid placement
        assertTrue(model.placeShip(0, 0, false, 3));

        //invalid placement - overlapping ship
        assertFalse(model.placeShip(0, 0, true, 2));

        //invalid placement - partial overlapping ship
        assertFalse(model.placeShip(0, 2, true, 2));

        //invalid placement - out of bounds
        assertFalse(model.placeShip(8, 8, false, 3));

        //valid placement - different spot
        assertTrue(model.placeShip(5, 5, true, 2));
    }

    /*
     * Test 3: game over conditions
     */

    @Test
    public void testGameOver(){
        model.resetGame();

        //clear existing ships and add only one ship
        Board gameBoard = model.getGameBoard();
        gameBoard.reset();

        Ship testShip = new Ship(2, 1, 1, false);
        gameBoard.placeShip(testShip);

        //game shouldnt be over
        assertFalse(model.isGameOver());

        //attack and sink the ship
        model.attack(1, 1);
        assertFalse(model.isGameOver()); //only one hit so not sunk yet

        model.attack(1, 2);
        assertTrue(model.isGameOver()); //ship sunk, game over

        //try count should be 2
        assertEquals(2, model.getTryCount());
    }
}