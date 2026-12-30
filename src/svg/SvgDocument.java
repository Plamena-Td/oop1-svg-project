package svg;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import shapes.Circle;
import shapes.Line;
import shapes.Rectangle;
import shapes.Shape;

/**
 * Управлява зареждането и записа на поддържаните базови SVG фигури в паметта.
 */

public class SvgDocument
{
    private final List<Shape> shapes = new ArrayList<>();

    /**
     * Зарежда фигурите от зададен SVG файл и затваря файла след прочитане.
     * Ако файлът не съществува, започва с празен списък от фигури.
     *
     * @param filePath път до SVG файла
     * @throws Exception при грешка при четене или невалиден XML/SVG формат
     */
    public void loadFromFile(String filePath) throws Exception {
        shapes.clear();
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(file);
        doc.getDocumentElement().normalize();

        NodeList allNodes = doc.getElementsByTagName("*");
        for (int i = 0; i < allNodes.getLength(); i++) {
            Node node = allNodes.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            Element el = (Element) node;
            String tag = el.getTagName().toLowerCase(Locale.ROOT);

            switch (tag) {
                case "rect":
                    shapes.add(parseRectangle(el));
                    break;
                case "circle":
                    shapes.add(parseCircle(el));
                    break;
                case "line":
                    shapes.add(parseLine(el));
                    break;
                default:
                    // Останалите SVG елементи се игнорират съгласно заданието
                    break;
            }
        }
    }

    /**
     * Записва текущите фигури във валиден SVG файл.
     *
     * @param filePath целеви път на файла
     * @throws IOException при проблем при запис на диска
     */
    public void saveToFile(String filePath) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" standalone=\"no\"?>\n");
        sb.append("<!DOCTYPE svg PUBLIC \"-//W3C//DTD SVG 1.1//EN\" ")
                .append("\"http://www.w3.org/Graphics/SVG/1.1/DTD/svg11.dtd\">\n");
        sb.append("<svg>\n");

        for (Shape shape : shapes) {
            sb.append("  ").append(shape.toSvg()).append("\n");
        }

        sb.append("</svg>\n");
        Files.writeString(Path.of(filePath), sb.toString(), StandardCharsets.UTF_8);
    }

    /**
     * Връща списък с текущите фигури само за четене.
     *
     * @return списък от фигури
     */
    public List<Shape> getShapes() {
        return Collections.unmodifiableList(shapes);
    }

    /**
     * Добавя нова фигура в края на списъка.
     *
     * @param shape фигура за добавяне
     */
    public void addShape(Shape shape) {
        shapes.add(shape);
    }

    /**
     * Премахва фигура по 1-базиран пореден номер.
     *
     * @param indexOneBased пореден номер (1, 2, 3...)
     * @return премахнатата фигура или {@code null}, ако номерът е невалиден
     */
    public Shape removeShapeByIndex(int indexOneBased) {
        if (indexOneBased < 1 || indexOneBased > shapes.size()) {
            return null;
        }
        return shapes.remove(indexOneBased - 1);
    }

    private Rectangle parseRectangle(Element el) {
        double x = parseDoubleAttr(el, "x", 0.0);
        double y = parseDoubleAttr(el, "y", 0.0);
        double width = parseDoubleAttr(el, "width", 0.0);
        double height = parseDoubleAttr(el, "height", 0.0);
        String fill = getAttrOrDefault(el, "fill", "black");
        return new Rectangle(x, y, width, height, fill);
    }

    private Circle parseCircle(Element el) {
        double cx = parseDoubleAttr(el, "cx", 0.0);
        double cy = parseDoubleAttr(el, "cy", 0.0);
        double r = parseDoubleAttr(el, "r", 0.0);
        String fill = getAttrOrDefault(el, "fill", "black");
        return new Circle(cx, cy, r, fill);
    }

    private Line parseLine(Element el) {
        double x1 = parseDoubleAttr(el, "x1", 0.0);
        double y1 = parseDoubleAttr(el, "y1", 0.0);
        double x2 = parseDoubleAttr(el, "x2", 0.0);
        double y2 = parseDoubleAttr(el, "y2", 0.0);
        String color = el.hasAttribute("stroke")
                ? el.getAttribute("stroke")
                : getAttrOrDefault(el, "fill", "black");
        return new Line(x1, y1, x2, y2, color);
    }

    private double parseDoubleAttr(Element el, String attrName, double defaultValue) {
        if (!el.hasAttribute(attrName)) {
            return defaultValue;
        }
        return Double.parseDouble(el.getAttribute(attrName).trim());
    }

    private String getAttrOrDefault(Element el, String attrName, String defaultValue) {
        if (!el.hasAttribute(attrName) || el.getAttribute(attrName).isBlank()) {
            return defaultValue;
        }
        return el.getAttribute(attrName).trim();
    }

    /**
     * Изчиства заредените фигури от паметта при затваряне на документа.
     */

    public void loadFromFileSilentClear()
    {
        shapes.clear();
    }
}
