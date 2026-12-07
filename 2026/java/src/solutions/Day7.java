package solutions;

import utils.FileIO;
import utils.Point;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day7 {

    private static final HashMap<String, Point> direct = new HashMap<>();
    private static HashMap<String, List<String[]>> translated = new HashMap<>();
    private static final HashMap<String, List<String[]>> between = new HashMap<>();
    private static final HashMap<String, List<String[]>> extrapolate = new HashMap<>();

    private static final List<String> translateLines = new ArrayList<>();
    private static final List<String> betweenLines = new ArrayList<>();

    private static final Pattern exact = Pattern.compile("([A-Z]+) is at ([0-9]+),([0-9]+)");
    private static final Pattern offset = Pattern.compile("([A-Z]+) is (-?[0-9]+),(-?[0-9]+) from ([A-Z]+)");
    private static final Pattern trapped = Pattern.compile("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)");

    public static void main() {

        String fileLocation = "resources/day7_input.txt";
//        String fileLocation = UserIO.getStringFromUser("\nPlease provide a location for our data");
        List<String> lines = FileIO.extractData(fileLocation);

        createShovelMap(lines);

        int j = 3;

        Point shovel = simpleRecursivePointFinder("SHOVEL");
        Point barrel = smartRecursivePointFinder("X");

        IO.println(String.format("""
                
                SHOVEL is at %s
                X is at %s
                """, shovel, barrel));
    }
    private static void createShovelMap(List<String> lines) {
        for (String line: lines) {
            line = line.replaceAll("[+]", "");

            Matcher m = exact.matcher(line);
            if (m.find()) {
                String name = m.group(1);
                int x = Integer.parseInt(m.group(2));
                int y = Integer.parseInt(m.group(3));
                direct.put(name, new Point(x, y));
                continue;
            }

            m = offset.matcher(line);
            if (m.find()) {
                String name = m.group(1);
                String moveX = m.group(2);
                String moveY = m.group(3);
                String base = m.group(4);
                if (!translated.containsKey(name)) translated.put(name, new ArrayList<>());
                translated.get(name).add(new String[]{base, moveX + "," + moveY});
                translateLines.add(line);
                continue;
            }

            m = trapped.matcher(line);
            if (m.find()) {
                String middle = m.group(1);
                String left = m.group(2);
                String right = m.group(3);
                if (!between.containsKey(middle)) between.put(middle, new ArrayList<>());
                between.get(middle).add(new String[]{left, right});
                if (!extrapolate.containsKey(left)) extrapolate.put(left, new ArrayList<>());
                extrapolate.get(left).add(new String[]{right, middle});
                if (!extrapolate.containsKey(right)) extrapolate.put(right, new ArrayList<>());
                extrapolate.get(right).add(new String[]{left, middle});
                betweenLines.add(line);
                continue;
            }

            IO.println("Err, could not parse " + line);

        }
    }

    private static Point smartRecursivePointFinder(String target) {
        Point p = null;
        int danger = 0;
        int count = 1;
        while (p == null) {
            if (danger == 10) {
                IO.println("Aborting smart search because of repeated stagnation, successful runs: " + (count - 1));
                break;
            }
            int i = direct.size();

            HashMap<String, List<String[]>> newTranslated = new HashMap<>();
            for (String k: translated.keySet()) {
                for (String[] data: translated.get(k)) {
                    String[] nums = data[1].split(",");
                    String[] newNums = new String[2];
                    for (int j = 0; j < 2; j++) {
                        String n = nums[j];
                        if (n.contains("-")) n = n.replace("-", "");
                        else n = "-" + n;
                        newNums[j] = n;
                    }
                    if (!newTranslated.containsKey(data[0])) newTranslated.put(data[0], new ArrayList<>());
                    newTranslated.get(data[0]).add(new String[]{k, newNums[0] + "," + newNums[1]});
                }
            }
            translated = newTranslated;
            p = complexRecursivePointFinder(target, count % 2);

            if (i == direct.size()) danger++;
            else danger = 0;

            count++;
        }
        return p;
    }

    /**Simple because it is not smart enough for X :(
     * @param target target string
     * @return A Point(x,y) detailing target location
     */
    private static Point complexRecursivePointFinder(String target, int betweenRotation) {
        if (direct.containsKey(target)) return direct.get(target);

        if (translated.containsKey(target)) {
            for (String[] data: translated.get(target)) {
                Point base = complexRecursivePointFinder(data[0], betweenRotation);
                String[] move = data[1].split(",");
                if (base == null) continue;
                Point p = base.getTranslated(Integer.parseInt(move[0]), Integer.parseInt(move[1]));
                direct.put(target, p);
                return p;
            }
        }

        if (betweenRotation % 2 == 0 && between.containsKey(target)) {
            for (String[] data: between.get(target)) {
                Point left = complexRecursivePointFinder(data[0], betweenRotation);
                Point right = complexRecursivePointFinder(data[1], betweenRotation);
                if (left == null || right == null) continue;
                Point p = Point.getBetween(left, right);
                direct.put(target, p);
                return p;
            }
        }

        if (betweenRotation % 2 == 1 && extrapolate.containsKey(target)) {
            for (String[] data: extrapolate.get(target)) {
                Point inner = complexRecursivePointFinder(data[0], betweenRotation);
                Point outer = complexRecursivePointFinder(data[1], betweenRotation);
                if (inner == null || outer == null) continue;
                Point p = Point.extrapolateLine(outer, inner);
                direct.put(target, p);
                return p;
            }
        }

        return null;
    }

    /**Simple because it is not smart enough for X :(
     * @param target target string
     * @return A Point(x,y) detailing target location
     */
    private static Point simpleRecursivePointFinder(String target) {
        if (direct.containsKey(target)) return direct.get(target);

        if (translated.containsKey(target)) {
            for (String[] data: translated.get(target)) {
                Point base = simpleRecursivePointFinder(data[0]);
                String[] move = data[1].split(",");
                if (base == null) continue;
                Point p = base.getTranslated(Integer.parseInt(move[0]), Integer.parseInt(move[1]));
                direct.put(target, p);
                return p;
            }
        }

        if (between.containsKey(target)) {
            for (String[] data: between.get(target)) {
                Point left = simpleRecursivePointFinder(data[0]);
                Point right = simpleRecursivePointFinder(data[1]);
                if (left == null || right == null) continue;
                Point p = Point.getBetween(left, right);
                direct.put(target, p);
                return p;
            }
        }

        return null;
    }

    @Deprecated
    private static void pointPopulator() {
        boolean addedPoint = true;
        int j = 0;

        while (addedPoint) {
            addedPoint = runTranslationSweep() || runBetweenSweep();
            j++;
            IO.println(j);
            if (j > 100) IO.println("o_0");
            if (!addedPoint) IO.println("Stopped at j = " + j);
        }
    }

    @Deprecated
    private static boolean runBetweenSweep() {
        boolean addedPoint = false;
        for (String line: betweenLines) {
            Matcher m = trapped.matcher(line);

            if (!m.find()) IO.println("err between sweep: " + line);
            String middle = m.group(1);
            String left = m.group(2);
            String right = m.group(3);

            boolean hasLeft = direct.containsKey(left);
            boolean hasMiddle = direct.containsKey(middle);
            boolean hasRight = direct.containsKey(right);

            if (hasMiddle) {
                if (hasLeft && hasRight) continue;
                if (hasLeft) {
                    Point p = Point.extrapolateLine(direct.get(left), direct.get(middle));
                    direct.put(right, p);
                    addedPoint = true;
                } else if (hasRight) {
                    Point p = Point.getBetween(direct.get(right), direct.get(middle));
                    direct.put(left, p);
                    addedPoint = true;
                }
            } else if (hasLeft && hasRight) {
                Point p = Point.getBetween(direct.get(left), direct.get(right));
                direct.put(middle, p);
                addedPoint = true;
            }
        }
        if (!addedPoint) IO.println("No between");
        return addedPoint;
    }

    @Deprecated
    private static boolean runTranslationSweep() {
        boolean addedPoint = false;
        for (String line: translateLines) {
            Matcher m = offset.matcher(line);

            if (!m.find()) IO.println("err translation sweep: " + line);
            String name = m.group(1);
            String moveX = m.group(2);
            String moveY = m.group(3);
            String base = m.group(4);

            if (direct.containsKey(base) && !direct.containsKey(name)) {
                Point p = direct.get(base).getTranslated(Integer.parseInt(moveX), Integer.parseInt(moveY));
                direct.put(name, p);
                addedPoint = true;
            }

            if (direct.containsKey(name) && !direct.containsKey(base)) {
                Point p = direct.get(name).getTranslated(-1 * Integer.parseInt(moveX), -1 * Integer.parseInt(moveY));
                direct.put(base, p);
                addedPoint = true;
            }
        }
        if (!addedPoint) IO.println("No translation");
        return addedPoint;
    }

}
