package com.example.neomocreatures.worldgen.lair;

import java.util.ArrayList;
import java.util.List;

import com.example.neomocreatures.entity.ogre.MoCOgrePrinceEntity;
import com.example.neomocreatures.init.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Taj Mahal style temple: a chamfered mausoleum under a large dome, four minarets, four rooftop
 * chhatris and a pointed-arch portal. Inside, a round abyss cut down to the bottom of the world
 * surrounds a floating round platform where the Cave Ogre Prince lives.
 * Every layer is derived from the constants below, so the temple can be rescaled by changing them.
 */
public final class OgreTempleBlueprint implements LairBlueprint {

    private static final int RADIUS = 44;
    private static final int HEIGHT = 48;
    private static final int[] SIGNS = {-1, 1};

    /** Mausoleum body: a square with cut corners. */
    private static final int BODY_HALF = 34;
    private static final int WALL_THICKNESS = 3;
    private static final int INNER_HALF = BODY_HALF - WALL_THICKNESS;
    private static final int CHAMFER = 11;
    /** Keeps the diagonal walls about as thick as the straight ones. */
    private static final int INNER_CHAMFER = CHAMFER - 2;
    private static final int CHAMFER_VERTEX = BODY_HALF - CHAMFER;
    private static final int ROOF_Y = 14;
    private static final int WALL_BAND_Y = 5;

    /** Dome shell: a hollow half spheroid, flattened vertically so the temple fits the cavern height. */
    private static final int DOME_CENTER_Y = ROOF_Y + 1;
    private static final int DOME_INNER_RADIUS = 29;
    private static final int DOME_OUTER_RADIUS = 31;
    private static final double DOME_FLATTEN = 1.25D;
    private static final int DOME_BAND_SPACING = 6;
    private static final int FINIAL_HEIGHT = 5;

    /** Portal on the -z face, with a pointed arch that ends exactly under the roof. */
    private static final int PORTAL_HALF = 9;
    private static final int PORTAL_DEPTH = 3;
    private static final int PORTAL_HEIGHT = 22;
    private static final int DOOR_HALF_WIDTH = 5;
    private static final int DOOR_STRAIGHT_HEIGHT = 8;
    private static final int PORTICO_X = 7;
    private static final int PORTICO_Z_GAP = 2;
    private static final int PORTICO_HEIGHT = 16;
    private static final int PATH_HALF_WIDTH = 2;

    private static final int MINARET_OFFSET = 40;
    private static final int MINARET_SHAFT_TOP_Y = 36;
    private static final int[] MINARET_BALCONY_Y = {13, 25};

    private static final int CHHATRI_OFFSET = 25;
    private static final int CHHATRI_POST_HEIGHT = 5;

    private static final int PLATFORM_RADIUS = 12;
    private static final int PLATFORM_DEPTH = 12;
    /** Minimum void between the platform edge and the abyss edge; the extra block absorbs shape rounding. */
    private static final int MIN_EDGE_GAP = 10;
    private static final int ABYSS_RADIUS = PLATFORM_RADIUS + MIN_EDGE_GAP + 1;
    private static final int RIM_WIDTH = 2;

    /** Lanterns hang low enough to light the floor but stay out of the prince's reach. */
    private record LanternRing(int radius, int count, int lowY, int highY) {
    }

    private static final LanternRing[] LANTERN_RINGS = {
            new LanternRing(12, 8, 9, 12), new LanternRing(23, 14, 8, 11), new LanternRing(28, 18, 7, 9)
    };

    @Override
    public int radius() {
        return RADIUS;
    }

    @Override
    public int height() {
        return HEIGHT;
    }

    @Override
    public int arenaRadius() {
        return DOME_INNER_RADIUS;
    }

    @Override
    public EntityType<? extends MoCOgrePrinceEntity> princeType() {
        return ModEntities.MOC_CAVE_OGRE_PRINCE.get();
    }

    @Override
    public BlockPos princeSpot() {
        return new BlockPos(0, 1, 0);
    }

    @Override
    public void build(LairCanvas canvas) {
        this.buildPlinth(canvas);
        this.buildBody(canvas);
        this.buildDome(canvas);
        this.buildPortal(canvas);
        this.buildMinarets(canvas);
        this.buildChhatris(canvas);
        this.carveAbyss(canvas);
        this.buildFloatingPlatform(canvas);
        this.hangLanterns(canvas);
    }

    private void buildPlinth(LairCanvas canvas) {
        canvas.fill(-RADIUS, 0, -RADIUS, RADIUS, 0, RADIUS, LairPalette.stone());
        canvas.fillColumns(0, 0, ColumnShape.squareRing(RADIUS, RADIUS), LairPalette.chiseled());
        int pathEnd = -(ABYSS_RADIUS + RIM_WIDTH + 1);
        canvas.fill(-PATH_HALF_WIDTH, 0, -RADIUS, PATH_HALF_WIDTH, 0, pathEnd, LairPalette.chiseled());
    }

    private void buildBody(LairCanvas canvas) {
        ColumnShape outer = ColumnShape.chamferedSquare(BODY_HALF, CHAMFER);
        ColumnShape inner = ColumnShape.chamferedSquare(INNER_HALF, INNER_CHAMFER);
        ColumnShape wall = outer.minus(inner);
        canvas.fillColumns(1, ROOF_Y - 1, wall, LairPalette.bricks());
        canvas.fillColumns(WALL_BAND_Y, WALL_BAND_Y, wall, LairPalette.chiseled());
        canvas.fillColumns(ROOF_Y - 1, ROOF_Y - 1, wall, LairPalette.chiseled());

        ColumnShape hallOpening = ColumnShape.ellipse(DOME_INNER_RADIUS, DOME_INNER_RADIUS);
        canvas.fillColumns(ROOF_Y, ROOF_Y, outer.minus(hallOpening), LairPalette.bricks());

        ColumnShape parapet = outer.minus(ColumnShape.chamferedSquare(BODY_HALF - 1, CHAMFER));
        canvas.fillColumns(ROOF_Y + 1, ROOF_Y + 1, parapet.and(ColumnShape.checkerboard()), LairPalette.bricks());

        for (int signX : SIGNS) {
            for (int signZ : SIGNS) {
                this.buildPilaster(canvas, signX * BODY_HALF, signZ * CHAMFER_VERTEX);
                this.buildPilaster(canvas, signX * CHAMFER_VERTEX, signZ * BODY_HALF);
            }
        }
    }

    private void buildPilaster(LairCanvas canvas, int x, int z) {
        canvas.fill(x, 1, z, x, ROOF_Y + 2, z, LairPalette.pillar());
        canvas.set(x, ROOF_Y + 3, z, LairPalette.chiseled());
    }

    /** Hollow dome with horizontal chiseled bands, a pillar finial and a glowing tip. */
    private void buildDome(LairCanvas canvas) {
        double outerSquared = (double) DOME_OUTER_RADIUS * DOME_OUTER_RADIUS;
        double innerSquared = (double) DOME_INNER_RADIUS * DOME_INNER_RADIUS;
        int maxRise = (int) Math.floor(DOME_OUTER_RADIUS / DOME_FLATTEN);
        BlockState bricks = LairPalette.bricks();
        BlockState band = LairPalette.chiseled();
        for (int x = -DOME_OUTER_RADIUS; x <= DOME_OUTER_RADIUS; x++) {
            for (int z = -DOME_OUTER_RADIUS; z <= DOME_OUTER_RADIUS; z++) {
                int columnSquared = x * x + z * z;
                if (columnSquared > outerSquared || !canvas.isColumnVisible(x, z)) {
                    continue;
                }
                for (int rise = 0; rise <= maxRise; rise++) {
                    double stretched = rise * DOME_FLATTEN;
                    double distanceSquared = columnSquared + stretched * stretched;
                    if (distanceSquared > outerSquared) {
                        break;
                    }
                    if (distanceSquared > innerSquared) {
                        canvas.set(x, DOME_CENTER_Y + rise, z, rise % DOME_BAND_SPACING == 0 ? band : bricks);
                    }
                }
            }
        }
        int topY = DOME_CENTER_Y + maxRise;
        canvas.fill(0, topY + 1, 0, 0, topY + FINIAL_HEIGHT, 0, LairPalette.pillar());
        canvas.set(0, topY + FINIAL_HEIGHT + 1, 0, LairPalette.chiseled());
        canvas.set(0, topY + FINIAL_HEIGHT + 2, 0, LairPalette.cryingObsidian());
    }

    /** Raised frame in front of the wall, a pointed arch cut through it and two free-standing pillars. */
    private void buildPortal(LairCanvas canvas) {
        int outerZ = -(BODY_HALF + PORTAL_DEPTH);
        int innerZ = -(INNER_HALF + 1);
        canvas.fill(-PORTAL_HALF, 1, outerZ, PORTAL_HALF, PORTAL_HEIGHT, -(BODY_HALF - 1), LairPalette.bricks());
        canvas.fill(-PORTAL_HALF, PORTAL_HEIGHT + 1, outerZ, PORTAL_HALF, PORTAL_HEIGHT + 1, -(BODY_HALF - 1),
                LairPalette.chiseled());

        int doorTopY = DOOR_STRAIGHT_HEIGHT + DOOR_HALF_WIDTH;
        for (int y = 1; y <= doorTopY; y++) {
            int half = DOOR_HALF_WIDTH - Math.max(0, y - DOOR_STRAIGHT_HEIGHT);
            canvas.fill(-half, y, outerZ, half, y, innerZ, LairPalette.air());
            for (int sign : SIGNS) {
                canvas.set(sign * (half + 1), y, outerZ, LairPalette.chiseled());
            }
        }
        for (int sign : SIGNS) {
            canvas.fill(sign * PORTAL_HALF, 1, outerZ, sign * PORTAL_HALF, PORTAL_HEIGHT, outerZ, LairPalette.pillar());
            int porticoZ = outerZ - PORTICO_Z_GAP;
            canvas.fill(sign * PORTICO_X, 1, porticoZ, sign * PORTICO_X, PORTICO_HEIGHT, porticoZ, LairPalette.pillar());
            canvas.set(sign * PORTICO_X, PORTICO_HEIGHT + 1, porticoZ, LairPalette.chiseled());
        }
    }

    private void buildMinarets(LairCanvas canvas) {
        for (int signX : SIGNS) {
            for (int signZ : SIGNS) {
                this.buildMinaret(canvas, signX * MINARET_OFFSET, signZ * MINARET_OFFSET);
            }
        }
    }

    private void buildMinaret(LairCanvas canvas, int cx, int cz) {
        canvas.fill(cx - 2, 1, cz - 2, cx + 2, 3, cz + 2, LairPalette.bricks());
        canvas.fill(cx - 1, 4, cz - 1, cx + 1, MINARET_SHAFT_TOP_Y, cz + 1, LairPalette.pillar());
        for (int balconyY : MINARET_BALCONY_Y) {
            canvas.fill(cx - 2, balconyY, cz - 2, cx + 2, balconyY, cz + 2, LairPalette.chiseled());
        }
        int capY = MINARET_SHAFT_TOP_Y + 1;
        canvas.fill(cx - 2, capY, cz - 2, cx + 2, capY, cz + 2, LairPalette.chiseled());
        canvas.fill(cx - 1, capY + 1, cz - 1, cx + 1, capY + 2, cz + 1, LairPalette.bricks());
        canvas.fill(cx, capY + 3, cz, cx, capY + 5, cz, LairPalette.pillar());
        canvas.set(cx, capY + 6, cz, LairPalette.cryingObsidian());
    }

    private void buildChhatris(LairCanvas canvas) {
        for (int signX : SIGNS) {
            for (int signZ : SIGNS) {
                this.buildChhatri(canvas, signX * CHHATRI_OFFSET, signZ * CHHATRI_OFFSET);
            }
        }
    }

    /** Small open pavilion on the roof: four posts, a flat cap and a tiny dome. */
    private void buildChhatri(LairCanvas canvas, int cx, int cz) {
        for (int postX : SIGNS) {
            for (int postZ : SIGNS) {
                canvas.fill(cx + postX, ROOF_Y + 1, cz + postZ, cx + postX, ROOF_Y + CHHATRI_POST_HEIGHT, cz + postZ,
                        LairPalette.pillar());
            }
        }
        int capY = ROOF_Y + CHHATRI_POST_HEIGHT + 1;
        canvas.fill(cx - 2, capY, cz - 2, cx + 2, capY, cz + 2, LairPalette.chiseled());
        canvas.fill(cx - 1, capY + 1, cz - 1, cx + 1, capY + 1, cz + 1, LairPalette.bricks());
        canvas.set(cx, capY + 2, cz, LairPalette.chiseled());
        canvas.set(cx, capY + 3, cz, LairPalette.pillar());
    }

    /** Cuts the abyss down to the lowest block of the world, so anything that falls ends in the void. */
    private void carveAbyss(LairCanvas canvas) {
        ColumnShape abyss = ColumnShape.ellipse(ABYSS_RADIUS, ABYSS_RADIUS);
        canvas.fillColumns(canvas.bottom(), 0, abyss, LairPalette.air());
        ColumnShape rim = ColumnShape.ellipse(ABYSS_RADIUS + RIM_WIDTH, ABYSS_RADIUS + RIM_WIDTH).minus(abyss);
        canvas.fillColumns(0, 0, rim, LairPalette.chiseled());
    }

    /** Round platform with a rounded underside that tapers into a glowing tip. */
    private void buildFloatingPlatform(LairCanvas canvas) {
        canvas.fillColumns(0, 0, ColumnShape.ellipse(PLATFORM_RADIUS, PLATFORM_RADIUS), LairPalette.chiseled());
        canvas.fillColumns(0, 0, ColumnShape.ellipse(PLATFORM_RADIUS - 1, PLATFORM_RADIUS - 1), LairPalette.obsidian());
        canvas.fillColumns(0, 0, ColumnShape.ellipse(PLATFORM_RADIUS - 3, PLATFORM_RADIUS - 3),
                LairPalette.cryingObsidian());
        for (int depth = 1; depth <= PLATFORM_DEPTH; depth++) {
            int radius = (int) Math.round(PLATFORM_RADIUS * Math.sqrt(1.0D - (double) depth / (PLATFORM_DEPTH + 1)));
            canvas.fillColumns(-depth, -depth, ColumnShape.ellipse(radius, radius), LairPalette.bricks());
        }
        canvas.set(0, -(PLATFORM_DEPTH + 1), 0, LairPalette.cryingObsidian());
    }

    private void hangLanterns(LairCanvas canvas) {
        for (LanternRing ring : LANTERN_RINGS) {
            for (int i = 0; i < ring.count(); i++) {
                double angle = Math.TAU * i / ring.count();
                int x = (int) Math.round(Math.cos(angle) * ring.radius());
                int z = (int) Math.round(Math.sin(angle) * ring.radius());
                this.hangLantern(canvas, x, z, i % 2 == 0 ? ring.lowY() : ring.highY());
            }
        }
    }

    /** The chain starts at the last air block under the dome shell and ends in a lantern at the given height. */
    private void hangLantern(LairCanvas canvas, int x, int z, int lanternY) {
        double gap = DOME_INNER_RADIUS * DOME_INNER_RADIUS - x * x - z * z;
        int anchorY = DOME_CENTER_Y + (int) Math.floor(Math.sqrt(gap) / DOME_FLATTEN);
        for (int y = anchorY; y > lanternY; y--) {
            canvas.set(x, y, z, LairPalette.chain());
        }
        canvas.set(x, lanternY, z, LairPalette.hangingLantern());
    }

    /** The inner end of the pointed-arch portal. */
    @Override
    public List<BlockPos> gateCells() {
        List<BlockPos> cells = new ArrayList<>();
        int innerZ = -(INNER_HALF + 1);
        int doorTopY = DOOR_STRAIGHT_HEIGHT + DOOR_HALF_WIDTH;
        for (int y = 1; y <= doorTopY; y++) {
            int half = DOOR_HALF_WIDTH - Math.max(0, y - DOOR_STRAIGHT_HEIGHT);
            for (int x = -half; x <= half; x++) {
                cells.add(new BlockPos(x, y, innerZ));
            }
        }
        return cells;
    }

}