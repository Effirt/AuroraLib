package cd.cc.effirt.auroralib.json;

import cd.cc.effirt.auroralib.exception.JsonParseException;
import cd.cc.effirt.auroralib.exception.JsonValueException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.SequencedMap;
import java.util.stream.Collectors;

/**
 * A JSON object: a sequence of uniquely named members, preserved in document
 * order.
 */
public record JsonObject(SequencedMap<String, JsonValue> members) implements JsonValue {

    public JsonObject {
        var copy = new LinkedHashMap<String, JsonValue>();
        for (var e : members.entrySet()) {
            var k = e.getKey();
            var v = e.getValue();
            if (k == null) {
                throw new JsonParseException("object member name must not be null");
            }
            if (v == null) {
                throw new JsonParseException("value of object member \"" + k + "\" must not be null; use JsonNull.INSTANCE");
            }
            if (copy.containsKey(k)) {
                throw new JsonParseException("duplicate member name: \"" + k + "\"");
            }
            copy.put(k, v);
        }
        members = Collections.unmodifiableSequencedMap(copy);
    }

    /**
     * Creates an object from the given entries, preserving the map's iteration
     * order and rejecting duplicate names.
     */
    public static JsonObject of(Map<String, JsonValue> m) {
        var ordered = new LinkedHashMap<String, JsonValue>();
        for (var e : m.entrySet()) {
            if (ordered.put(e.getKey(), e.getValue()) != null) {
                throw new JsonParseException("duplicate member name: \"" + e.getKey() + "\"");
            }
        }
        return new JsonObject(ordered);
    }

    @Override
    public JsonValue get(String name) {
        if (!members.containsKey(name)) {
            throw new JsonValueException("JsonObject does not contain member \"" + name + "\"");
        }
        return members.get(name);
    }

    @Override
    public Optional<JsonValue> tryGet(String name) {
        return Optional.ofNullable(members.get(name));
    }

    @Override
    public Map<String, JsonValue> asMap() {
        return members;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof JsonObject(SequencedMap<String, JsonValue> members1) && members.equals(members1);
    }

    @Override
    public int hashCode() {
        return JsonValue.hashStruct(this);
    }

    @Override
    public String toString() {
        return members.entrySet().stream()
                .map(e -> JsonEscape.quote(e.getKey()) + ":" + e.getValue())
                .collect(Collectors.joining(",", "{", "}"));
    }
}
