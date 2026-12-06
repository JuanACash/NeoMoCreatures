package com.example.neomocreatures.worldgen;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Geometry of a round platform standing on a single pillar in a chasm, joined to the floor by a bridge.
 * It is pure maths with no world access: every coordinate is relative to the centre of the platform, and the same
 * seed always gives the same shape, so each chunk can carve its own part of it.
 */
public final class PlatformChasmShape {

    /** Number of harmonics that make the outlines irregular instead of perfect circles. */
    private static final int HARMONICS = 3;
    private static final double PLATFORM_DEVIATION = 0.18D;
    private static final double PIT_DEVIATION = 0.2D;
    private static final double PILLAR_DEVIATION = 0.15D;
    /** The chasm is never closer than this to the edge of the platform. */
    private static final int MIN_MOAT = 5;
    /** Thickness of the platform at its rim; it grows towards the pillar. */
    private static final int EDGE_THICKNESS = 4;
    /** Higher values round the underside of the platform more sharply. */
    private static final double UNDERSIDE_CURVE = 2.0D;
    /** The bridge starts inside the platform so both are certainly joined. */
    private static final double BRIDGE_START = 0.5D;
    private static final double BRIDGE_FLARE = 1.5D;
    private static final double BRIDGE_FLARE_LENGTH = 4.0D;

    /** Irregular outline: a few random harmonics added to a circle. */
    private record Outline(double[] amplitudes, double[] phases) {

        static Outline random(RandomSource random, double maxDeviation) {
            double[] amplitudes = new double[HARMONICS];
            double[] phases = new double[HARMONICS];
            for (int i = 0; i < HARMONICS; i++) {
                amplitudes[i] = maxDeviation / HARMONICS * random.nextDouble();
                phases[i] = random.nextDouble() * Math.TAU;
            }
            return new Outline(amplitudes, phases);
        }

        double radiusAt(double angle, double baseRadius) {
            double scale = 1.0D;
            for (int i = 0; i < HARMONICS; i++) {
                scale += this.amplitudes[i] * Math.cos((i + 1) * angle + this.phases[i]);
            }
            return baseRadius * scale;
        }
    }

    private final int platformRadius;
    private final int pitRadius;
    private final int pillarRadius;
    private final int pitDepth;
    private final int bridgeWidth;
    private final int bridgeThickness;
    private final long seed;
    private final Outline platform;
    private final Outline pit;
    private final Outline pillar;
    private final double bridgeAngle;

    /**
     * @param pitRadius  radius of the chasm before the outline is made irregular
     * @param pitDepth   how many blocks below the platform the bottom of the chasm lies
     * @param seed       decides the irregular outlines and the direction of the bridge
     */
    public PlatformChasmShape(int platformRadius, int pitRadius, int pillarRadius, int pitDepth, int bridgeWidth,
                              int bridgeThickness, long seed) {
        this.platformRadius = platformRadius;
        this.pitRadius = pitRadius;
        this.pillarRadius = pillarRadius;
        this.pitDepth = pitDepth;
        this.bridgeWidth = bridgeWidth;
        this.bridgeThickness = bridgeThickness;
        this.seed = seed;
        RandomSource random = RandomSource.create(seed);
        this.platform = Outline.random(random, PLATFORM_DEVIATION);
        this.pit = Outline.random(random, PIT_DEVIATION);
        this.pillar = Outline.random(random, PILLAR_DEVIATION);
        this.bridgeAngle = random.nextDouble() * Math.TAU;
    }

    public int platformRadius() {
        return this.platformRadius;
    }

    public int pitRadius() {
        return this.pitRadius;
    }

    public int pillarRadius() {
        return this.pillarRadius;
    }

    public int pitDepth() {
        return this.pitDepth;
    }

    public int bridgeWidth() {
        return this.bridgeWidth;
    }

    public int bridgeThickness() {
        return this.bridgeThickness;
    }

    public long seed() {
        return this.seed;
    }

    /** Horizontal distance from the centre that the whole formation stays within. */
    public int reach() {
        double widestPit = Math.max(this.pitRadius * (1.0D + PIT_DEVIATION),
                this.platformRadius * (1.0D + PLATFORM_DEVIATION) + MIN_MOAT);
        return (int) Math.ceil(widestPit) + 1;
    }

    public boolean isInsidePit(int dx, int dz) {
        return Math.sqrt(dx * dx + dz * dz) <= this.pitRadiusAt(Math.atan2(dz, dx));
    }

    /** Solid blocks kept below the platform level in a column: the deeper, the closer to the pillar. */
    public int keepDepth(int dx, int dz) {
        double angle = Math.atan2(dz, dx);
        return Math.max(this.platformDepth(Math.sqrt(dx * dx + dz * dz), angle), this.bridgeDepth(dx, dz));
    }

    private double pitRadiusAt(double angle) {
        return Math.max(this.pit.radiusAt(angle, this.pitRadius),
                this.platform.radiusAt(angle, this.platformRadius) + MIN_MOAT);
    }

    /** Full depth at the pillar, then a rounded underside that thins out to the rim of the platform. */
    private int platformDepth(double distance, double angle) {
        double pillarEdge = this.pillar.radiusAt(angle, this.pillarRadius);
        double rim = this.platform.radiusAt(angle, this.platformRadius);
        if (distance <= pillarEdge) {
            return this.pitDepth;
        }
        if (distance > rim) {
            return 0;
        }
        double progress = (distance - pillarEdge) / Math.max(1.0D, rim - pillarEdge);
        double thickness = EDGE_THICKNESS + (this.pitDepth - EDGE_THICKNESS) * Math.pow(1.0D - progress, UNDERSIDE_CURVE);
        return (int) Math.round(thickness);
    }

    /** A straight slab that leaves the platform and widens slightly where it meets the floor again. */
    private int bridgeDepth(int dx, int dz) {
        double along = dx * Math.cos(this.bridgeAngle) + dz * Math.sin(this.bridgeAngle);
        double across = Math.abs(-dx * Math.sin(this.bridgeAngle) + dz * Math.cos(this.bridgeAngle));
        double rim = this.pitRadiusAt(this.bridgeAngle);
        if (along < this.platformRadius * BRIDGE_START || along > rim + 1.0D) {
            return 0;
        }
        double flare = BRIDGE_FLARE * Mth.clamp((along - (rim - BRIDGE_FLARE_LENGTH)) / BRIDGE_FLARE_LENGTH, 0.0D, 1.0D);
        return across <= this.bridgeWidth / 2.0D + flare ? this.bridgeThickness : 0;
    }
}