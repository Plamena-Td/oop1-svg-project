package shapes;
import java.util.Locale;

public class Line implements Shape
{
    private double x1;
    private double y1;
    private double x2;
    private double y2;
    private String stroke;

    /**
     * Създава нова линия между две точки.
     *
     * @param x1     X координата на началната точка
     * @param y1     Y координата на началната точка
     * @param x2     X координата на крайната точка
     * @param y2     Y координата на крайната точка
     * @param stroke цвят на линията
     */
    public Line(double x1, double y1, double x2, double y2, String stroke) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.stroke = stroke;
    }

    @Override
    public String getType() {
        return "line";
    }

    @Override
    public void translate(double dx, double dy) {
        this.x1 += dx;
        this.y1 += dy;
        this.x2 += dx;
        this.y2 += dy;
    }

    @Override
    public boolean isInsideRectangle(double rx, double ry, double rWidth, double rHeight) {
        boolean p1Inside = x1 >= rx && y1 >= ry && x1 <= (rx + rWidth) && y1 <= (ry + rHeight);
        boolean p2Inside = x2 >= rx && y2 >= ry && x2 <= (rx + rWidth) && y2 <= (ry + rHeight);
        return p1Inside && p2Inside;
    }

    @Override
    public boolean isInsideCircle(double cx, double cy, double r) {
        double rSquared = r * r;
        double d1Sq = (x1 - cx) * (x1 - cx) + (y1 - cy) * (y1 - cy);
        double d2Sq = (x2 - cx) * (x2 - cx) + (y2 - cy) * (y2 - cy);
        return d1Sq <= rSquared && d2Sq <= rSquared;
    }

    @Override
    public String toSvg() {
        return String.format(Locale.US,
                "<line x1=\"%s\" y1=\"%s\" x2=\"%s\" y2=\"%s\" stroke=\"%s\" />",
                formatNum(x1), formatNum(y1), formatNum(x2), formatNum(y2), stroke);
    }

    @Override
    public String toPrintString() {
        return String.format(Locale.US,
                "line %s %s %s %s %s",
                formatNum(x1), formatNum(y1), formatNum(x2), formatNum(y2), stroke);
    }

    private String formatNum(double value) {
        if (value == (long) value) {
            return Long.toString((long) value);
        }
        return Double.toString(value);
    }
}
