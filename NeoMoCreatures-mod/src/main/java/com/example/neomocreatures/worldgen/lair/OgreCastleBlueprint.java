package com.example.neomocreatures.worldgen.lair;

import java.util.ArrayList;
import java.util.List;

import com.example.neomocreatures.entity.ogre.MoCOgrePrinceEntity;
import com.example.neomocreatures.init.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Walled castle with four corner towers and a large central hall. Home of the Green Ogre Prince.
 * Both doors are 1 block wide, so the prince (about 2.9 blocks wide) can never leave the hall.
 */
public final class OgreCastleBlueprint implements LairBlueprint {

    private static final int RADIUS = 16;
    private static final int HEIGHT = 18;

    private static final int WALL_INNER = 14;
    private static final int WALL_OUTER = 15;
    private static final int WALL_HEIGHT = 9;

    private static final int TOWER_CENTER = 14;
    private static final int TOWER_HALF = 2;
    private static final int TOWER_HEIGHT = 14;
    private static final int TOWER_BAND_Y = 8;

    private static final int KEEP_HALF = 10;
    private static final int KEEP_ROOF_Y = 13;
    private static final int HALL_HALF = KEEP_HALF - 1;
    private static final int HALL_PILLAR_OFFSET = 5;
    private static final int HALL_CEILING_Y = KEEP_ROOF_Y - 1;

    /** Openings are three blocks high: players fit, a prince (about 4.9 blocks tall) does not. */
    private static final int GATE_HALF_WIDTH = 2;
    private static final int THRONE_DOOR_HALF_WIDTH = 1;

    /** A lantern hanging from a chain of the given length (in blocks) below the hall ceiling. */
    private record LanternSpot(int x, int z, int chainLength) {
    }

    /** Different chain lengths give a staggered look; even the lowest lantern is out of the prince's reach. */
    private static final LanternSpot[] LANTERN_SPOTS = {
            new LanternSpot(-5, 0, 2), new LanternSpot(5, 0, 4), new LanternSpot(0, -5, 3),
            new LanternSpot(0, 5, 1), new LanternSpot(-3, -8, 5), new LanternSpot(3, -8, 2)
    };

    private static final int[] SIGNS = {-1, 1};

    @Override
    public int radius() {
        return RADIUS;
    }

    @Override
    public int height() {
        return HEIGHT;
    }

    @Override
    public EntityType<? extends MoCOgrePrinceEntity> princeType() {
        return ModEntities.MOC_GREEN_OGRE_PRINCE.get();
    }

    @Override
    public BlockPos princeSpot() {
        return new BlockPos(0, 1, 0);
    }

    @Override
    public void build(LairCanvas canvas) {
        canvas.fill(-RADIUS, 0, -RADIUS, RADIUS, 0, RADIUS, LairPalette.stone());
        canvas.fill(-WALL_INNER + 1, 0, -WALL_INNER + 1, WALL_INNER - 1, 0, WALL_INNER - 1, LairPalette.bricks());
        this.buildCurtainWall(canvas);
        this.buildTowers(canvas);
        this.buildKeep(canvas);
    }

    private void buildCurtainWall(LairCanvas canvas) {
        BlockState bricks = LairPalette.bricks();
        ColumnShape wall = ColumnShape.squareRing(WALL_INNER, WALL_OUTER);
        canvas.fillColumns(1, WALL_HEIGHT, wall, bricks);
        canvas.fillColumns(WALL_HEIGHT + 1, WALL_HEIGHT + 1, wall.and(ColumnShape.checkerboard()), bricks);
        this.carveArchedOpening(canvas, GATE_HALF_WIDTH, WALL_INNER, WALL_OUTER);
    }

    private void buildTowers(LairCanvas canvas) {
        for (int signX : SIGNS) {
            for (int signZ : SIGNS) {
                this.buildTower(canvas, signX * TOWER_CENTER, signZ * TOWER_CENTER);
            }
        }
    }

    private void buildTower(LairCanvas canvas, int centerX, int centerZ) {
        ColumnShape body = ColumnShape.square(centerX, centerZ, TOWER_HALF);
        ColumnShape rim = body.minus(ColumnShape.square(centerX, centerZ, TOWER_HALF - 1));
        canvas.fillColumns(1, TOWER_HEIGHT, body, LairPalette.bricks());
        canvas.fillColumns(TOWER_BAND_Y, TOWER_BAND_Y, rim, LairPalette.chiseled());
        canvas.fillColumns(TOWER_HEIGHT + 1, TOWER_HEIGHT + 1, rim.and(ColumnShape.checkerboard()),
                LairPalette.bricks());
    }

    /** Central hall: a 19x19 obsidian arena, 12 blocks high, with four pillars and a throne at the back. */
    private void buildKeep(LairCanvas canvas) {
        canvas.hollowBox(-KEEP_HALF, 0, -KEEP_HALF, KEEP_HALF, KEEP_ROOF_Y, KEEP_HALF, LairPalette.bricks());
        canvas.fill(-HALL_HALF, 0, -HALL_HALF, HALL_HALF, 0, HALL_HALF, LairPalette.cryingObsidian());
        canvas.fillColumns(KEEP_ROOF_Y + 1, KEEP_ROOF_Y + 1,
                ColumnShape.squareRing(KEEP_HALF, KEEP_HALF).and(ColumnShape.checkerboard()), LairPalette.bricks());
        this.carveArchedOpening(canvas, THRONE_DOOR_HALF_WIDTH, KEEP_HALF, KEEP_HALF);
        this.buildHallPillars(canvas);
        this.buildThrone(canvas);
        this.hangLanterns(canvas);
    }

    private void buildHallPillars(LairCanvas canvas) {
        for (int signX : SIGNS) {
            for (int signZ : SIGNS) {
                canvas.fill(signX * HALL_PILLAR_OFFSET, 1, signZ * HALL_PILLAR_OFFSET,
                        signX * HALL_PILLAR_OFFSET, HALL_CEILING_Y, signZ * HALL_PILLAR_OFFSET,
                        LairPalette.pillar());
            }
        }
    }

    private void buildThrone(LairCanvas canvas) {
        canvas.fill(-3, 1, -HALL_HALF, 3, 1, -HALL_HALF + 1, LairPalette.obsidian());
        canvas.fill(-1, 2, -HALL_HALF, 1, 2, -HALL_HALF, LairPalette.chiseled());
        canvas.fill(0, 3, -HALL_HALF, 0, 4, -HALL_HALF, LairPalette.chiseled());
    }

    /** Two full-width rows topped by a row two blocks narrower, cut through the wall between two z values. */
    private void carveArchedOpening(LairCanvas canvas, int halfWidth, int fromZ, int toZ) {
        canvas.fill(-halfWidth, 1, fromZ, halfWidth, 2, toZ, LairPalette.air());
        canvas.fill(-(halfWidth - 1), 3, fromZ, halfWidth - 1, 3, toZ, LairPalette.air());
    }

    /** Hangs each lantern from the hall ceiling on a chain; the prince's smash only reaches two blocks above its feet. */
    private void hangLanterns(LairCanvas canvas) {
        for (LanternSpot spot : LANTERN_SPOTS) {
            int lanternY = HALL_CEILING_Y - spot.chainLength();
            canvas.fill(spot.x(), lanternY + 1, spot.z(), spot.x(), HALL_CEILING_Y, spot.z(), LairPalette.chain());
            canvas.set(spot.x(), lanternY, spot.z(), LairPalette.hangingLantern());
        }
    }

    /** The throne door, sealed once a player is inside the hall. */
    @Override
    public List<BlockPos> gateCells() {
        List<BlockPos> cells = new ArrayList<>();
        for (int x = -THRONE_DOOR_HALF_WIDTH; x <= THRONE_DOOR_HALF_WIDTH; x++) {
            cells.add(new BlockPos(x, 1, KEEP_HALF));
            cells.add(new BlockPos(x, 2, KEEP_HALF));
        }
        cells.add(new BlockPos(0, 3, KEEP_HALF));
        return cells;
    }

    /** The fight starts inside the hall, not in the courtyard. */
    @Override
    public int arenaRadius() {
        return HALL_HALF - 1;
    }

}