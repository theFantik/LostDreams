package net.fantik.lostdreams.block.custom;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public final class RetrowaveGroundBlock extends Block {
    // Bits 0/1 select the two lines of the continuous world grid. Placed blocks use the full tile.
    public static final IntegerProperty PANEL = IntegerProperty.create("panel", 0, 4);

    public RetrowaveGroundBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PANEL, 4));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PANEL);
    }
}
