package solutions;

import utils.FileIO;

import java.util.List;

public class Day9 {

    private char[][] map;

    public static void main() {

        String fileLocation = "resources/day9_input.txt";
//        String fileLocation = UserIO.getStringFromUser("\nPlease provide a location for our data");
        List<String> lines = FileIO.extractData(fileLocation);
        Day9 instance = init(lines);
        instance.repairGrid();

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

        boolean[] directions = {true, true, true, true}; // left, up, right, down

        if (x == 0 || map[y][x - 1] == '#' || map[y][x - 1] == 'J' || map[y][x - 1] == '7' || map[y][x - 1] == '|')
            directions[0] = false;
        if (y == 0 || map[y - 1][x] == '#' || map[y - 1][x] == 'J' || map[y - 1][x] == 'L')
            directions[1] = false;
        if (x == line.length - 1 || map[y][x + 1] == '#' || map[y][x + 1] == 'F' || map[y][x + 1] == 'L' || map[y][x + 1] == '|')
            directions[2] = false;
        if (y == map.length - 1 || map[y + 1][x] == '#' || map[y + 1][x] == 'F' || map[y + 1][x] == '7')
            directions[3] = false;

        int count = 0;
        for (boolean p : directions) if (p) count++;
        if (count != 2) {
            if (count < 2) IO.println(String.format("Dead connection found at (%d, %d)", x + 1, y + 1));
            return;
        }

        if (directions[0]) {
            if (directions[1]) {
                line[x] = 'J';
                repairSpot(x - 1, y);
                repairSpot(x, y - 1);
            }
            if (directions[2]) {
                line[x] = '-';
                repairSpot(x - 1, y);
                repairSpot(x + 1, y);
            }
            if (directions[3]) {
                line[x] = '7';
                repairSpot(x - 1, y);
                repairSpot(x, y + 1);
            }
        } else if (directions[1]) {
            if (directions[2]) {
                line[x] = 'L';
                repairSpot(x + 1, y);
                repairSpot(x, y - 1);
            }
            if (directions[3]) {
                line[x] = '|';
                repairSpot(x, y - 1);
                repairSpot(x, y + 1);
            }
        } else if (directions[2]) {
            if (directions[3]) {
                line[x] = 'F';
                repairSpot(x + 1, y);
                repairSpot(x, y + 1);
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
