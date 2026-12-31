package com.sammy.malum.common.block.building;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MyriadKnowledgeBlock extends Block {

    public static final IntegerProperty BOOKS = IntegerProperty.create("books", 1, 4);

    public static final VoxelShape[] SHAPES = new VoxelShape[]{
            box(0, 0, 0, 16, 4, 16),
            box(0, 0, 0, 16, 8, 16),
            box(0, 0, 0, 16, 12, 16),
            box(0, 0, 0, 16, 16, 16)
    };

    public MyriadKnowledgeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BOOKS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int index = state.getValue(BOOKS);
        return SHAPES[index];
    }
}
