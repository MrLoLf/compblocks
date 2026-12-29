package net.mrlolf.compressedblocks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.mrlolf.compressedblocks.util.TierData;

/** Compressed log/pillar cube; inherits flammability from the source block. */
public class CompressedPillarBlock extends RotatedPillarBlock {
    private final boolean flammable;
    private final int tier;

    public CompressedPillarBlock(BlockBehaviour.Properties properties, boolean flammable, int tier) {
        super(properties);
        this.flammable = flammable;
        this.tier = tier;
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return flammable ? TierData.BURN_ODDS[tier - 1] : 0;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return flammable ? TierData.FIRE_SPREAD : 0;
    }
}
