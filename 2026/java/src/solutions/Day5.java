package solutions;

import utils.UserIO;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class Day5 {

    public static void main() {

//        String fileLocation = "resources/day5_input.txt";
        String fileLocation = UserIO.getStringFromUser("\nPlease provide a location for our data");
        String line = utils.FileIO.extractData(fileLocation).getFirst();
        int[] count = processData(line);
        IO.println(String.format("""
                
                With 3 presses you get the cumulative value %d
                The cumulative value of all possible numbers is %s
                """, count[0], count[1]));
    }

    private static int[] processData(String line) {
        String[] blocks = line.split(" ");
        HashMap<String, Set<Integer>> operations = new HashMap<>();
        HashMap<Integer, Integer> swaps = new HashMap<>();

        for (String s: blocks) {
            s = s.substring(1, s.length() - 1);

            if (s.startsWith("*")) {
                if (!operations.containsKey("mul")) operations.put("mul", new HashSet<>());
                operations.get("mul").add(Integer.parseInt(s.substring(1)));
            } else if (s.startsWith("/")) {
                if (!operations.containsKey("div")) operations.put("div", new HashSet<>());
                operations.get("div").add(Integer.parseInt(s.substring(1)));
            } else if (s.equals("oct")) {
                if (!operations.containsKey("morph")) operations.put("morph", new HashSet<>());
                operations.get("morph").add(8);
            } else if (s.equals("bksp")) {
                if (!operations.containsKey("div")) operations.put("div", new HashSet<>());
                operations.get("div").add(10);
            } else if (s.matches("[0-9]*")) {
                if (!operations.containsKey("shift")) operations.put("shift", new HashSet<>());
                operations.get("shift").add(Integer.parseInt(s));
            } else if (s.contains("->")) {
                String[] nums = s.split("->");
                swaps.put(Integer.parseInt(nums[0]), Integer.parseInt(nums[1]));
            }
        }

        Set<Integer> gen0 = new HashSet<>(); gen0.add(0);
        Set<Integer> oldGen;
        Set<Integer> newGen = gen0;
        Set<Integer> result = new HashSet<>(gen0);

        for(int i = 0; i < 1000; i++) {
            if (i == 3) gen0 = new HashSet<>(result);
            oldGen = newGen;
            newGen = permutateSet(oldGen, operations, swaps);
            newGen.removeAll(oldGen);
            Set<Integer> check = new HashSet<>(newGen);
            check.addAll(result);

            if (result.equals(check)) break;
            else {
                newGen.removeAll(result);
                result.addAll(check);
            }
        }

        int count1 = 0;
        for (int i: gen0) {
            count1 += i;
        }

        int count2 = 0;
        for (int i: result) {
            if (i > 9999) IO.println("Alert: " + i);
            count2 += i;
        }

        return new int[]{count1, count2};
    }

    private static Set<Integer> permutateSet(Set<Integer> base, HashMap<String, Set<Integer>> operations, HashMap<Integer, Integer> swaps) {
        Set<Integer> result = new HashSet<>();

        for (int i: base) {
            for (String s: operations.keySet()) {
                Set<Integer> operands = operations.get(s);
                for (int o: operands) {
                    if (s.equals("mul")) result.add(i * o > 9999 ? 0 : i * o);
                    if (s.equals("div")) result.add(i / o);
                    if (s.equals("shift")) result.add(i > 999 ? 0 : i * 10 + o);
                    if (s.equals("morph")) {
                        if (o == 8) result.add(i > 4095 ? 0 : Integer.parseInt(Integer.toOctalString(i)));
                        else IO.println("morph with unknown base: " + o);
                    }
                }
            }

            for (int k: swaps.keySet()) {
                int v = swaps.get(k);
                String s = Integer.toString(i);
                s = s.replaceAll(Integer.toString(k), Integer.toString(v));
                result.add(Integer.parseInt(s));
            }
        }

        return result;
    }

}
