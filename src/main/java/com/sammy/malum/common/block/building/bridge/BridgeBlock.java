package com.sammy.malum.common.block.building.bridge;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import team.lodestar.lodestone.modules.toolkit.block.VoxelShapeRotator;

public class BridgeBlock extends Block implements SimpleWaterloggedBlock {

    public static final VoxelShape[] SHAPES = new VoxelShape[]{
            box(0, 0, 0, 16, 16, 16),
            box(0, 2, 0, 16, 16, 16),
            box(0, 4, 0, 16, 16, 16),
            box(0, 6, 0, 16, 16, 16),
            box(0, 8, 0, 16, 16, 16)
    };

    public static final int MAX_DISTANCE = 13;
    public static final IntegerProperty DISTANCE = IntegerProperty.create("distance", 0, MAX_DISTANCE);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

    public BridgeBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(DISTANCE, 0)
                .setValue(WATERLOGGED, false)
                .setValue(AXIS, Direction.Axis.X)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DISTANCE, WATERLOGGED, AXIS);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
        return useContext.getItemInHand().is(asItem());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var pos = context.getClickedPos();
        var level = context.getLevel();
        boolean hasWater = level.getFluidState(pos).getType() == Fluids.WATER;
        var horizontalDirection = context.getHorizontalDirection().getAxis();
        var state = defaultBlockState()
                .setValue(WATERLOGGED, hasWater)
                .setValue(AXIS, horizontalDirection);
        int dist = getDistance(level, state, pos);
        return state.setValue(DISTANCE, dist);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int index = getShapeIndex(state);
        return SHAPES[index];
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        if (state.getValue(WATERLOGGED)) {
            var water = Fluids.WATER;
            level.scheduleTick(currentPos, water, water.getTickDelay(level));
        }

        if (!level.isClientSide()) {
            level.scheduleTick(currentPos, this, 1);
        }

        return state;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int distance = getDistance(level, state, pos);
        var newState = state.setValue(DISTANCE, distance);
        if (distance == MAX_DISTANCE) {
            var value = state.getValue(DISTANCE);
            if (value == MAX_DISTANCE) {
                FallingBlockEntity.fall(level, pos, newState);
            } else {
                level.destroyBlock(pos, true);
            }
        } else if (state != newState) {
            level.setBlock(pos, newState, 3);
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return getDistance(level, state, pos) < MAX_DISTANCE;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    public static int getShapeIndex(BlockState state) {
        int value = state.getValue(DISTANCE);
        if (value == 0) {
            return 0;
        }
        if (value <= 2) {
            return 1;
        }
        if (value <= 5) {
            return 2;
        }
        if (value <= 8) {
            return 3;
        }
        return 4;
    }

    public static int getDistance(BlockGetter level, BlockState bridgeState, BlockPos pos) {
        var mutable = pos.mutable().move(Direction.DOWN);
        var belowState = level.getBlockState(mutable);
        var axis = bridgeState.getValue(AXIS);


        int dist = MAX_DISTANCE;
        if (matches(bridgeState, belowState)) {
            dist = belowState.getValue(DISTANCE);
        } else if (belowState.isFaceSturdy(level, mutable, Direction.UP)) {
            return 0;
        }

        var directions = new Direction[] {
                Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE),
                Direction.fromAxisAndDirection(axis, Direction.AxisDirection.NEGATIVE)
        };
        for (Direction direction : directions) {
            var otherState = level.getBlockState(mutable.setWithOffset(pos, direction));
            if (matches(bridgeState, otherState)) {
                dist = Math.min(dist, otherState.getValue(DISTANCE) + 1);
                if (dist == 1) {
                    break;
                }
            }
        }

        return dist;
    }

    public static boolean matches(BlockState bridgeState, BlockState otherState) {
        if (otherState.getBlock() instanceof BridgeBlock) {
            return otherState.getValue(AXIS).equals(bridgeState.getValue(AXIS));
        }
        return false;
    }
}
