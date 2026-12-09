package cd.cc.effirt.auroralib.json;

import cd.cc.effirt.auroralib.exception.JsonValueException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * A JSON array: an ordered sequence of JSON values.
 */
public record JsonArray(List<JsonValue> elements) implements JsonValue {

    public JsonArray {
        var copy = new ArrayList<JsonValue>(elements.size());
        for (var e : elements) {
            // Reject nulls explicitly rather than relying on List.copyOf internals.
            copy.add(Objects.requireNonNull(e, "array element must not be null; use JsonNull.INSTANCE"));
        }
        elements = List.copyOf(copy);
    }

    public static JsonArray of(List<JsonValue> list) {
        return new JsonArray(list);
    }

    @Override
    public JsonValue get(int idx) {
        if (idx < 0 || idx >= elements.size()) {
            throw new JsonValueException("JsonArray index " + idx + " out of range for size " + elements.size());
        }
        return elements.get(idx);
    }

    @Override
    public List<JsonValue> asList() {
        return elements;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof JsonArray(List<JsonValue> elements1) && elements.equals(elements1);
    }

    @Override
    public int hashCode() {
        return JsonValue.hashStruct(this);
    }

    @Override
    public String toString() {
        return elements.stream()
                .map(Objects::toString)
                .collect(Collectors.joining(",", "[", "]"));
    }
}
