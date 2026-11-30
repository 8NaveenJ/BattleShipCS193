import java.util.Arrays;
import java.util.Scanner;

public class BattleshipGame {
    
    boolean gameOver = false;
    
    private static final Scanner s = new Scanner(System.in);
    
    //some neat info about ships and stuff
    private static String[] shipNames = {"Destroyer", "Submarine", "Cruiser", "Battleship", "Carrier"};
    private static String[] shipMarkers = {"D", "S", "C", "B", "K"};
    private static int[] shipLengths = {2, 3, 3, 4, 5};
    
    //list of ship objects for each player, each containing positions and sunk status
    private Ship[] playerOneShipObjects = new Ship[5];
    private Ship[] playerTwoShipObjects = new Ship[5];
    
    //amount of ships sunk
    private int playerOneSunk = 0; //how many of player one's ships have sunk
    private int playerTwoSunk = 0; //how many of player two's ships have sunk
    
    //matrixes displaying ship locations for each player
    private String[][] playerOneShips;
    private String[][] playerTwoShips;
  
    //matrixes displaying hits and misses on other player
    private String[][] playerOneHitField; //shows hits on player 2
    private String[][] playerTwoHitField; //shows hits on player 1
    
    private int rows = 10;
    private int columns = 10;

    //wait time between turns in seconds
    private int waitTime = 3;
    
    public BattleshipGame() {
        
        //populate empty ship matrixes
        
        playerOneShips = new String[rows][columns];
        for (int i = 0; i < rows; i++) {
            Arrays.fill(playerOneShips[i], "~");
        }
        playerTwoShips = new String[rows][columns];
        for (int i = 0; i < rows; i++) {
            Arrays.fill(playerTwoShips[i], "~");
        }
        
        //populate empty hit fields
        
        playerOneHitField = new String[rows][columns];
        for (int i = 0; i < rows; i++) {
            Arrays.fill(playerOneHitField[i], "~");
        }
        playerTwoHitField = new String[rows][columns];
        for (int i = 0; i < rows; i++) {
            Arrays.fill(playerTwoHitField[i], "~");
        }
        
    }
    
    public void begin() {
        
        selectShipPlacements(1);
        moveToNextPlayer();
        selectShipPlacements(2);
        moveToNextPlayer();
        
        int playerCounter = 1;
        
        while (!gameOver) {

            //select matrixes to display for the current player
            String[][] currentPlayerShips = playerOneShips;
            String[][] currentHitField = playerOneHitField;

            if (playerCounter % 2 == 0) {
                currentPlayerShips = playerTwoShips;
                currentHitField = playerTwoHitField;
            } 
            
            int currentPlayer = playerCounter % 2;
            if (currentPlayer == 0) {
                currentPlayer = 2;
            }

            //show current player's ships and hit field
            displayMatrix(currentPlayerShips);
            displayMatrix(currentHitField);
            System.out.println("Player " + currentPlayer);
            System.out.println("Input attack coordinate");

            //attempt to attack based off input coordinate
            String attackCoord = s.nextLine();
            int[] convertedAttackCoord = convertCoords(attackCoord);
            if (convertedAttackCoord[0] != -1) {
                
                int attackOutput = attack(currentPlayer, convertedAttackCoord);

                //reprompt player if coordinate has already been attacked
                if (attackOutput == -1) {
                    playerCounter--;
                
                //if it was a hit, check if someone has won. If not, current player goes again
                } else if (attackOutput == 1) {

                    //check if current player has won the game
                    if ((playerOneSunk == 5) || (playerTwoSunk == 5)) {
                        gameOver = true;
                        System.out.println("\nPLAYER " + currentPlayer + " HAS WON THE GAME");

                        System.out.println("\nPlayer 1 Ships:");
                        displayMatrix(playerOneShips);

                        System.out.println("\nPlayer 2 Ships:");
                        displayMatrix(playerTwoShips);

                    //otherwise, allow current player to attack again
                    } else {
                        playerCounter--;
                    }
                
                //if it was a miss, move to next player
                } else {
                    
                    displayMatrix(currentHitField);
                    moveToNextPlayer();
                }
                
            
            //reprompt player if coordinate was out of bounds
            } else {
                System.out.println("\nAttack coordinate was out of bounds. Try again.\n");
                playerCounter--;
            }
            
            playerCounter++;
        }
        
    }
    
    //temporary for testing
    public String[][] getPlayerOneShips() {
        return playerOneShips;
    }
    
    public void displayMatrix(String[][] matrix) {
        System.out.print("  ");
        for (int i = 1; i <= rows; i++) {
            System.out.print(i + " ");
        }
        System.out.println("");
        
        for (int i = 0; i < rows; i++) {
            
            System.out.print((char)(i + 65) + " ");
            
            for (int j = 0; j < columns; j++) {
                System.out.print(matrix[i][j] + " ");
            }
            System.out.println("");
        }
        System.out.println("");
        System.out.println("---------------------");
        System.out.println("");
    }
    
    //prompts player to input coordinates for each ship placement
    private void selectShipPlacements(int player) {
        
        //select corresponding matrix and ship object list for given player
        String[][] playerShipMatrix = playerOneShips;
        if (player == 2) {
            playerShipMatrix = playerTwoShips;
        }
        displayMatrix(playerShipMatrix);
        
        //loop through each ship type to prompt player for placements
        for (int i = 0; i < 5; i++) {
            
            System.out.println("Player " + player);
            
            //prompt player for ship start coordinates
            System.out.println("Select " + shipNames[i] + " (Length " + shipLengths[i] + ") start position (format: a1, b2, etc.)");
            String startCoord = s.nextLine();
            int[] convertedStart = convertCoords(startCoord);
            
            //prompt player for ship end coordinates
            System.out.println("Select " + shipNames[i] + " (Length " + shipLengths[i] + ") end position (format: a1, b2, etc.)");
            String endCoord = s.nextLine();
            int[] convertedEnd = convertCoords(endCoord);
            
            //if neither coordinate input is out of bounds, attempt to build a ship
            if ((convertedStart[0] != -1) && (convertedEnd[0] != -1)) {
                
                //if ship was could not be built, reprompt player, otherwise continue
                if (!buildShip(i, player, shipLengths[i], convertedStart, convertedEnd)) {
                    System.out.println("\nShip position invalid. Try again.\n");
                    i--;
                }
            
            //if a coordinate was out of bounds, reprompt player
            } else {
                System.out.println("\nOne or more coordinates were out of bounds. Try again.\n");
                i--;
            }

            displayMatrix(playerShipMatrix);
        }
        
        
    }
    //takes input coord (format: a1, b2, etc.) 
    //returns matrix index equivalent in the form {row, column} or {-1,-1} if the input is invalid
    private int[] convertCoords(String coord) {
        
        //check for invalid input length
        if ((coord.length() < 2) || (coord.length() > 3)) {
            return new int[]{-1, -1};
        }
        
        String letter = coord.substring(0,1).toLowerCase();
        
        //check if row is invalid or out of bounds
        if ((letter.charAt(0) < 97) || (letter.charAt(0) >= (97 + rows))) {
            return new int[]{-1, -1};
        }
        
        int number = -1;
        try {
            
            number = Integer.parseInt(coord.substring(1));
        
        //catches invalid column     
        } catch (NumberFormatException e) {
            return new int[]{-1, -1};
        }
        
        //check if column is out of bounds
        if ((number < 0) || (number > columns)) {
            return new int[]{-1, -1};
        }
        
        return new int[]{letter.charAt(0) - 97, number - 1};
        
    }
    //attempts to place a ship in a given player's ship matrix
    //returns true if the ship was placed successfully, or false if any of the of the following are true:
    //  1. the ship coordinates do not run in a straight line
    //  2. the start and end coordinates are not the correct distance apart for the ship length
    //  3. the ship would intersect an existing ship
    private boolean buildShip(int index, int player, int length, int[] startPos, int[] endPos) {
        
        //select corresponding matrix and ship object list for given player
        String[][] playerShipMatrix = playerOneShips;
        Ship[] shipObjects = playerOneShipObjects;
        if (player == 2) {
            playerShipMatrix = playerTwoShips;
            shipObjects = playerTwoShipObjects;
        }
        
        int startRow = startPos[0];
        int startCol = startPos[1];
        
        int endRow = endPos[0];
        int endCol = endPos[1];
        
        //check fail condition #1 (listed above)
        if (!((startRow == endRow) || (startCol == endCol))) {
            System.out.println();
            return false;
        }
        
        //check fail condition #2 (listed above)
        if ((Math.abs(startRow - endRow) + 1 != length) && (Math.abs(startCol - endCol) + 1 != length)) {
            System.out.println("\nInvalid Length");
            return false;
        }
        
        
        //create list of coordinates that the ship would occupy to test for intersection
        int[][] shipSegments = new int[length][2];
        
        //check to see if ship is oriented horizontally or vertically
        boolean horizontal = false;
        if (startRow == endRow) {
            horizontal = true;
        }
        
        for (int j = 0; j < length; j++) {
            
            //set first segment equal to startPos
            if (j == 0) {
                shipSegments[j] = startPos;
                
            //set last segment equal to endPos
            } else if (j == (length - 1)) {
                shipSegments[j] = endPos;
            
            //set in between coordinates
            } else {
                
                if (horizontal) {
                    if (endCol - startCol > 0) {
                        shipSegments[j] = new int[]{startRow, startCol + j};
                    } else {
                        shipSegments[j] = new int[]{startRow, startCol - j};
                    }
                    
                } else {
                    if (endRow - startRow > 0) {
                        shipSegments[j] = new int[]{startRow + j, startCol};
                    } else {
                        shipSegments[j] = new int[]{startRow - j, startCol};
                    }
                }
            }
            
            //check to see if segment intersects with another ship (fail condition #3)
            for (int k = 0; k < shipObjects.length; k++) {
                
                if (shipObjects[k] != null) {
                    
                    int[][] existingShipCoords = shipObjects[k].getCoords();
                
                    for (int l = 0; l < existingShipCoords.length; l++) {
                        
                        if (Arrays.equals(shipSegments[j], existingShipCoords[l])) {
                            System.out.println("\nShip Intersection");
                            return false;
                        }
                    }
                }
            }
        }
        
        //create new ship successfully if all tests pass
        shipObjects[index] = new Ship(shipNames[index], shipSegments);
        
        //update ship matrix to display ship
        for (int i = 0; i < length; i++) {
            playerShipMatrix[shipSegments[i][0]][shipSegments[i][1]] = shipMarkers[index];
        }
        
        return true;
    }
    private void createSpace() {
        for (int i = 0; i < 20; i++) {
            System.out.println("-\n");
        }
    }
    private void moveToNextPlayer() {
        System.out.println("\nLOOK AWAY! Moving to next player in " + waitTime + " second(s)");
        try {
            Thread.sleep(waitTime*1000);
        } catch (InterruptedException e) {

        }
        createSpace();
    }
    //attempts to attack opposing player given the current player and the coordinate to attack
    //returns 1 if attack hit a ship, 0 if missed, and -1 if coordinate has already been guessed
    private int attack(int player, int[] coord) {
        
        String[][] hitField = playerOneHitField;
        String[][] opposingShipField = playerTwoShips;
        Ship[] opposingShipObjects = playerTwoShipObjects;
        
        if (player == 2) {
            
            hitField = playerTwoHitField;
            opposingShipObjects = playerOneShipObjects;
            opposingShipField = playerOneShips;
        }
        
        //check if this coordinate was already attacked before
        if (opposingShipField[coord[0]][coord[1]].equals("X") || opposingShipField[coord[0]][coord[1]].equals("O")) {
            System.out.println("\nYou've already attacked that coordinate. Try again.\n");
            return -1;
        
        //check if this coordinate contains only the empty sea
        } else if (opposingShipField[coord[0]][coord[1]].equals("~")) {
            opposingShipField[coord[0]][coord[1]] = "O";
            hitField[coord[0]][coord[1]] = "O";
            System.out.println("\nYou missed!\n");
            return 0;
            
        //otherwise, it's a hit
        } else {
            opposingShipField[coord[0]][coord[1]] = "X";
            hitField[coord[0]][coord[1]] = "X";
            System.out.println("\nHit!\n");

            //update damaged/sunk status of enemy ship
            for (int k = 0; k < opposingShipObjects.length; k++) {
                
                int[][] opposingShipCoords = opposingShipObjects[k].getCoords();
                
                for (int l = 0; l < opposingShipCoords.length; l++) {
                    if (Arrays.equals(coord, opposingShipCoords[l])) {
                        
                        if (opposingShipObjects[k].damageSegment(coord)) {
                            System.out.println("Enemy " + opposingShipObjects[k].getName() + " sunk!\n");
                            if (player == 1) {
                                playerTwoSunk++;
                            } else {
                                playerOneSunk++;
                            }
                        }
                    }
                }
            }
            return 1;
        }
    }
}
