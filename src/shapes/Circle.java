package shapes;
import java.util.Locale;

public class Circle implements Shape
{
    private double cx;
    private double cy;
    private double r;
    private String fill;

    /**
     * Създава нов кръг.
     *
     * @param cx   X координата на центъра
     * @param cy   Y координата на центъра
     * @param r    радиус на кръга
     * @param fill цвят на запълване
     */
    public Circle(double cx, double cy, double r, String fill) {
        this.cx = cx;
        this.cy = cy;
        this.r = r;
        this.fill = fill;
    }

    @Override
    public String getType() {
        return "circle";
    }

    @Override
    public void translate(double dx, double dy) {
        this.cx += dx;
        this.cy += dy;
    }

    @Override
    public boolean isInsideRectangle(double rx, double ry, double rWidth, double rHeight) {
        return (this.cx - this.r) >= rx
                && (this.cy - this.r) >= ry
                && (this.cx + this.r) <= (rx + rWidth)
                && (this.cy + this.r) <= (ry + rHeight);
    }

    @Override
    public boolean isInsideCircle(double targetCx, double targetCy, double targetR) {
        double dx = this.cx - targetCx;
        double dy = this.cy - targetCy;
        double distance = Math.hypot(dx, dy);
        return (distance + this.r) <= targetR;
    }

    @Override
    public String toSvg() {
        return String.format(Locale.US,
                "<circle cx=\"%s\" cy=\"%s\" r=\"%s\" fill=\"%s\" />",
                formatNum(cx), formatNum(cy), formatNum(r), fill);
    }

    @Override
    public String toPrintString() {
        return String.format(Locale.US,
                "circle %s %s %s %s",
                formatNum(cx), formatNum(cy), formatNum(r), fill);
    }

    private String formatNum(double value) {
        if (value == (long) value) {
            return Long.toString((long) value);
        }
        return Double.toString(value);
    }
}
