package storage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SimpleJson {
    private SimpleJson() {
    }

    public static String stringify(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String) {
            return "\"" + escape((String) value) + "\"";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        if (value instanceof List<?>) {
            StringBuilder builder = new StringBuilder("[");
            List<?> list = (List<?>) value;
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) {
                    builder.append(",");
                }
                builder.append(stringify(list.get(i)));
            }
            return builder.append("]").toString();
        }
        if (value instanceof Map<?, ?>) {
            StringBuilder builder = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                if (!first) {
                    builder.append(",");
                }
                first = false;
                builder.append(stringify(String.valueOf(entry.getKey())));
                builder.append(":");
                builder.append(stringify(entry.getValue()));
            }
            return builder.append("}").toString();
        }
        throw new IllegalArgumentException("Unsupported JSON value: " + value.getClass().getName());
    }

    public static Object parse(String json) {
        return new Parser(json).parse();
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    private static class Parser {
        private final String json;
        private int index;

        Parser(String json) {
            this.json = json == null ? "" : json;
        }

        Object parse() {
            skipWhitespace();
            if (index >= json.length()) {
                return new ArrayList<>();
            }
            Object value = parseValue();
            skipWhitespace();
            return value;
        }

        private Object parseValue() {
            skipWhitespace();
            char current = peek();
            if (current == '{') {
                return parseObject();
            }
            if (current == '[') {
                return parseArray();
            }
            if (current == '"') {
                return parseString();
            }
            if (current == 't' || current == 'f') {
                return parseBoolean();
            }
            if (current == 'n') {
                expect("null");
                return null;
            }
            return parseNumber();
        }

        private Map<String, Object> parseObject() {
            Map<String, Object> object = new LinkedHashMap<>();
            consume('{');
            skipWhitespace();
            if (peek() == '}') {
                consume('}');
                return object;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                consume(':');
                object.put(key, parseValue());
                skipWhitespace();
                if (peek() == '}') {
                    consume('}');
                    return object;
                }
                consume(',');
            }
        }

        private List<Object> parseArray() {
            List<Object> array = new ArrayList<>();
            consume('[');
            skipWhitespace();
            if (peek() == ']') {
                consume(']');
                return array;
            }
            while (true) {
                array.add(parseValue());
                skipWhitespace();
                if (peek() == ']') {
                    consume(']');
                    return array;
                }
                consume(',');
            }
        }

        private String parseString() {
            StringBuilder builder = new StringBuilder();
            consume('"');
            while (index < json.length()) {
                char current = json.charAt(index++);
                if (current == '"') {
                    return builder.toString();
                }
                if (current == '\\') {
                    char escaped = json.charAt(index++);
                    if (escaped == 'n') {
                        builder.append('\n');
                    } else if (escaped == 'r') {
                        builder.append('\r');
                    } else if (escaped == 't') {
                        builder.append('\t');
                    } else {
                        builder.append(escaped);
                    }
                } else {
                    builder.append(current);
                }
            }
            throw new IllegalArgumentException("Unterminated JSON string.");
        }

        private Boolean parseBoolean() {
            if (json.startsWith("true", index)) {
                index += 4;
                return true;
            }
            expect("false");
            return false;
        }

        private Double parseNumber() {
            int start = index;
            while (index < json.length() && "-0123456789.eE".indexOf(json.charAt(index)) >= 0) {
                index++;
            }
            return Double.parseDouble(json.substring(start, index));
        }

        private void expect(String text) {
            if (!json.startsWith(text, index)) {
                throw new IllegalArgumentException("Expected '" + text + "' at position " + index + ".");
            }
            index += text.length();
        }

        private void consume(char expected) {
            if (peek() != expected) {
                throw new IllegalArgumentException("Expected '" + expected + "' at position " + index + ".");
            }
            index++;
        }

        private char peek() {
            if (index >= json.length()) {
                throw new IllegalArgumentException("Unexpected end of JSON.");
            }
            return json.charAt(index);
        }

        private void skipWhitespace() {
            while (index < json.length() && Character.isWhitespace(json.charAt(index))) {
                index++;
            }
        }
    }
}
