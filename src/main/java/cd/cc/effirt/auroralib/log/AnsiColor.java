package cd.cc.effirt.auroralib.log;

import cd.cc.effirt.auroralib.exception.AnsiColorException;

public class AnsiColor {
    public static String reset() {
        return "\u001b[0m";
    }

    public static String color(String colorValue) {
        String color = switch (colorValue.toLowerCase()) {
            case "green" -> "32";
            case "red" -> "31";
            case "blue" -> "34";
            case "yellow" -> "33";
            case "black" -> "30";
            case "white" -> "37";
            default -> throw new AnsiColorException("Color error: " + colorValue);
        };
        return "\u001b[" + color + "m";
    }

    public static String color256(int colorCode) {
        if (colorCode < 0 || colorCode > 255) {
            throw new AnsiColorException("Out of range");
        }
        return "\u001b[38;5;" + colorCode + "m";
    }

    public static String colorRgb(int r, int g, int b) {
        if (r < 0 || r > 255 || g < 0 || g > 255 || b < 0 || b > 255) {
            throw new AnsiColorException("Out of range");
        }
        return "\u001b[38;2;" + r + ";" + g + ";" + b + "m";
    }

    public static String style(String styleSelection) {
        String style = switch (styleSelection.toLowerCase()) {
            case "bold" -> "1";
            case "dim" -> "2";
            case "italic" -> "3";
            case "underline" -> "4";
            case "blink" -> "5";
            case "rapidblink" -> "6";
            case "inverse" -> "7";
            case "hidden" -> "8";
            case "strikethrough" -> "9";
            default -> throw new AnsiColorException("Style error: " + styleSelection);
        };
        return "\u001b[" + style + "m";
    }
}
