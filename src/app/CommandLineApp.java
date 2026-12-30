package app;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import shapes.Circle;
import shapes.Line;
import shapes.Rectangle;
import shapes.Shape;
import svg.SvgDocument;

/**
 * Конзолен интерфейс (CLI) за работа с SVG файлове и базови геометрични фигури.
 */

public class CommandLineApp
{
    private final SvgDocument document = new SvgDocument();
    private String currentFilePath = null;
    private boolean isOpen = false;

    /**
     * Входна точка на приложението.
     *
     * @param args аргументи от командния ред
     */
    public static void main(String[] args) {
        new CommandLineApp().run();
    }

    /**
     * Стартира основния цикъл за четене и изпълнение на команди.
     */
    public void run() {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                List<String> tokens = tokenize(line);
                if (tokens.isEmpty()) {
                    continue;
                }

                String cmd = tokens.get(0).toLowerCase(Locale.ROOT);
                if ("exit".equals(cmd)) {
                    System.out.println("Exiting the program...");
                    break;
                }

                if ("help".equals(cmd)) {
                    printHelp();
                    continue;
                }

                if ("open".equals(cmd)) {
                    handleOpen(line, tokens);
                    continue;
                }

                if ("save".equals(cmd) && tokens.size() >= 2 && "as".equalsIgnoreCase(tokens.get(1))) {
                    if (!requireOpen()) {
                        continue;
                    }
                    handleSaveAs(line);
                    continue;
                }

                if (!requireOpen()) {
                    continue;
                }

                switch (cmd) {
                    case "close":
                        handleClose();
                        break;
                    case "save":
                        handleSave();
                        break;
                    case "print":
                        handlePrint();
                        break;
                    case "create":
                        handleCreate(tokens);
                        break;
                    case "erase":
                        handleErase(tokens);
                        break;
                    case "translate":
                        handleTranslate(line, tokens);
                        break;
                    case "within":
                        handleWithin(tokens);
                        break;
                    default:
                        System.out.println("Unknown command. Type 'help' for supported commands.");
                        break;
                }
            }
        }
    }

    private boolean requireOpen() {
        if (!isOpen) {
            System.out.println("No file is currently opened. Use 'open <file>' first.");
            return false;
        }
        return true;
    }

    private void handleOpen(String rawLine, List<String> tokens) {
        String targetPath = extractPathAfterKeyword(rawLine, tokens, 1);
        if (targetPath == null || targetPath.isBlank()) {
            System.out.println("Usage: open <file>");
            return;
        }
        try {
            document.loadFromFile(targetPath);
            currentFilePath = targetPath;
            isOpen = true;
            System.out.println("Successfully opened " + getShortName(targetPath));
        } catch (Exception ex) {
            System.out.println("Error opening file: " + ex.getMessage());
            System.exit(1);
        }
    }

    private void handleClose() {
        String closedName = getShortName(currentFilePath);
        document.loadFromFileSilentClear();
        currentFilePath = null;
        isOpen = false;
        System.out.println("Successfully closed " + closedName);
    }

    private void handleSave() {
        try {
            document.saveToFile(currentFilePath);
            System.out.println("Successfully saved " + getShortName(currentFilePath));
        } catch (Exception ex) {
            System.out.println("Error saving file: " + ex.getMessage());
        }
    }

    private void handleSaveAs(String rawLine) {
        int idx = rawLine.toLowerCase(Locale.ROOT).indexOf("save as");
        String rest = idx >= 0 ? rawLine.substring(idx + "save as".length()).trim() : "";
        String targetPath = unquote(rest);
        if (targetPath.isBlank()) {
            System.out.println("Usage: save as <file>");
            return;
        }
        try {
            document.saveToFile(targetPath);
            currentFilePath = targetPath;
            System.out.println("Successfully saved " + getShortName(targetPath));
        } catch (Exception ex) {
            System.out.println("Error saving file: " + ex.getMessage());
        }
    }

    private void handlePrint() {
        List<Shape> shapes = document.getShapes();
        for (int i = 0; i < shapes.size(); i++) {
            System.out.println((i + 1) + ". " + shapes.get(i).toPrintString());
        }
    }

    private void handleCreate(List<String> tokens) {
        if (tokens.size() < 2) {
            System.out.println("Usage: create <rectangle|circle|line> <params...>");
            return;
        }
        String type = tokens.get(1).toLowerCase(Locale.ROOT);
        try {
            Shape created = null;
            int newIndex = document.getShapes().size() + 1;
            switch (type) {
                case "rectangle": {
                    if (tokens.size() < 7) {
                        System.out.println("Usage: create rectangle <x> <y> <width> <height> <fill>");
                        return;
                    }
                    double x = Double.parseDouble(tokens.get(2));
                    double y = Double.parseDouble(tokens.get(3));
                    double w = Double.parseDouble(tokens.get(4));
                    double h = Double.parseDouble(tokens.get(5));
                    String fill = tokens.get(6);
                    created = new Rectangle(x, y, w, h, fill);
                    break;
                }
                case "circle": {
                    if (tokens.size() < 6) {
                        System.out.println("Usage: create circle <cx> <cy> <r> <fill>");
                        return;
                    }
                    double cx = Double.parseDouble(tokens.get(2));
                    double cy = Double.parseDouble(tokens.get(3));
                    double r = Double.parseDouble(tokens.get(4));
                    String fill = tokens.get(5);
                    created = new Circle(cx, cy, r, fill);
                    break;
                }
                case "line": {
                    if (tokens.size() < 7) {
                        System.out.println("Usage: create line <x1> <y1> <x2> <y2> <stroke>");
                        return;
                    }
                    double x1 = Double.parseDouble(tokens.get(2));
                    double y1 = Double.parseDouble(tokens.get(3));
                    double x2 = Double.parseDouble(tokens.get(4));
                    double y2 = Double.parseDouble(tokens.get(5));
                    String stroke = tokens.get(6);
                    created = new Line(x1, y1, x2, y2, stroke);
                    break;
                }
                default:
                    System.out.println("Unsupported figure type: " + type);
                    return;
            }
            document.addShape(created);
            System.out.println("Successfully created " + created.getType() + " (" + newIndex + ")");
        } catch (NumberFormatException ex) {
            System.out.println("Invalid numeric parameter in create command.");
        }
    }

    private void handleErase(List<String> tokens) {
        if (tokens.size() < 2) {
            System.out.println("Usage: erase <n>");
            return;
        }
        try {
            int index = Integer.parseInt(tokens.get(1));
            Shape removed = document.removeShapeByIndex(index);
            if (removed == null) {
                System.out.println("There is no figure number " + index + "!");
            } else {
                System.out.println("Erased a " + removed.getType() + " (" + index + ")");
            }
        } catch (NumberFormatException ex) {
            System.out.println("Figure index must be an integer.");
        }
    }

    private void handleTranslate(String rawLine, List<String> tokens) {
        double dx = 0.0;
        double dy = 0.0;
        Integer targetIndex = null;

        String lower = rawLine.toLowerCase(Locale.ROOT);
        if (lower.contains("vertical") || lower.contains("horizontal")) {
            Matcher hMatcher = Pattern.compile("horizontal\\s*=\\s*(-?\\d+(?:\\.\\d+)?)").matcher(lower);
            Matcher vMatcher = Pattern.compile("vertical\\s*=\\s*(-?\\d+(?:\\.\\d+)?)").matcher(lower);
            if (hMatcher.find()) {
                dx = Double.parseDouble(hMatcher.group(1));
            }
            if (vMatcher.find()) {
                dy = Double.parseDouble(vMatcher.group(1));
            }
            for (int i = 1; i < tokens.size(); i++) {
                String t = tokens.get(i);
                if (!t.toLowerCase(Locale.ROOT).startsWith("horizontal")
                        && !t.toLowerCase(Locale.ROOT).startsWith("vertical")
                        && !"=".equals(t)) {
                    try {
                        targetIndex = Integer.parseInt(t);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } else {
            if (tokens.size() < 3) {
                System.out.println("Usage: translate vertical=<dy> horizontal=<dx> [<n>] or translate <dx> <dy> [<n>]");
                return;
            }
            try {
                dx = Double.parseDouble(tokens.get(1));
                dy = Double.parseDouble(tokens.get(2));
                if (tokens.size() >= 4) {
                    targetIndex = Integer.parseInt(tokens.get(3));
                }
            } catch (NumberFormatException ex) {
                System.out.println("Invalid numbers in translate command.");
                return;
            }
        }

        List<Shape> shapes = document.getShapes();
        if (targetIndex != null) {
            if (targetIndex < 1 || targetIndex > shapes.size()) {
                System.out.println("There is no figure number " + targetIndex + "!");
                return;
            }
            shapes.get(targetIndex - 1).translate(dx, dy);
            System.out.println("Translated figure (" + targetIndex + ")");
        } else {
            for (Shape s : shapes) {
                s.translate(dx, dy);
            }
            System.out.println("Translated all figures");
        }
    }

    private void handleWithin(List<String> tokens) {
        if (tokens.size() < 2) {
            System.out.println("Usage: within <rectangle|circle> <params...>");
            return;
        }
        String option = tokens.get(1).toLowerCase(Locale.ROOT);
        List<Shape> matches = new ArrayList<>();
        List<Shape> shapes = document.getShapes();

        try {
            if ("rectangle".equals(option)) {
                if (tokens.size() < 6) {
                    System.out.println("Usage: within rectangle <x> <y> <width> <height>");
                    return;
                }
                double x = Double.parseDouble(tokens.get(2));
                double y = Double.parseDouble(tokens.get(3));
                double w = Double.parseDouble(tokens.get(4));
                double h = Double.parseDouble(tokens.get(5));
                for (int i = 0; i < shapes.size(); i++) {
                    if (shapes.get(i).isInsideRectangle(x, y, w, h)) {
                        matches.add(shapes.get(i));
                        System.out.println((i + 1) + ". " + shapes.get(i).toPrintString());
                    }
                }
            } else if ("circle".equals(option)) {
                if (tokens.size() < 5) {
                    System.out.println("Usage: within circle <cx> <cy> <r>");
                    return;
                }
                double cx = Double.parseDouble(tokens.get(2));
                double cy = Double.parseDouble(tokens.get(3));
                double r = Double.parseDouble(tokens.get(4));
                for (int i = 0; i < shapes.size(); i++) {
                    if (shapes.get(i).isInsideCircle(cx, cy, r)) {
                        matches.add(shapes.get(i));
                        System.out.println((i + 1) + ". " + shapes.get(i).toPrintString());
                    }
                }
            } else {
                System.out.println("Unsupported region option: " + option);
                return;
            }
        } catch (NumberFormatException ex) {
            System.out.println("Invalid numeric parameters in within command.");
            return;
        }

        if (matches.isEmpty()) {
            System.out.println("No figures are located within " + String.join(" ", tokens.subList(1, tokens.size())));
        }
    }

    private void printHelp() {
        System.out.println("The following commands are supported:");
        System.out.println("open <file>       opens <file>");
        System.out.println("close             closes currently opened file");
        System.out.println("save              saves the currently open file");
        System.out.println("save as <file>    saves the currently open file in <file>");
        System.out.println("print             prints all figures");
        System.out.println("create <figure>   creates a new figure");
        System.out.println("erase <n>         erases figure number <n>");
        System.out.println("translate [<n>]   translates figure <n> or all figures");
        System.out.println("within <option>   prints figures inside rectangle or circle");
        System.out.println("help              prints this information");
        System.out.println("exit              exists the program");
    }

    private String extractPathAfterKeyword(String rawLine, List<String> tokens, int keywordIndex) {
        if (tokens.size() <= keywordIndex) {
            return null;
        }
        String firstArg = tokens.get(keywordIndex);
        int pos = rawLine.indexOf(firstArg);
        if (pos < 0) {
            return unquote(firstArg);
        }
        return unquote(rawLine.substring(pos).trim());
    }

    private String unquote(String s) {
        String trimmed = s.trim();
        if (trimmed.length() >= 2 && trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            return trimmed.substring(1, trimmed.length() - 1);
        }
        return trimmed;
    }

    private String getShortName(String path) {
        if (path == null) {
            return "";
        }
        int lastSlash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return lastSlash >= 0 ? path.substring(lastSlash + 1) : path;
    }

    private List<String> tokenize(String input) {
        List<String> result = new ArrayList<>();
        Matcher m = Pattern.compile("\"([^\"]*)\"|(\\S+)").matcher(input);
        while (m.find()) {
            if (m.group(1) != null) {
                result.add(m.group(1));
            } else {
                result.add(m.group(2));
            }
        }
        return result;
    }
}
