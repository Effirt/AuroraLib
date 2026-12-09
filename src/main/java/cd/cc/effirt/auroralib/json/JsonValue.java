package cd.cc.effirt.auroralib.json;

import cd.cc.effirt.auroralib.exception.JsonValueException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A JSON value: one of the four primitives (string, number, boolean, null) or
 * the two structures (object, array). The interface is sealed, so any instance
 * is always one of these six types and exhaustive {@code switch} expressions
 * need no {@code default} clause.
 *
 * <p>Access and conversion methods throw {@link JsonValueException} when the
 * value is of the wrong type or the requested member, element, or conversion
 * is unavailable. Their messages name the actual and expected types and carry
 * the path to the offending value.
 */
public sealed interface JsonValue
        permits JsonString, JsonNumber, JsonBoolean, JsonNull, JsonObject, JsonArray {

    default JsonValue get(String name) {
        throw new JsonValueException(typeName() + " is not a JsonObject");
    }

    /**
     * Returns the member named {@code name}, or an empty {@code Optional} if it
     * is absent.
     *
     * <p>A member whose value is the JSON {@code null} literal is present, so it
     * yields {@code Optional.of(JsonNull)}; use {@link #tryValue()} to distinguish
     * a present JSON null from an absent member.
     *
     * <p>Throws {@link JsonValueException} if this value is not a JSON object.
     */
    default Optional<JsonValue> tryGet(String name) {
        throw new JsonValueException(typeName() + " is not a JsonObject");
    }

    default JsonValue get(int idx) {
        throw new JsonValueException(typeName() + " is not a JsonArray");
    }

    /**
     * Returns this value, or an empty {@code Optional} if it is the JSON
     * {@code null} literal.
     */
    default Optional<JsonValue> tryValue() {
        return Optional.of(this);
    }

    default String asString() {
        throw new JsonValueException(typeName() + " is not a JsonString");
    }

    default int asInt() {
        throw new JsonValueException(typeName() + " is not a JsonNumber");
    }

    default long asLong() {
        throw new JsonValueException(typeName() + " is not a JsonNumber");
    }

    default double asDouble() {
        throw new JsonValueException(typeName() + " is not a JsonNumber");
    }

    default boolean asBoolean() {
        throw new JsonValueException(typeName() + " is not a JsonBoolean");
    }

    default Map<String, JsonValue> asMap() {
        throw new JsonValueException(typeName() + " is not a JsonObject");
    }

    default List<JsonValue> asList() {
        throw new JsonValueException(typeName() + " is not a JsonArray");
    }

    /** The simple name of this value's JSON type, e.g. {@code "JsonNumber"}. */
    default String typeName() {
        return getClass().getSimpleName();
    }

    /**
     * Structural hash shared by all JSON types. Records use the default
     * {@code Object.hashCode()}, so this must be called explicitly by each type
     * to keep {@code hashCode} consistent with the structural {@code equals}.
     */
    static int hashStruct(JsonValue v) {
        return switch (v) {
            case JsonString s -> s.value().hashCode();
            case JsonNumber n -> n.raw().stripTrailingZeros().hashCode();
            case JsonBoolean b -> Boolean.hashCode(b.value());
            case JsonNull ignored -> 0;
            case JsonObject o -> o.members().hashCode();
            case JsonArray a -> a.elements().hashCode();
        };
    }
}
