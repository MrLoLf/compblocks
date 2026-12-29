package net.mrlolf.compressedblocks.util;

/** Per-tier constants shared by all compressed block types and loaders. */
public final class TierData {
    public static final float[] HARDNESS = {2f, 2f, 2f, 2f, 3f, 3f, 4f, 4f};
    public static final float[] RESISTANCE = {40f, 100f, 200f, 1000f, 2000f, 5000f, 10000f, 100000f};
    /** Ignite odds (getIgniteOdds / Fabric igniteOdds) when the source is flammable. */
    public static final int[] IGNITE_ODDS = {10, 10, 10, 15, 15, 20, 20, 30};
    /** Burn odds (getBurnOdds / getFlammability) when the source is flammable. */
    public static final int[] BURN_ODDS = {5, 20, 60, 100, 300, 300, 300, 300};
    /** Fire spread speed (getFireSpreadSpeed) when the source is flammable. */
    public static final int FIRE_SPREAD = 5;

    private TierData() {}
}
