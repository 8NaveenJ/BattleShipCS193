import java.util.Arrays;

public class Ship {
    private boolean sunk;
    private String name;
    
    //list containing the coordinates of each segment of the ship | example: { [0,0], [0,1], etc } 
    private int[][] coords;
    
    //list containing the status of each segment of the ship, where 1 = undamaged and 0 = damaged
    private int[] coordsValues;
    
    public Ship(String name, int[][] coords) {
        sunk = false;
        this.name = name;
        this.coords = coords;
        this.coordsValues = new int[coords.length];
        Arrays.fill(coordsValues, 1);
    }
    
    //damages ship segment according to input coordinate
    //returns true if ship sunk and false if not
    public boolean damageSegment(int[] coord) {
        
        for (int i = 0; i < coords.length; i++) {
            if (Arrays.equals(coord, coords[i])) {
                coordsValues[i] = 0;
                break;
            }
        }
        for (int i = 0; i < coordsValues.length; i++) {

            if (coordsValues[i] == 1) {
                return false;
            }
        }
        sunk = true;
        return true;
    }
    public int[][] getCoords() {
        return coords;
    }
    public int[] getCoordsValues() {
        return coordsValues;
    }
    public String getName() {
        return name;
    }
}
