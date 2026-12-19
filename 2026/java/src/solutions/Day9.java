package solutions;

import utils.FileIO;
import utils.FileLogger;

import java.util.HashMap;
import java.util.List;

public class Day9 {

    private char[][] map;
    private static FileLogger logger;
    private static final HashMap<Character, Integer> characterCost = new HashMap<>();

    public static void main() {

        String fileLocation = "resources/day9_input.txt";
//        String fileLocation = UserIO.getStringFromUser("\nPlease provide a location for our data");
        List<String> lines = FileIO.extractData(fileLocation);
        logger = new FileLogger("day9");

        characterCost.put('|', 2);
        characterCost.put('-', 3);
        characterCost.put('F', 5);
        characterCost.put('7', 7);
        characterCost.put('L', 11);
        characterCost.put('J', 13);

        Day9 instance = init(lines);
        logger.println(instance.toString());
        instance.repairGrid();
        logger.println("\n" + instance);
        IO.println(instance.calculatePrintingCost());

    }

    private static Day9 init(List<String> lines) {
        int size = lines.size();
        Day9 instance = new Day9(size);

        for (int n = 0; n < size; n++) {
            String s = lines.get(n);
            char[] line = s.toCharArray();
            int l = line.length;
            if (l != size) IO.println("not square");
            boolean success = instance.addLine(line, n);
            if (!success) IO.println("Parsing failed on line " + (n + 1));
        }

        return instance;
    }

    public Day9(int size) {
        this.map = new char[size][size];
    }

    public boolean addLine(char[] line, int pos) {
        if (pos >= map.length) return false;
        map[pos] = line;
        return true;
    }

    public void repairGrid() {
        for (int y = 0; y < map.length; y++) {
            char[] line = map[y];
            for (int x = 0; x < line.length; x++) {
                if(Boolean.FALSE.equals(repairSpot(x, y, true))) IO.println("Problematic frame during repair");
            }
        }
    }

    public long calculatePrintingCost() {
        long cost = 0;

        for (int y = 0; y < map.length; y++) {
            char[] line = map[y];
            for (int x = 0; x < line.length; x++) {
                char currentChar = line[x];
                if (!characterCost.containsKey(currentChar)) continue;
                long posMultiplier = y + 1 + 1000L * x;
                cost += characterCost.get(currentChar) * posMultiplier;
            }
        }

        return cost;
    }

    /**
     * @param x X coordinate of our tile location
     * @param y Y coordinate of our tile location
     * @param log Whether to log erroneous connections. Good during repair, bad during filling
     * @return True for a successful change, null for no change, and false for a contradiction
     */
    public Boolean repairSpot(int x, int y, boolean log) {
        if (y >= map.length) return null;
        if (y < 0) return null;
        char[] line = map[y];

        if (x >= line.length) return null;
        if (x < 0) return null;
        if (line[x] != '.') return null;

        // False means not possible to connect, null means possible, true means forced
        Boolean[] directions = evaluateTilePosition(x, y);
        int[] counts = validateTilePosition(directions);

        int falseCount = counts[0];
        int trueCount = counts[1];

        if (falseCount > 2) {
            if (log) IO.println(String.format("[ERROR] Dead connection found at (%d, %d)", x + 1, y + 1));
            return false;
        }
        if (trueCount > 2) {
            if (log) IO.println(String.format("[ERROR] Overblown connection found at (%d, %d)", x + 1, y + 1));
            return false;
        }

        if (trueCount == 2) {
            if (Boolean.TRUE.equals(directions[0])) { // Only TRUE
                if (Boolean.TRUE.equals(directions[1])) line[x] = 'J';
                else
                if (Boolean.TRUE.equals(directions[2])) line[x] = '-';
                else
                if (Boolean.TRUE.equals(directions[3])) line[x] = '7';
            } else if (Boolean.TRUE.equals(directions[1])) {
                if (Boolean.TRUE.equals(directions[2])) line[x] = 'L';
                else
                if (Boolean.TRUE.equals(directions[3])) line[x] = '|';
            } else if (Boolean.TRUE.equals(directions[2])) {
                if (Boolean.TRUE.equals(directions[3])) line[x] = 'F';
            }
        } else if (falseCount == 2) {
            if (!Boolean.FALSE.equals(directions[0])) { // TRUE and null
                if (!Boolean.FALSE.equals(directions[1])) line[x] = 'J';
                else
                if (!Boolean.FALSE.equals(directions[2])) line[x] = '-';
                else
                if (!Boolean.FALSE.equals(directions[3])) line[x] = '7';
            } else if (!Boolean.FALSE.equals(directions[1])) {
                if (!Boolean.FALSE.equals(directions[2])) line[x] = 'L';
                else
                if (!Boolean.FALSE.equals(directions[3])) line[x] = '|';
            } else if (!Boolean.FALSE.equals(directions[2])) {
                if (!Boolean.FALSE.equals(directions[3])) line[x] = 'F';
            }
        } else return null;

        if(Boolean.FALSE.equals(repairSpot(x - 1, y, log)) | Boolean.FALSE.equals(repairSpot(x, y - 1, log)) |
                Boolean.FALSE.equals(repairSpot(x + 1, y, log)) | Boolean.FALSE.equals(repairSpot(x, y + 1, log))) {
            line[x] = '.';
            if (log) IO.println("Undoing action");
            return false;
        }

        return true;
    }

    public Boolean[] evaluateTilePosition(int x, int y) {
        char[] line = map[y];

        // False means not possible to connect, null means possible, true means forced
        Boolean[] directions = {true, true, true, true}; // left, up, right, down

        if (x == 0) directions[0] = false;
        else {
            char left = line[x - 1];
            if (left == '#') directions[0] = false;
            else if (left == 'J') directions[0] = false;
            else if (left == '7') directions[0] = false;
            else if (left == '|') directions[0] = false;
            else if (left == '.') directions[0] = null;
        }

        if (y == 0) directions[1] = false;
        else {
            char up = map[y - 1][x];
            if (up == '#') directions[1] = false;
            else if (up == 'J') directions[1] = false;
            else if (up == 'L') directions[1] = false;
            else if (up == '-') directions[1] = false;
            else if (up == '.') directions[1] = null;
        }

        if (x == line.length - 1) directions[2] = false;
        else {
            char right = line[x + 1];
            if (right == '#') directions[2] = false;
            else if (right == 'F') directions[2] = false;
            else if (right == 'L') directions[2] = false;
            else if (right == '|') directions[2] = false;
            else if (right == '.') directions[2] = null;
        }

        if (y == map.length - 1) directions[3] = false;
        else {
            char below = map[y + 1][x];
            if (below == '#') directions[3] = false;
            else if (below == 'F') directions[3] = false;
            else if (below == '7') directions[3] = false;
            else if (below == '-') directions[3] = false;
            else if (below == '.') directions[3] = null;
        }

        return directions;
    }

    public int[] validateTilePosition(Boolean[] directions) {
        int falseCount = 0;
        int trueCount = 0;

        for (Boolean p : directions) {
            if (Boolean.FALSE.equals(p)) falseCount++;
            else if (Boolean.TRUE.equals(p)) trueCount++;
        }

        return new int[]{falseCount, trueCount};
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();
        for (char[] line : map) {
            if (!result.isEmpty()) result.append("\n");
            for (char c : line) {
                result.append(c);
            }
        }
        return result.toString();
    }
}
