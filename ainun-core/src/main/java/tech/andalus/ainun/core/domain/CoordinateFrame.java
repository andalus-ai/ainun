package tech.andalus.ainun.core.domain;

/**
 * Names a spatial coordinate system. Transformations between frames belong
 * to spatial modules; this core value only makes the convention explicit.
 */
public record CoordinateFrame(String id, AxisHandedness handedness, LengthUnit lengthUnit) {
    public CoordinateFrame {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("coordinate frame id must not be blank");
        }
        id = id.trim();
        if (handedness == null || lengthUnit == null) {
            throw new IllegalArgumentException("handedness and length unit are required");
        }
    }
}
