package solutions;

import utils.Numbers;
import utils.Point;
import utils.UserIO;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Day3 {

    public static void main() {

//        String fileLocation = "resources/day3_input.txt";
        String fileLocation = UserIO.getStringFromUser("\nPlease provide a location for our data");
        List<String> lines = utils.FileIO.extractData(fileLocation);

//        Point[][] mapping = createMapping(lines);
//        int count = countMapSquares(mapping, true);
//        IO.println("Count: " + count);

        IO.println(String.format("""
                
                Part 1: Straight Count: %d
                Part 2: Diagonal Count: %d
                """, cursedSquareFinder(lines), cursedRhombusFinder(lines)));
    }

    private static int cursedSquareFinder(List<String> lines) {
        char[] chars = String.join("", lines).toCharArray();
        int count = 0;
        int rib = lines.size();

        for (int i = 0; i < chars.length; i++) {
            char c1 = chars[i];
            if (c1 == '.') continue;

            int y1 = i / rib;

            for (int j = i + 1; j < (y1 + 1) * rib; j++) {
                char c2 = chars[j];
                if (c2 == '.') continue;

                int dX = j - i;

                if (i + dX * rib >= chars.length) continue;
                char c3 = chars[i + dX * rib];
                if (c3 == '.') continue;

                if (j + dX * rib >= chars.length) continue;
                char c4 = chars[j + dX * rib];
                if (c4 == '.') continue;
                count++;
            }

        }

        return count;
    }

    private static int cursedRhombusFinder(List<String> lines) {
        char[] chars = String.join("", lines).toCharArray();
        int count = 0;
        int rib = lines.size();

        for (int i = 0; i < chars.length; i++) {
            char c1 = chars[i];
            if (c1 == '.') continue;

            int x1 = i % rib;
            int y1 = i / rib;

            for (int j = i; j < chars.length; j += rib) {
                for (int k = j + 1; k % rib != 0; k++) {
                    int x2 = k % rib;
                    int y2 = k / rib;

                    if (k >= chars.length) continue;
                    char c2 = chars[k];
                    if (c2 == '.') continue;

                    int dX = x2 - x1;
                    int dY = y2 - y1;

                    int x3 = x1 - dY;
                    int y3 = y1 + dX;
                    int i3 = x3 + y3 * rib;
                    if (x3 < 0 || y3 < 0|| i3 >= chars.length) continue;
                    char c3 = chars[i3];
                    if (c3 == '.') continue;

                    int x4 = x3 + dX;
                    int y4 = y3 + dY;
                    int i4 = x4 + y4 * rib;
                    if (x4 < 0 || y4 < 0|| i4 >= chars.length) continue;
                    char c4 = chars[i4];
                    if (c4 == '.') continue;
                    count++;
                }
            }

        }

        return count;
    }

    @Deprecated
    private static Point[][] createMapping(List<String> lines) {
        int rib = lines.size();
        Point[][] mapping = new Point[rib][rib];

        String line;
        char[] chars;

        for (int y = 0; y < rib; y++) {
            line = lines.get(y);
            chars = line.toCharArray();

            for (int x = 0; x < rib; x++) {
                mapping[y][x] = chars[x] == '#' ? new Point(x, y) : null;
            }
        }

//        IO.println("Created " + Point.getCounter() + " points");

        return mapping;
    }

    @Deprecated
    private static int countMapSquares(Point[][] mapping, boolean onlyStraight) {
        int count = 0;
        int rib = mapping.length;

        Point[] line;
        List<Point> points;
        int pCount;

        Point p;
        int x;
        int y;

        int y_bl;
        int dRib;

        List<Integer> divX;
        List<Integer> divY;
        int curX;
        int curY;
        int invX;
        int invY;

        boolean brake;

        for (int y_map = 0; y_map < rib - 1; y_map++) { // -1 because rib is length
            line = mapping[y_map];
            points = Arrays.stream(line).filter(Objects::nonNull).toList(); // get all points in this line
            pCount = points.size();

//            IO.println(String.format("Current y: %d", y_map));

            if (!onlyStraight) { // angled squares
                for (int i = 0; i < pCount; i++) {
                    p = points.get(i);
                    x = p.x();
                    y = p.y();

                    invX = rib - 1 - x;
                    invY = rib - 1 - y;

                    divX = Numbers.findAllDivisors(invX);
                    divY = Numbers.findAllDivisors(invY);

                    for (int vY = 0; vY < invY; vY++) { // vX is n - 1 here
                        brake = false;
                        for (int divisor: divX) {
                            if (brake) continue;
                            if (!(vY % divisor == 0)) {
                                if (divisor >= vY) brake = true;
                                continue;
                            }

                            curX = invX / divisor;
                            curY = vY / divisor;

                            if (curY >= rib) continue;
                            p = mapping[y + curY][x + curX];
                            if (Objects.isNull(p)) continue;

                            try {
                                p = mapping[y + curX][x - curY];
                                if (Objects.isNull(p)) continue;

                                p = mapping[y + curY + curX][x + curX - curY];
                                if (Objects.isNull(p)) continue;
                                count++;
                            } catch (IndexOutOfBoundsException ignored) {}
                        }
                    }

                    for (int vX = invX; vX > 0; vX--) { // vY is n - 1 here
                        brake = false;
                        for (int divisor: divY) {
                            if (brake) continue;
                            if (!(vX % divisor == 0)) {
                                if (divisor >= vX) brake = true;
                                continue;
                            }

                            curX = vX / divisor;
                            curY = invY / divisor;

                            if (curY >= rib) continue;
                            p = mapping[y + curY][x + curX];
                            if (Objects.isNull(p)) continue;

                            try {
                                p = mapping[y + curX][x - curY];
                                if (Objects.isNull(p)) continue;

                                p = mapping[y + curY + curX][x + curX - curY];
                                if (Objects.isNull(p)) continue;
                                count++;
                            } catch (IndexOutOfBoundsException ignored) {}
                        }
                    }


                }
            }

            if (pCount > 1){ // "normal" squares
                for (int i = 0; i < pCount - 1; i++) { // -1 because the last point can't be a top left of a square
                    p = points.get(i);
                    x = p.x();
                    y = p.y();

                    for (int j = i + 1; j < pCount; j++) {
                        p = points.get(j);
                        dRib = p.x() - x;
                        y_bl = y + dRib;

                        if (y_bl >= rib) continue;

                        p = mapping[y_bl][x];
                        if (Objects.isNull(p)) continue;

                        p = mapping[y_bl][x +dRib];
                        if (Objects.isNull(p)) continue;
                        count++;
                    }
                }
            }
//            IO.println(String.format("Current count: %d\n", count));
        }

        return count; // 366 for the map with only straight squares
    }

}
