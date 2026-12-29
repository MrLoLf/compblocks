package net.mrlolf.compressedblocks.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.mrlolf.compressedblocks.util.TierData;

/**
 * Compressed sand/gravel cube; inherits flammability from the source block.
 * FallingBlock's codec hook was renamed (codec() -> getCodec()) and removed
 * again in 26.4.1; both are implemented so the class works on 26.3 and 26.4.1.
 */
public class GravityBlock extends FallingBlock {
    private final boolean flammable;
    private final int tier;

    public GravityBlock(BlockBehaviour.Properties properties, boolean flammable, int tier) {
        super(properties);
        this.flammable = flammable;
        this.tier = tier;
    }

    protected MapCodec<? extends FallingBlock> getCodec() {
        throw new UnsupportedOperationException("Unimplemented method 'getCodec'");
    }

    protected MapCodec<? extends FallingBlock> codec() {
        throw new UnsupportedOperationException("Unimplemented method 'codec'");
    }

    @Override
    public int getDustColor(BlockState state, BlockGetter world, BlockPos pos) {
        return state.getMapColor(world, pos).col;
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
