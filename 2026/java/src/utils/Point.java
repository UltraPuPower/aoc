package utils;

public record Point(int x, int y) {

    public Point getTranslated(int dx, int dy) {
        return new Point(x + dx, y + dy);
    }

    public static Point getBetween(Point p, Point q) {
        return new Point((p.x + q.x) / 2, (p.y + q.y) / 2);
    }

    public static Point extrapolateLine(Point outer, Point inner) {
        return new Point(2 * inner.x - outer.x, 2 * inner.y - outer.x);
    }

    public String toString() {
        return String.format("Point(%d; %d)", x, y);
    }

}
