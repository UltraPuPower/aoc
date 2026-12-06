package solutions;

import java.util.*;

public class Day6 {

    public static void main() {

        String fileLocation = "resources/day6_input.txt";
//        String fileLocation = UserIO.getStringFromUser("\nPlease provide a location for our data");
        List<String> lines = utils.FileIO.extractData(fileLocation);
        HashMap<Integer, Set<Integer>> mapping = mapData(lines);
        int middle = findCenterValue(mapping);
        var square = fillSquare(mapping);

        IO.println(String.format("""
                
                The middle value of our square is %d
                """, middle));
    }

    private static HashMap<Integer, Set<Integer>> mapData(List<String> lines) {
        HashMap<Integer, Set<Integer>> mapping = new HashMap<>();

        for (String line: lines) {
            String[] keyValue = line.split("-");
            int key = Integer.parseInt(keyValue[0]);
            String[] values = keyValue[1].split(",");
            for (String v: values) {
                int vInt = Integer.parseInt(v);

                if (!mapping.containsKey(key)) mapping.put(key, new HashSet<>());
                if (!mapping.containsKey(vInt)) mapping.put(vInt, new HashSet<>());

                mapping.get(key).add(vInt);
                mapping.get(vInt).add(key);
            }
        }

        return mapping;
    }

    private static int[][] fillSquare(HashMap<Integer, Set<Integer>> mapping) {
        double r = Math.sqrt(mapping.size());
        if (r % 1.0 != 0) IO.println("Invalid square: " + r); // Just to be sure you know :)
        int rib = (int) r;

        int[][] lights = new int[rib][rib];
        List<Integer> corners = new ArrayList<>();

        for (int k: mapping.keySet()) if (mapping.get(k).size() <= 2) corners.add(k);

        if (corners.size() != 4) IO.println("Invalid corners: " + corners);

        lights[0][0] = corners.getFirst();

        for (int i = 0; i < rib; i++) {
            if (i == rib - 1) break;
            int diagonal = lights[i][i];

            Set<Integer> adjacent = new HashSet<>(mapping.get(diagonal));
            if (adjacent.size() == 4) {
                int prevDiagonal = lights[i-1][i-1];
                Set<Integer> prevAdjacent = mapping.get(prevDiagonal);
                adjacent.removeAll(prevAdjacent);
            }

            if (adjacent.size() != 2) IO.println("Wrong adjacent at i = " + i);

            List<Integer> stripe = adjacent.stream().toList();
            int right = stripe.get(0);
            int down = stripe.get(1);

            Set<Integer> rightAdjacent = new HashSet<>(mapping.get(right));
            Set<Integer> downAdjacent = mapping.get(down);

            rightAdjacent.retainAll(downAdjacent);
            rightAdjacent.remove(diagonal);

            if (rightAdjacent.size() != 1) IO.println("No single adjacent at i = " + i + " Set: ");

            int newDiagonal = rightAdjacent.stream().toList().getFirst();

            lights[i+1][i+1] = newDiagonal;
        }

        /*
        * We now have the diagonal of our square. It might not be properly rotated, but the values are correct
        * Since the rotation is unknown, for our top left corner, lights[0][0], we can actually guess what light[0][0]
        * is supposed to be, since if we guess wrong out of the 2, all we do is rotate our square, which is fine,
        * as we recover rotation later with known coordinates.
        *
        * Now lets get coding
        * */

        List<Integer> adjacentToLeftCorner = mapping.get(corners.getFirst()).stream().toList();
        lights[0][1] = adjacentToLeftCorner.get(0);
        lights[1][0] = adjacentToLeftCorner.get(1);

        // save these for rotations
        int xOf1;
        int yOf1;

        for (int x = 2; x < rib; x++) {
            for (int y = 0; y < x; y++) {
                int left = lights[y][x - 1];
                Set<Integer> neighborsOfLeft = new HashSet<>(mapping.get(left));

                if (y == 0) {
                    int leftLeft = lights[y][x - 2];
                    neighborsOfLeft.remove(leftLeft);
                    int leftDown = lights[y + 1][x - 1];
                    neighborsOfLeft.remove(leftDown);
                } else {
                    int up = lights[y - 1][x];
                    Set<Integer> neighborsOfUp = mapping.get(up);
                    neighborsOfLeft.retainAll(neighborsOfUp);
                    neighborsOfLeft.remove(lights[y - 1][x - 1]);
                }

                if (neighborsOfLeft.size() != 1) IO.println(String.format("Populating went wrong at (%d; %d) with left neighbors of %s", x, y, neighborsOfLeft));

                int newValue = neighborsOfLeft.stream().toList().getFirst();
                if (newValue == 1) {xOf1 = x; yOf1 = y;}
                lights[y][x] = newValue;
            }
        }

        for (int y = 2; y < rib; y++) {
            for (int x = 0; x < y; x++) {
                int up = lights[x][y - 1];
                Set<Integer> neighborsOfUp = new HashSet<>(mapping.get(up));

                if (x == 0) {
                    int upUp = lights[x][y - 2];
                    neighborsOfUp.remove(upUp);
                    int upRight = lights[x + 1][y - 1];
                    neighborsOfUp.remove(upRight);
                } else {
                    int left = lights[x - 1][y];
                    Set<Integer> neighborsOfLeft = mapping.get(left);
                    neighborsOfUp.retainAll(neighborsOfLeft);
                    neighborsOfUp.remove(lights[x - 1][y - 1]);
                }

                if (neighborsOfUp.size() != 1) IO.println(String.format("Populating went wrong at (%d; %d) with left neighbors of %s", y, x, neighborsOfUp));

                int newValue = neighborsOfUp.stream().toList().getFirst();
                if (newValue == 1) {xOf1 = x; yOf1 = y;}
                lights[y][x] = newValue;
            }
        }

        return lights;
    }

    private static int findCenterValue(HashMap<Integer, Set<Integer>> mapping) {
        double r = Math.sqrt(mapping.size());
        if (r % 1.0 != 0) IO.println("Invalid square: " + r); // Just to be sure you know :)
        int rib = (int) r;

        int[][] lights = new int[rib][rib];
        List<Integer> corners = new ArrayList<>();

        for (int k: mapping.keySet()) if (mapping.get(k).size() <= 2) corners.add(k);

        if (corners.size() != 4) IO.println("Invalid corners: " + corners);

        lights[0][0] = corners.getFirst();

        for (int i = 0; i < rib; i++) {
            if (i == rib - 1) break;
            int diagonal = lights[i][i];

            Set<Integer> adjacent = new HashSet<>(mapping.get(diagonal));
            if (adjacent.size() == 4) {
                int prevDiagonal = lights[i-1][i-1];
                Set<Integer> prevAdjacent = mapping.get(prevDiagonal);
                adjacent.removeAll(prevAdjacent);
            }

            if (adjacent.size() != 2) IO.println("Wrong adjacent at i = " + i);

            List<Integer> stripe = adjacent.stream().toList();
            int left = stripe.get(0);
            int below = stripe.get(1);

            Set<Integer> leftAdjacent = new HashSet<>(mapping.get(left));
            Set<Integer> belowAdjacent = mapping.get(below);

            leftAdjacent.retainAll(belowAdjacent);
            leftAdjacent.remove(diagonal);

            if (leftAdjacent.size() != 1) IO.println("No single adjacent at i = " + i + " Set: ");

            int newDiagonal = leftAdjacent.stream().toList().getFirst();

            lights[i+1][i+1] = newDiagonal;
        }

        int middle = rib / 2;
        return lights[middle][middle];
    }

}
