package shapes;

public interface Shape
{
    /**
     * Връща името на типа фигура (например "rectangle", "circle").
     *
     * @return име на фигурата
     */
    String getType();

    /**
     * Транслира фигурата по осите X и Y.
     *
     * @param dx преместване по хоризонтала
     * @param dy преместване по вертикала
     */
    void translate(double dx, double dy);

    /**
     * Проверява дали фигурата се съдържа изцяло в зададен правоъгълник.
     *
     * @param x X координата на горния ляв ъгъл на региона
     * @param y Y координата на горния ляв ъгъл на региона
     * @param width широчина на региона
     * @param height височина на региона
     * @return {@code true}, ако фигурата е изцяло вътре
     */
    boolean isInsideRectangle(double x, double y, double width, double height);

    /**
     * Проверява дали фигурата се съдържа изцяло в зададен кръг.
     *
     * @param cx X координата на центъра на кръга
     * @param cy Y координата на центъра на кръга
     * @param r радиус на кръга
     * @return {@code true}, ако фигурата е изцяло вътре
     */
    boolean isInsideCircle(double cx, double cy, double r);

    /**
     * Генерира SVG таг за запис във файл.
     *
     * @return валиден SVG ред за фигурата
     */
    String toSvg();

    /**
     * Форматира фигурата за конзолната команда {@code print}.
     *
     * @return текстово представяне на фигурата
     */
    String toPrintString();
}
