package dev.xardas.nekorointegrations.create;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Direction;

/**
 * The side of the cut tree the Create saw faces from, set by the saw mixins just before Create's Dynamic Trees
 * compat runs and cleared after it. Dynamic Trees fells the tree away from that side.
 * Idea from Dynamic Trees - Create by PixellCubed (MIT).
 */
public final class SawCut {
    private static final ThreadLocal<Direction> SIDE = new ThreadLocal<>();

    private SawCut() { }

    public static void set(Direction side) {
        SIDE.set(side);
    }

    /** The side and clears it, so a later cut never reads an old value. */
    @Nullable
    public static Direction take() {
        Direction side = SIDE.get();
        SIDE.remove();
        return side;
    }

    public static void clear() {
        SIDE.remove();
    }
}
