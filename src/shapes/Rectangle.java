package shapes;

public class Rectangle implements Shape
{
    private double x;
    private double y;
    private double width;
    private double height;
    private String fill;

    /**
     * Създава нов правоъгълник.
     *
     * @param x X координата на горния ляв ъгъл
     * @param y Y координата на горния ляв ъгъл
     * @param width широчина
     * @param height височина
     * @param fill цвят на запълване
     */
    public Rectangle(double x, double y, double width, double height, String fill) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.fill = fill;
    }

    @Override
    public String getType() {
        return "rectangle";
    }

    @Override
    public void translate(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }

    @Override
    public boolean isInsideRectangle(double rx, double ry, double rWidth, double rHeight) {
        return this.x >= rx
                && this.y >= ry
                && (this.x + this.width) <= (rx + rWidth)
                && (this.y + this.height) <= (ry + rHeight);
    }

    @Override
    public boolean isInsideCircle(double cx, double cy, double r) {
        double[][] corners = {
                {x, y},
                {x + width, y},
                {x, y + height},
                {x + width, y + height}
        };
        double rSquared = r * r;
        for (double[] corner : corners) {
            double dx = corner[0] - cx;
            double dy = corner[1] - cy;
            if ((dx * dx + dy * dy) > rSquared) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toSvg() {
        return String.format(java.util.Locale.US,
                "<rect x=\"%s\" y=\"%s\" width=\"%s\" height=\"%s\" fill=\"%s\" />",
                formatNum(x), formatNum(y), formatNum(width), formatNum(height), fill);
    }

    @Override
    public String toPrintString() {
        return String.format(java.util.Locale.US,
                "rectangle %s %s %s %s %s",
                formatNum(x), formatNum(y), formatNum(width), formatNum(height), fill);
    }

    private String formatNum(double value) {
        if (value == (long) value) {
            return Long.toString((long) value);
        }
        return Double.toString(value);
    }
}
