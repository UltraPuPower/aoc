package solutions;

import utils.FileIO;
import utils.FileLogger;

import java.util.List;

public class Day9 {

    private char[][] map;
    private static FileLogger logger;

    public static void main() {

        String fileLocation = "resources/day9_input.txt";
//        String fileLocation = UserIO.getStringFromUser("\nPlease provide a location for our data");
        List<String> lines = FileIO.extractData(fileLocation);
        logger = new FileLogger("day9");

        Day9 instance = init(lines);
        logger.println(instance.toString());
        instance.repairGrid();
        logger.println("\n" + instance);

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
                repairSpot(x, y);
            }
        }
    }

    public void repairSpot(int x, int y) {
        if (y >= map.length) return;
        char[] line = map[y];

        if (x >= line.length) return;
        if (line[x] != '.') return;

//        boolean[] directions = {true, true, true, true}; // left, up, right, down
//
//        if (x == 0 || map[y][x - 1] == '#' || map[y][x - 1] == 'J' || map[y][x - 1] == '7' || map[y][x - 1] == '|')
//            directions[0] = false;
//        if (y == 0 || map[y - 1][x] == '#' || map[y - 1][x] == 'J' || map[y - 1][x] == 'L')
//            directions[1] = false;
//        if (x == line.length - 1 || map[y][x + 1] == '#' || map[y][x + 1] == 'F' || map[y][x + 1] == 'L' || map[y][x + 1] == '|')
//            directions[2] = false;
//        if (y == map.length - 1 || map[y + 1][x] == '#' || map[y + 1][x] == 'F' || map[y + 1][x] == '7')
//            directions[3] = false;

        // False means not possible to connect, null means possible, true means forced
        Boolean[] directions = {true, true, true, true}; // left, up, right, down
        if (x == 0) directions[0] = false;
        else {
            char left = line[x - 1];
            if (left == '#') directions[0] = false;
            if (left == 'J') directions[0] = false;
            if (left == '7') directions[0] = false;
            if (left == '|') directions[0] = false;
            if (left == '.') directions[0] = null;
        }

        if (y == 0) directions[1] = false;
        else {
            char up = map[y - 1][x];
            if (up == '#') directions[1] = false;
            if (up == 'J') directions[1] = false;
            if (up == 'L') directions[1] = false;
            if (up == '-') directions[1] = false;
            if (up == '.') directions[1] = null;
        }

        if (x == line.length - 1) directions[2] = false;
        else {
            char right = line[x + 1];
            if (right == '#') directions[2] = false;
            if (right == 'F') directions[2] = false;
            if (right == 'L') directions[2] = false;
            if (right == '|') directions[2] = false;
            if (right == '.') directions[2] = null;
        }

        if (y == map.length - 1) directions[3] = false;
        else {
            char below = map[y + 1][x];
            if (below == '#') directions[3] = false;
            if (below == 'F') directions[3] = false;
            if (below == '7') directions[3] = false;
            if (below == '-') directions[3] = false;
            if (below == '.') directions[3] = null;
        }


        int falseCount = 0;
        int trueCount = 0;
        for (Boolean p : directions)
            if (Boolean.FALSE.equals(p)) falseCount++; else if (Boolean.TRUE.equals(p)) trueCount++;
        if (falseCount > 2) {
            logger.println(String.format("[ERROR] Dead connection found at (%d, %d)", x + 1, y + 1));
            return;
        }
        if (trueCount > 2) {
            logger.println(String.format("[ERROR] Overblown connection found at (%d, %d)", x + 1, y + 1));
            return;
        }

        if (trueCount == 2) {
            if (Boolean.TRUE.equals(directions[0])) {
                if (Boolean.TRUE.equals(directions[1])) {
                    line[x] = 'J';
                    repairSpot(x - 1, y);
                    repairSpot(x, y - 1);
                }
                if (Boolean.TRUE.equals(directions[2])) {
                    line[x] = '-';
                    repairSpot(x - 1, y);
                    repairSpot(x + 1, y);
                }
                if (Boolean.TRUE.equals(directions[3])) {
                    line[x] = '7';
                    repairSpot(x - 1, y);
                    repairSpot(x, y + 1);
                }
            } else if (Boolean.TRUE.equals(directions[1])) {
                if (Boolean.TRUE.equals(directions[2])) {
                    line[x] = 'L';
                    repairSpot(x + 1, y);
                    repairSpot(x, y - 1);
                }
                if (Boolean.TRUE.equals(directions[3])) {
                    line[x] = '|';
                    repairSpot(x, y - 1);
                    repairSpot(x, y + 1);
                }
            } else if (Boolean.TRUE.equals(directions[2])) {
                if (Boolean.TRUE.equals(directions[3])) {
                    line[x] = 'F';
                    repairSpot(x + 1, y);
                    repairSpot(x, y + 1);
                }
            }
        } else if (falseCount == 2) {
            if (Boolean.TRUE.equals(directions[0]) || directions[0] == null) {
                if (Boolean.TRUE.equals(directions[1]) || directions[1] == null) {
                    line[x] = 'J';
                    repairSpot(x - 1, y);
                    repairSpot(x, y - 1);
                }
                if (Boolean.TRUE.equals(directions[2]) || directions[2] == null) {
                    line[x] = '-';
                    repairSpot(x - 1, y);
                    repairSpot(x + 1, y);
                }
                if (Boolean.TRUE.equals(directions[3]) || directions[3] == null) {
                    line[x] = '7';
                    repairSpot(x - 1, y);
                    repairSpot(x, y + 1);
                }
            } else if (Boolean.TRUE.equals(directions[1]) || directions[1] == null) {
                if (Boolean.TRUE.equals(directions[2]) || directions[2] == null) {
                    line[x] = 'L';
                    repairSpot(x + 1, y);
                    repairSpot(x, y - 1);
                }
                if (Boolean.TRUE.equals(directions[3]) || directions[3] == null) {
                    line[x] = '|';
                    repairSpot(x, y - 1);
                    repairSpot(x, y + 1);
                }
            } else if (Boolean.TRUE.equals(directions[2]) || directions[2] == null) {
                if (Boolean.TRUE.equals(directions[3]) || directions[3] == null) {
                    line[x] = 'F';
                    repairSpot(x + 1, y);
                    repairSpot(x, y + 1);
                }
            }
        }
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
