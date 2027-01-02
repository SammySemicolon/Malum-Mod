package com.sammy.malum.common.block.building;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class TomeBlock extends Block {

    public static final IntegerProperty BOOKS = IntegerProperty.create("books", 0, 3);

    public static final VoxelShape[] SHAPES = new VoxelShape[]{
            box(0, 0, 0, 16, 4, 16),
            box(0, 0, 0, 16, 8, 16),
            box(0, 0, 0, 16, 12, 16),
            box(0, 0, 0, 16, 16, 16)
    };

    public TomeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        return !state.canSurvive(level, currentPos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        var blockpos = pos.below();
        var belowBlockState = level.getBlockState(blockpos);
        return belowBlockState.isFaceSturdy(level, blockpos, Direction.UP);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
        int index = state.getValue(BOOKS);
        if (useContext.getItemInHand().is(this.asItem()) && index < 3) {
            return !useContext.replacingClickedOnBlock() || useContext.getClickedFace() == Direction.UP;
        }
        return false;
    }

    @Override
    protected boolean canBeReplaced(BlockState state, Fluid fluid) {
        return state.getValue(BOOKS) < 3;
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

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var state = level.getBlockState(pos);
        if (state.getBlock() instanceof TomeBlock) {
            int value = state.getValue(BOOKS);
            if (value < 3) {
                return state.setValue(BOOKS, value+1);
            }
        }
        return defaultBlockState();
    }
}
