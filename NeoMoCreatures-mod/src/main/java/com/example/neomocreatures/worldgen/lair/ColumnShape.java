package com.example.neomocreatures.worldgen.lair;

/** Decides which columns (x, z), relative to a structure's centre, belong to a flat shape. */
@FunctionalInterface
public interface ColumnShape {

    boolean contains(int x, int z);

    /** Filled square around the given centre; halfSize is the distance from the centre to each edge. */
    static ColumnShape square(int centerX, int centerZ, int halfSize) {
        return (x, z) -> Math.abs(x - centerX) <= halfSize && Math.abs(z - centerZ) <= halfSize;
    }

    /** Square ring around the structure centre; both radii are inclusive. */
    static ColumnShape squareRing(int innerRadius, int outerRadius) {
        return square(0, 0, outerRadius).minus(square(0, 0, innerRadius - 1));
    }

    /** Filled ellipse around the structure centre; the semi-axes are inclusive and the edge is rounded to whole blocks. */
    static ColumnShape ellipse(int radiusX, int radiusZ) {
        double semiX = radiusX + 0.5D;
        double semiZ = radiusZ + 0.5D;
        return (x, z) -> (x * x) / (semiX * semiX) + (z * z) / (semiZ * semiZ) <= 1.0D;
    }

    /** Square whose four corners are cut off diagonally; |x| + |z| may not exceed 2 * halfSize - chamfer. */
    static ColumnShape chamferedSquare(int halfSize, int chamfer) {
        return (x, z) -> Math.abs(x) <= halfSize && Math.abs(z) <= halfSize
                && Math.abs(x) + Math.abs(z) <= 2 * halfSize - chamfer;
    }

    /** Every second column, like the teeth of a battlement. */
    static ColumnShape checkerboard() {
        return (x, z) -> Math.floorMod(x + z, 2) == 0;
    }

    default ColumnShape and(ColumnShape other) {
        return (x, z) -> this.contains(x, z) && other.contains(x, z);
    }

    default ColumnShape minus(ColumnShape other) {
        return (x, z) -> this.contains(x, z) && !other.contains(x, z);
    }
}