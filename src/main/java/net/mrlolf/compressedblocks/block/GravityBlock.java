package net.mrlolf.compressedblocks.block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class GravityBlock extends FallingBlock {
    public GravityBlock(BlockBehaviour.Properties settings) { super(settings); }
    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        throw new UnsupportedOperationException("Unimplemented method 'codec'");
    }
    @Override
    public int getDustColor(BlockState state, BlockGetter world, BlockPos pos) {
        return state.getMapColor(world, pos).col;
    }
}
