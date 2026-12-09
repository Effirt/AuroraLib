package cd.cc.effirt.auroralib.json;

import cd.cc.effirt.auroralib.exception.JsonParseException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.SequencedMap;

/**
 * Entry point for parsing and generating JSON documents.
 *
 * <p>Parsing is strict: the input must be a complete RFC 8259 JSON text. Trailing
 * commas, comments, unescaped control characters in strings, duplicate member
 * names, leading zeros, and trailing content after the root value are all
 * rejected with a {@link JsonParseException} that reports the path and location
 * of the error.
 */
public class Json {

    /** Maximum nesting depth accepted by the parser, to bound stack usage. */
    public static final int MAX_DEPTH = 512;

    /**
     * Parses a complete JSON document.
     *
     * @throws JsonParseException if the text is not a single well-formed RFC 8259
     *         document
     */
    public static JsonValue parse(CharSequence cs) {
        if (cs == null) {
            throw new NullPointerException("input");
        }
        return new SimpleJsonParser(cs).parseDocument();
    }

    /**
     * Returns a pretty-printed, parsable form of the given value, with nested
     * structures indented by {@code indent}.
     */
    public static String toDisplayString(JsonValue v, String indent) {
        if (v == null) {
            throw new NullPointerException("value");
        }
        if (indent == null) {
            throw new NullPointerException("indent");
        }
        return pretty(v, indent, 0);
    }

    private static String pretty(JsonValue v, String indent, int depth) {
        var pad = indent.repeat(depth);
        var innerPad = indent.repeat(depth + 1);
        return switch (v) {
            case JsonObject o -> {
                if (o.members().isEmpty()) yield "{}";
                var lines = new ArrayList<String>();
                for (var e : o.members().entrySet()) {
                    lines.add(innerPad + JsonEscape.quote(e.getKey()) + ": "
                            + pretty(e.getValue(), indent, depth + 1));
                }
                yield "{\n" + String.join(",\n", lines) + "\n" + pad + "}";
            }
            case JsonArray a -> {
                if (a.elements().isEmpty()) yield "[]";
                var lines = a.elements().stream()
                        .map(it -> innerPad + pretty(it, indent, depth + 1))
                        .toList();
                yield "[\n" + String.join(",\n", lines) + "\n" + pad + "]";
            }
            default -> v.toString();
        };
    }

    private static final class SimpleJsonParser {
        private final CharSequence src;

        /** Index of the next unread character; never beyond {@link #src} length. */
        private int pos;

        /** Current nesting depth, bounded by {@link #MAX_DEPTH}. */
        private int depth;

        /** Path to the value currently being parsed, built like the JEP's. */
        private final StringBuilder path = new StringBuilder();

        SimpleJsonParser(CharSequence s) {
            src = s;
        }

        JsonValue parseDocument() {
            skipWs();
            if (pos >= src.length()) {
                throw parseError("Empty JSON document");
            }
            var v = parseValue();
            skipWs();
            if (pos < src.length()) {
                throw parseError("Unexpected content after the JSON value");
            }
            return v;
        }

        private void skipWs() {
            while (pos < src.length()) {
                char c = src.charAt(pos);
                // RFC 8259 allows only space, tab, LF and CR between tokens.
                if (c != ' ' && c != '\t' && c != '\n' && c != '\r') {
                    return;
                }
                pos++;
            }
        }

        private int peekIndex() {
            skipWs();
            return pos;
        }

        private char peek() throws JsonParseException {
            int i = peekIndex();
            if (i >= src.length()) {
                throw parseError("Unexpected end of JSON document");
            }
            return src.charAt(i);
        }

        private char next() {
            char c = peek();
            pos++;
            return c;
        }

        private void expect(char expected) {
            if (next() != expected) {
                throw parseError("Expected '" + expected + "'");
            }
        }

        private JsonValue parseValue() {
            if (depth > MAX_DEPTH) {
                throw new JsonParseException("Nesting depth exceeds maximum of " + MAX_DEPTH,
                        "", line(), column());
            }
            return switch (peek()) {
                case '"' -> parseString();
                case '{' -> parseObject();
                case '[' -> parseArray();
                case 't' -> parseLiteral("true", JsonBoolean.TRUE);
                case 'f' -> parseLiteral("false", JsonBoolean.FALSE);
                case 'n' -> parseLiteral("null", JsonNull.INSTANCE);
                case '-', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9' -> parseNumber();
                default -> throw parseError("Unexpected character " + describe(src.charAt(peekIndex())));
            };
        }

        private JsonValue parseObject() {
            depth++;
            int pathStart = path.length();
            expect('{');
            SequencedMap<String, JsonValue> map = new LinkedHashMap<>();
            skipWs();
            if (peek() == '}') {
                pos++;
            } else {
                while (true) {
                    if (peek() != '"') {
                        throw parseError("Expected a member name string");
                    }
                    var name = parseString().value();
                    // Members are addressed as {name, with no separator before the first.
                    path.append(map.isEmpty() ? "" : "{").append(name);
                    if (map.containsKey(name)) {
                        throw new JsonParseException("The duplicate member name: " + JsonEscape.quote(name)
                                + " was already parsed.", path.toString(), line(), column());
                    }
                    expect(':');
                    map.put(name, parseValue());
                    path.setLength(pathStart);

                    skipWs();
                    char c = peek();
                    if (c == ',') {
                        pos++;
                        skipWs();
                        // RFC 8259 forbids a trailing comma before the closing brace.
                        if (peek() == '}') {
                            throw parseError("Unexpected '}' after ',' (trailing comma)");
                        }
                    } else if (c == '}') {
                        pos++;
                        break;
                    } else {
                        throw parseError("Expected ',' or '}'");
                    }
                }
            }
            path.setLength(pathStart);
            depth--;
            return JsonObject.of(map);
        }

        private JsonValue parseArray() {
            depth++;
            int pathStart = path.length();
            expect('[');
            var list = new ArrayList<JsonValue>();
            skipWs();
            if (peek() == ']') {
                pos++;
            } else {
                while (true) {
                    path.setLength(pathStart);
                    path.append('[').append(list.size());
                    list.add(parseValue());

                    skipWs();
                    char c = peek();
                    if (c == ',') {
                        pos++;
                        skipWs();
                        // RFC 8259 forbids a trailing comma before the closing bracket.
                        if (peek() == ']') {
                            throw parseError("Unexpected ']' after ',' (trailing comma)");
                        }
                    } else if (c == ']') {
                        pos++;
                        break;
                    } else {
                        throw parseError("Expected ',' or ']'");
                    }
                }
            }
            path.setLength(pathStart);
            depth--;
            return JsonArray.of(list);
        }

        private JsonString parseString() {
            expect('"');
            var sb = new StringBuilder();
            while (true) {
                if (pos >= src.length()) {
                    throw parseError("Unterminated string literal");
                }
                char c = src.charAt(pos++);
                if (c == '"') {
                    return new JsonString(sb.toString());
                }
                if (c == '\\') {
                    sb.append(parseEscape());
                } else if (c < 0x20) {
                    // RFC 8259 requires control characters to be escaped.
                    pos--;
                    throw parseError("Unescaped control character " + describe(c) + " in string");
                } else {
                    sb.append(c);
                }
            }
        }

        private char parseEscape() {
            if (pos >= src.length()) {
                throw parseError("Unterminated escape sequence");
            }
            char esc = src.charAt(pos++);
            return switch (esc) {
                case '"', '\\', '/' -> esc;
                case 'b' -> '\b';
                case 'f' -> '\f';
                case 'n' -> '\n';
                case 'r' -> '\r';
                case 't' -> '\t';
                case 'u' -> parseUnicodeEscape();
                default -> {
                    pos--;
                    throw parseError("Illegal escape sequence \\" + esc);
                }
            };
        }

        private char parseUnicodeEscape() {
            if (pos + 4 > src.length()) {
                throw parseError("Truncated unicode escape sequence");
            }
            int code = 0;
            for (int i = 0; i < 4; i++) {
                int digit = Character.digit(src.charAt(pos + i), 16);
                if (digit < 0) {
                    throw parseError("Illegal unicode escape sequence");
                }
                code = (code << 4) | digit;
            }
            pos += 4;
            return (char) code;
        }

        /**
         * Parses a number per RFC 8259:
         * {@code -?(0|[1-9]\d*)(\.\d+)?([eE][+-]?\d+)?}.
         */
        private JsonNumber parseNumber() {
            int start = pos;
            if (pos < src.length() && src.charAt(pos) == '-') {
                pos++;
            }
            if (pos >= src.length()) {
                throw parseError("No digits found", start);
            }
            char first = src.charAt(pos);
            if (first == '0') {
                pos++;
                if (pos < src.length() && isDigit(src.charAt(pos))) {
                    throw parseError("Number must not have a leading zero", start);
                }
            } else if (first >= '1' && first <= '9') {
                while (pos < src.length() && isDigit(src.charAt(pos))) {
                    pos++;
                }
            } else {
                throw parseError("Number must have at least one digit", start);
            }
            if (pos < src.length() && src.charAt(pos) == '.') {
                pos++;
                if (pos >= src.length() || !isDigit(src.charAt(pos))) {
                    throw parseError("Illegal number: fraction must have at least one digit", start);
                }
                while (pos < src.length() && isDigit(src.charAt(pos))) {
                    pos++;
                }
            }
            if (pos < src.length() && (src.charAt(pos) == 'e' || src.charAt(pos) == 'E')) {
                pos++;
                if (pos < src.length() && (src.charAt(pos) == '+' || src.charAt(pos) == '-')) {
                    pos++;
                }
                if (pos >= src.length() || !isDigit(src.charAt(pos))) {
                    throw parseError("Illegal number: exponent must have at least one digit", start);
                }
                while (pos < src.length() && isDigit(src.charAt(pos))) {
                    pos++;
                }
            }
            return JsonNumber.of(src.subSequence(start, pos).toString());
        }

        private JsonValue parseLiteral(String literal, JsonValue ret) {
            int start = pos;
            for (int i = 0; i < literal.length(); i++) {
                if (pos >= src.length() || src.charAt(pos) != literal.charAt(i)) {
                    throw parseError("Illegal literal, expected '" + literal + "'", start);
                }
                pos++;
            }
            return ret;
        }

        private static boolean isDigit(char c) {
            return c >= '0' && c <= '9';
        }

        private static String describe(char c) {
            if (c >= 0x20 && c < 0x7F) {
                return "'" + c + "'";
            }
            return String.format("U+%04X", (int) c);
        }

        /** One-based line number of the current position. */
        private int line() {
            int line = 1;
            for (int i = 0; i < pos && i < src.length(); i++) {
                if (src.charAt(i) == '\n') {
                    line++;
                }
            }
            return line;
        }

        /** One-based column of the current position. */
        private int column() {
            int col = 1;
            for (int i = Math.min(pos, src.length()) - 1; i >= 0; i--) {
                if (src.charAt(i) == '\n') {
                    break;
                }
                col++;
            }
            return col;
        }

        private JsonParseException parseError(String msg) {
            return parseError(msg, pos);
        }

        private JsonParseException parseError(String msg, int at) {
            int line = 1;
            int col = 1;
            int limit = Math.min(at, src.length());
            for (int i = 0; i < limit; i++) {
                if (src.charAt(i) == '\n') {
                    line++;
                    col = 1;
                } else {
                    col++;
                }
            }
            return new JsonParseException(msg, path.toString(), line, col);
        }
    }
}
