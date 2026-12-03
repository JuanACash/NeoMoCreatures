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