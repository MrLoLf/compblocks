package net.mrlolf.compressedblocks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.mrlolf.compressedblocks.util.TierData;

/**
 * Inert compressed storage cube; inherits flammability from the source block.
 * Flammability hooks were renamed in 26.4 (getIgniteOdds/getBurnOdds instead
 * of getFireSpreadSpeed/getFlammability); both pairs are implemented so the
 * class works on 26.3 and 26.4.1 runtimes.
 */
public class CompressedBlock extends Block {
    private final boolean flammable;
    private final int tier;

    public CompressedBlock(BlockBehaviour.Properties properties, boolean flammable, int tier) {
        super(properties);
        this.flammable = flammable;
        this.tier = tier;
    }

    @Override
    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return flammable ? TierData.IGNITE_ODDS[tier - 1] : 0;
    }

    @Override
    public int getBurnOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return flammable ? TierData.BURN_ODDS[tier - 1] : 0;
    }

    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return flammable ? TierData.FIRE_SPREAD : 0;
    }

    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return flammable ? TierData.BURN_ODDS[tier - 1] : 0;
    }
}
