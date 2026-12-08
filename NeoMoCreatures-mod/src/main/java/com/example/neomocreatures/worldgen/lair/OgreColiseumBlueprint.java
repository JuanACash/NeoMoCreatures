package com.example.neomocreatures.worldgen.lair;

import java.util.ArrayList;
import java.util.List;

import com.example.neomocreatures.entity.ogre.MoCOgrePrinceEntity;
import com.example.neomocreatures.init.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;

/**
 * Roman-style coliseum: an oval arena ringed by stepped stands and a tall outer wall, with a single
 * tunnel running under the stands. Home of the Fire Ogre Prince.
 * The tunnel is 3 blocks high and the prince is about 3.05 blocks tall, so it can never leave the arena.
 * Every layer is an ellipse inset from the outer edge, so changing SEMI_X / SEMI_Z / TIER_COUNT rescales it.
 */
public final class OgreColiseumBlueprint implements LairBlueprint {

    /** Semi-axes of the outer edge: the coliseum is longer along z, where the tunnel entrance lies. */
    private static final int SEMI_X = 19;
    private static final int SEMI_Z = 22;
    private static final int RADIUS = SEMI_Z;
    private static final int HEIGHT = 14;

    private static final int TIER_COUNT = 3;
    private static final int TIER_DEPTH = 2;
    private static final int OUTER_WALL_INSET = 1;
    private static final int OUTER_WALL_DEPTH = 2;
    private static final int STANDS_INSET = OUTER_WALL_INSET + OUTER_WALL_DEPTH;
    private static final int ARENA_INSET = STANDS_INSET + TIER_COUNT * TIER_DEPTH;
    private static final int ARENA_SEMI_Z = SEMI_Z - ARENA_INSET;
    private static final int EMBLEM_INSET = ARENA_INSET + 4;

    /** The first stand doubles as the arena barrier: a 4 blocks high wall the prince cannot climb. */
    private static final int PODIUM_TOP_Y = 4;

    private static final int OUTER_WALL_HEIGHT = 11;
    private static final int OUTER_WALL_BAND_Y = 6;

    private static final int BUTTRESS_COUNT = 12;
    private static final int BUTTRESS_HEIGHT = 12;

    /** Three blocks high: players fit, the prince (about 3.05 blocks tall) does not. */
    private static final int TUNNEL_HALF_WIDTH = 2;
    private static final int TUNNEL_HEIGHT = 3;
    private static final int[] TUNNEL_LANTERN_Z = {14, 17, 20};

    private static final int PORTICO_PILLAR_HEIGHT = 8;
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
        return ModEntities.MOC_FIRE_OGRE_PRINCE.get();
    }

    @Override
    public BlockPos princeSpot() {
        return new BlockPos(0, 1, 0);
    }

    @Override
    public void build(LairCanvas canvas) {
        canvas.fill(-RADIUS, 0, -RADIUS, RADIUS, 0, RADIUS, LairPalette.stone());
        this.buildArena(canvas);
        this.buildStands(canvas);
        this.buildOuterWall(canvas);
        this.buildButtresses(canvas);
        this.carveTunnel(canvas);
        this.buildGatePortico(canvas);
        this.hangTunnelLanterns(canvas);
    }

    /** Ellipse that is {@code blocks} smaller than the outer edge on every side. */
    private static ColumnShape inset(int blocks) {
        return ColumnShape.ellipse(SEMI_X - blocks, SEMI_Z - blocks);
    }

    /** Oval band between two insets; adjacent bands share the same edge, so they never overlap or leave gaps. */
    private static ColumnShape band(int outerInset, int innerInset) {
        return inset(outerInset).minus(inset(innerInset));
    }

    /** Crying obsidian gives light and keeps monsters from spawning on the arena floor. */
    private void buildArena(LairCanvas canvas) {
        canvas.fillColumns(0, 0, inset(ARENA_INSET), LairPalette.cryingObsidian());
        canvas.fillColumns(0, 0, band(EMBLEM_INSET, EMBLEM_INSET + 1), LairPalette.obsidian());
    }

    /** Concentric oval tiers, each one block higher than the previous; the top layer is a different stone. */
    private void buildStands(LairCanvas canvas) {
        for (int tier = 0; tier < TIER_COUNT; tier++) {
            ColumnShape shape = band(ARENA_INSET - (tier + 1) * TIER_DEPTH, ARENA_INSET - tier * TIER_DEPTH);
            int topY = PODIUM_TOP_Y + tier;
            canvas.fillColumns(1, topY - 1, shape, LairPalette.bricks());
            canvas.fillColumns(topY, topY, shape, LairPalette.stone());
        }
        canvas.fillColumns(PODIUM_TOP_Y, PODIUM_TOP_Y, band(ARENA_INSET - 1, ARENA_INSET), LairPalette.chiseled());
    }

    private void buildOuterWall(LairCanvas canvas) {
        ColumnShape wall = band(OUTER_WALL_INSET, STANDS_INSET);
        canvas.fillColumns(1, OUTER_WALL_HEIGHT, wall, LairPalette.bricks());
        canvas.fillColumns(OUTER_WALL_BAND_Y, OUTER_WALL_BAND_Y, wall, LairPalette.chiseled());
        canvas.fillColumns(OUTER_WALL_HEIGHT + 1, OUTER_WALL_HEIGHT + 1, wall.and(ColumnShape.checkerboard()),
                LairPalette.bricks());
    }

    /** Evenly spaced pillars on the outer edge; the ones beside the tunnel entrance are skipped. */
    private void buildButtresses(LairCanvas canvas) {
        for (int i = 0; i < BUTTRESS_COUNT; i++) {
            double angle = Math.TAU * i / BUTTRESS_COUNT;
            int x = (int) Math.round(Math.cos(angle) * SEMI_X);
            int z = (int) Math.round(Math.sin(angle) * SEMI_Z);
            if (z > 0 && Math.abs(x) <= TUNNEL_HALF_WIDTH + 1) {
                continue;
            }
            canvas.fill(x, 1, z, x, BUTTRESS_HEIGHT, z, LairPalette.pillar());
            canvas.set(x, BUTTRESS_HEIGHT + 1, z, LairPalette.chiseled());
        }
    }

    /** Cuts the tunnel from the outside edge to the arena and lays a chiseled strip along its floor. */
    private void carveTunnel(LairCanvas canvas) {
        canvas.fill(-TUNNEL_HALF_WIDTH, 1, ARENA_SEMI_Z, TUNNEL_HALF_WIDTH, TUNNEL_HEIGHT, RADIUS,
                LairPalette.air());
        canvas.fill(0, 0, ARENA_SEMI_Z + 1, 0, 0, RADIUS, LairPalette.chiseled());
    }

    /** Two pillars and a stepped pediment, each course one block narrower than the one below. */
    private void buildGatePortico(LairCanvas canvas) {
        for (int sign : SIGNS) {
            int x = sign * (TUNNEL_HALF_WIDTH + 1);
            canvas.fill(x, 1, RADIUS, x, PORTICO_PILLAR_HEIGHT, RADIUS, LairPalette.pillar());
            canvas.set(x, PORTICO_PILLAR_HEIGHT + 1, RADIUS, LairPalette.chiseled());
        }
        for (int course = 0; course <= TUNNEL_HALF_WIDTH; course++) {
            int halfWidth = TUNNEL_HALF_WIDTH - course;
            int y = TUNNEL_HEIGHT + 1 + course;
            canvas.fill(-halfWidth, y, RADIUS, halfWidth, y, RADIUS, LairPalette.chiseled());
        }
    }

    /** Lanterns hang straight from the tunnel ceiling, which lies under the stands and the outer wall. */
    private void hangTunnelLanterns(LairCanvas canvas) {
        for (int z : TUNNEL_LANTERN_Z) {
            canvas.set(0, TUNNEL_HEIGHT, z, LairPalette.hangingLantern());
        }
    }

    /** One slice of the tunnel, on the arena side, so the whole tunnel stays behind the sealed gate. */
    @Override
    public List<BlockPos> gateCells() {
        List<BlockPos> cells = new ArrayList<>();
        for (int x = -TUNNEL_HALF_WIDTH; x <= TUNNEL_HALF_WIDTH; x++) {
            for (int y = 1; y <= TUNNEL_HEIGHT; y++) {
                cells.add(new BlockPos(x, y, ARENA_SEMI_Z + 1));
            }
        }
        return cells;
    }

    /** The fight starts on the arena floor, not in the tunnel. */
    @Override
    public int arenaRadius() {
        return SEMI_X - ARENA_INSET;
    }

}