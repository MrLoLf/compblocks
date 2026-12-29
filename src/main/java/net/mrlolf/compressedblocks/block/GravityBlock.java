package net.mrlolf.compressedblocks.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.mrlolf.compressedblocks.util.TierData;

/** Compressed sand/gravel cube; inherits flammability from the source block. */
public class GravityBlock extends FallingBlock {
    private final boolean flammable;
    private final int tier;

    public GravityBlock(BlockBehaviour.Properties properties, boolean flammable, int tier) {
        super(properties);
        this.flammable = flammable;
        this.tier = tier;
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        throw new UnsupportedOperationException("Unimplemented method 'codec'");
    }

    @Override
    public int getDustColor(BlockState state, BlockGetter world, BlockPos pos) {
        return state.getMapColor(world, pos).col;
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
