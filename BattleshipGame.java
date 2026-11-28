import java.util.Arrays;
import java.util.Scanner;

public class BattleshipGame {
    
    private static String[] shipNames = {"Destroyer", "Submarine", "Cruiser", "Battleship", "Carrier"};
    private static String[] shipMarkers = {"D", "S", "C", "B", "K"};
    private static int[] shipLengths = {2, 3, 3, 4, 5};
    
    //list of ship objects for each player, each containing positions and sunk status
    private Ship[] playerOneShipObjects = new Ship[5];
    private Ship[] playerTwoShipObjects = new Ship[5];
    
    //matrixes displaying ship locations for each player
    private String[][] playerOneShips;
    private String[][] playerTwoShips;
  
    //matrixes displaying hits and misses on other player
    private String[][] playerOneHitField; //shows hits on player 2
    private String[][] playerTwoHitField; //shows hits on player 1
    
    private int rows = 10;
    private int columns = 10;
    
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
        
        // populate empty hit fields
        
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
        createSpace();
        selectShipPlacements(2);
        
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
        Scanner s = new Scanner(System.in);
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
}


