package solutions;

import utils.UserIO;

import java.util.HashMap;
import java.util.List;

public class Day4 {

    public static void main() {

//        String fileLocation = "resources/day4_input.txt";
        String fileLocation = UserIO.getStringFromUser("\nPlease provide a location for our data");
        List<String> lines = utils.FileIO.extractData(fileLocation);

        int countSeparate = findTotalMinimalCost(lines);
        int countTotal = findMinimalCost(String.join("", lines));

        IO.println(String.format("""
                
                Minimal cost is %d for loose codes
                Minimal cost is %d for connected code
                """, countSeparate, countTotal));
    }

    private static int findMinimalCost(String line) {
        char[] chars = line.toCharArray();
        int length = chars.length;

        for (int n = 1; n <= length; n++) {
            HashMap<Integer, Character> map = new HashMap<>();
            boolean broken = false;

            for (int i = 0; i < length; i++) {
                char c = chars[i];
                if (c == '?') continue;

                int frac = i % n;
                if (map.containsKey(frac) && map.get(frac) != c) {
                    broken = true;
                    break;
                } else map.put(frac, c);
            }

            if (broken) continue;

            return n;
        }

        return -1;
    }

    private static int findTotalMinimalCost(List<String> lines) {
        int count = 0;

        for (String line: lines) {
            count += findMinimalCost(line);
        }

        return count;
    }

}
