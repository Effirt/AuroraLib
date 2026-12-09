package cd.cc.effirt.auroralib.json;

/**
 * A JSON boolean literal.
 */
public record JsonBoolean(boolean value) implements JsonValue {
    public static final JsonBoolean TRUE = new JsonBoolean(true);
    public static final JsonBoolean FALSE = new JsonBoolean(false);

    public static JsonBoolean of(boolean value) {
        return value ? TRUE : FALSE;
    }

    @Override
    public boolean asBoolean() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof JsonBoolean(boolean value1) && value == value1;
    }

    @Override
    public int hashCode() {
        return JsonValue.hashStruct(this);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
