package cd.cc.effirt.auroralib.log;

public class Fmt {
    public static String fmt(String s, Object[] o, int i) {
        if (s == null) return null;
        if (o == null || i == 0) return s;

        StringBuilder sb = new StringBuilder(s.length() + 50);
        int i1 = 0;
        int i2 = s.length();
        for (int i3 = 0; i3 < i2; i3++) {
            char c = s.charAt(i3);
            if (c == '\\') {
                if (i3 + 1 < i2) {
                    char c1 = s.charAt(i3 + 1);
                    if (c1 == '\\' || c1 == '{') {
                        sb.append(c1);
                        i3++;
                        continue;
                    }
                }
                sb.append(c);
            } else if (c == '{' && i3 + 1 < i2 && s.charAt(i3 + 1) == '}') {
                if (i1 < i) {
                    sb.append(o[i1++]);
                } else {
                    sb.append("{}");
                }
                i3++;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
