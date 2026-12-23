package net.mrlolf.compressedblocks.block;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.BlockState;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import com.mojang.serialization.MapCodec;

public class GravityBlock extends FallingBlock {
    public GravityBlock(Settings settings) { super(settings); }
    @Override
    protected MapCodec<? extends FallingBlock> getCodec() {
        throw new UnsupportedOperationException("Unimplemented method 'getCodec'");
    }
    @Override
    public int getColor(BlockState state, BlockView world, BlockPos pos) {
        return state.getMapColor(world, pos).color;
    }
}
