package cd.cc.effirt.auroralib.json;

import cd.cc.effirt.auroralib.exception.JsonValueException;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * A JSON number, held losslessly as a {@link BigDecimal}.
 *
 * <p>Conversion to {@code int}, {@code long} and {@code double} follows JEP 540:
 * integral conversions succeed whenever the value is mathematically integral and
 * representable (so {@code "123.0"} converts to {@code 123}), and {@code asDouble}
 * allows values outside the range of {@code double}.
 */
public record JsonNumber(BigDecimal raw) implements JsonValue {

    public JsonNumber {
        Objects.requireNonNull(raw, "raw");
    }

    public static JsonNumber of(String num) {
        return new JsonNumber(new BigDecimal(num));
    }

    public static JsonNumber of(long v) {
        return new JsonNumber(BigDecimal.valueOf(v));
    }

    public static JsonNumber of(double v) {
        return new JsonNumber(BigDecimal.valueOf(v));
    }

    @Override
    public int asInt() {
        var v = exactIntegral();
        if (v == null || !fitsInt(v)) {
            throw new JsonValueException("JsonNumber " + raw.toPlainString() + " cannot be converted to int exactly");
        }
        return v.intValue();
    }

    @Override
    public long asLong() {
        var v = exactIntegral();
        if (v == null || !fitsLong(v)) {
            throw new JsonValueException("JsonNumber " + raw.toPlainString() + " cannot be converted to long exactly");
        }
        return v.longValue();
    }

    @Override
    public double asDouble() {
        return raw.doubleValue();
    }

    /**
     * Returns this value as a {@code BigDecimal} without loss of precision.
     */
    public BigDecimal asBigDecimal() {
        return raw;
    }

    /**
     * Returns the value as a {@code BigInteger}-sized integer if it is
     * mathematically integral, else {@code null}.
     */
    private BigDecimal exactIntegral() {
        var stripped = raw.stripTrailingZeros();
        return stripped.scale() <= 0 ? stripped : null;
    }

    private static boolean fitsInt(BigDecimal v) {
        return v.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) <= 0
                && v.compareTo(BigDecimal.valueOf(Integer.MIN_VALUE)) >= 0;
    }

    private static boolean fitsLong(BigDecimal v) {
        return v.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) <= 0
                && v.compareTo(BigDecimal.valueOf(Long.MIN_VALUE)) >= 0;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof JsonNumber(BigDecimal raw1) && raw.compareTo(raw1) == 0;
    }

    @Override
    public int hashCode() {
        return JsonValue.hashStruct(this);
    }

    @Override
    public String toString() {
        return raw.toString();
    }
}
