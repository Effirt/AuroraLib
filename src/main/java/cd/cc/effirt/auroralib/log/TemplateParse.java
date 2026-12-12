package cd.cc.effirt.auroralib.log;

import cd.cc.effirt.auroralib.exception.AnsiColorException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class TemplateParse {
    public static String render(String template, Map<String, String> vars, boolean useColor) {
        if (template == null || template.isEmpty()) return template;
        StringBuilder sb = new StringBuilder();
        int len = template.length();
        int i = 0;
        while (i < len) {
            if (template.charAt(i) == '$' && i + 1 < len && template.charAt(i + 1) == '{') {
                int start = i + 2;
                int end = template.indexOf('}', start);
                if (end == -1) {
                    sb.append(template.charAt(i));
                    i++;
                    continue;
                }
                String expr = template.substring(start, end);
                sb.append(resolveExpr(expr, vars, useColor));
                i = end + 1;
            } else {
                sb.append(template.charAt(i));
                i++;
            }
        }
        return sb.toString();
    }

    private static String resolveExpr(String expr, Map<String, String> vars, boolean useColor) {
        if (expr.startsWith("time:")) {
            String pattern = expr.substring(5);
            return LocalDateTime.now().format(DateTimeFormatter.ofPattern(pattern));
        }
        if (expr.startsWith("color:")) {
            if (!useColor) return "";
            String c = expr.substring(6);
            if (c.equals("reset"))
                return AnsiColor.reset();
            try {
                return AnsiColor.color(c);
            } catch (AnsiColorException e) {
                return "[color: " + e.getMessage() + "]";
            }
        }
        if (expr.startsWith("color256:")) {
            if (!useColor) return "";
            String codeStr = expr.substring(9);
            try {
                int code = Integer.parseInt(codeStr.trim());
                return AnsiColor.color256(code);
            } catch (Exception e) {
                return "[color256: " + e.getMessage() + "]";
            }
        }
        if (expr.startsWith("colorRgb:")) {
            if (!useColor) return "";
            String rgb = expr.substring(9);
            String[] parts = rgb.split(",");
            if (parts.length != 3) return "[colorRgb: Invalid parameter]";
            try {
                int r = Integer.parseInt(parts[0].trim());
                int g = Integer.parseInt(parts[1].trim());
                int b = Integer.parseInt(parts[2].trim());
                return AnsiColor.colorRgb(r, g, b);
            } catch (Exception e) {
                return "[colorRgb: " + e.getMessage() + "]";
            }
        }
        if (expr.startsWith("style:")) {
            if (!useColor) return "";
            String s = expr.substring(6);
            try {
                return AnsiColor.style(s);
            } catch (AnsiColorException e) {
                return "[style: " + e.getMessage() + "]";
            }
        }
        if (vars.containsKey(expr)) {
            return vars.get(expr);
        }
        return "${" + expr + "}";
    }

    public static Map<String, String> buildVars(String level, String handle, String message) {
        Map<String, String> map = new HashMap<>();
        map.put("level", level);
        map.put("handle", handle);
        map.put("message", message);
        map.put("thread", Thread.currentThread().getName());
        return map;
    }
}
