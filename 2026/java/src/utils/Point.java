package utils;

@Deprecated
public record Point(int x, int y) {

    private static int counter = 0;

    public Point(int x, int y) {
        this.x = x;
        this.y = y;
        counter++;
    }

    public static int getCounter() {
        return counter;
    }

}
