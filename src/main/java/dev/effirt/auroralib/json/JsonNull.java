package dev.effirt.auroralib.json;

import java.util.Optional;

/**
 * The JSON {@code null} literal.
 */
public final class JsonNull implements JsonValue {
    public static final JsonNull INSTANCE = new JsonNull();

    private JsonNull() {
        throw new Error("No instances");
    }

    @Override
    public Optional<JsonValue> tryValue() {
        return Optional.empty();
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
