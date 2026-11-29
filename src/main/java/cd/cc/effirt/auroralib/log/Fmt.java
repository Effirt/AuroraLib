package cd.cc.effirt.auroralib.log;

public class Fmt {
    public static String fmt(String template, Object[] args, int argCount) {
        if (template == null) return null;
        if (args == null || argCount == 0) return template;

        StringBuilder sb = new StringBuilder(template.length() + 50);
        int argIdx = 0;
        int len = template.length();
        for (int i = 0; i < len; i++) {
            char c = template.charAt(i);
            if (c == '\\') {
                if (i + 1 < len) {
                    char next = template.charAt(i + 1);
                    if (next == '\\' || next == '{') {
                        sb.append(next);
                        i++;
                        continue;
                    }
                }
                sb.append(c);
            } else if (c == '{' && i + 1 < len && template.charAt(i + 1) == '}') {
                if (argIdx < argCount) {
                    sb.append(args[argIdx++]);
                } else {
                    sb.append("{}");
                }
                i++;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
