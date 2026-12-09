package cd.cc.effirt.auroralib.json;

import java.util.Optional;

/**
 * The JSON {@code null} literal.
 */
public final class JsonNull implements JsonValue {
    public static final JsonNull INSTANCE = new JsonNull();

    @Override
    public Optional<JsonValue> tryValue() {
        return Optional.empty();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof JsonNull;
    }

    @Override
    public int hashCode() {
        return JsonValue.hashStruct(this);
    }

    @Override
    public String toString() {
        return "null";
    }
}
