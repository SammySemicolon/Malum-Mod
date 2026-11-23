package com.sammy.malum.common.block.curiosities.artifice.waveform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.modules.toolkit.block.LodestoneEntityBlock;

import java.util.EnumSet;

public abstract class WaveformDiodeBlock<T extends WaveformDiodeBlockEntity> extends LodestoneEntityBlock<T> {

    public static final VoxelShape SHAPE = box(0, 0, 0, 16, 2, 16);

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public static final BooleanProperty POWERING = BooleanProperty.create("powering");
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    public WaveformDiodeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(POWERING, false).setValue(POWERED, false).setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERING, POWERED, OPEN);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /**
     * Should update blockstates.
     * Return true if further updates are required.
     */
    public abstract boolean handleOutputSignal(Level level, BlockPos pos, BlockState state, T diode, int liveSignal);

    /**
     * Should not update blockstates or Block Entity data.
     * Return true if the blockstate or signal output needs to change.
     */
    public abstract boolean acceptInputSignal(Level level, BlockPos pos, BlockState state, T diode, int liveSignal);

    public int redstoneTicksUntilUpdate(Level level, BlockPos pos, BlockState state, T diode, int liveSignal) {
        return Math.max(diode.getAdjustedFrequency(), 1);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.getBlockTicks().willTickThisTick(pos, this)) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof WaveformDiodeBlockEntity spiritDiode)) {
            return;
        }
        var direction = state.getValue(FACING);
        var signalPos = pos.relative(direction);
        int liveSignal = level.getSignal(signalPos, direction);

        if (acceptInputSignal(level, pos, state, (T) spiritDiode, liveSignal)) {
            int delay = redstoneTicksUntilUpdate(level, pos, state, (T) spiritDiode, liveSignal);
            level.scheduleTick(pos, this, delay);
            spiritDiode.acceptedSignal = liveSignal;
        }
        updateState(level, pos, state, (T) spiritDiode);

    }

    @Override
    @SuppressWarnings("unchecked")
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof WaveformDiodeBlockEntity diode)) {
            return;
        }
        T cazt = (T) diode;
        var direction = state.getValue(FACING);
        var signalPos = pos.relative(direction);
        int liveSignal = level.getSignal(signalPos, direction);

        boolean needsUpdate = handleOutputSignal(level, pos, state, cazt, liveSignal);

        updateState(level, pos, state, cazt);

        if (needsUpdate) {
            int delay = redstoneTicksUntilUpdate(level, pos, state, cazt, liveSignal);
            level.scheduleTick(pos, this, delay);
            diode.acceptedSignal = liveSignal;
        }
    }

    public void updateState(Level level, BlockPos pos, BlockState state, T diode) {
        boolean hasSignal = diode.getAcceptedSignal() != 0;
        boolean hasOutput = diode.getOutputSignal() != 0;
        var newState = state.setValue(POWERED, hasSignal).setValue(POWERING, hasOutput);
        if (!state.equals(newState)) {
            level.setBlock(pos, newState, 2);
        }
        notifyNeighborsInFront(level, pos, state.getValue(FACING));
    }

    public void notifyNeighborsInFront(Level level, BlockPos pos, Direction direction) {
        if (EventHooks.onNeighborNotify(level, pos, level.getBlockState(pos), EnumSet.of(direction.getOpposite()), false).isCanceled()) {
            return;
        }
        var blockpos = pos.relative(direction.getOpposite());
        level.neighborChanged(blockpos, this, pos);
        level.updateNeighborsAtExceptFromFacing(blockpos, this, direction);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
        var facing = state.getValue(FACING);
        return facing.getAxis().test(direction);
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        if (!state.getValue(POWERING) || state.getValue(FACING) != side) {
            return 0;
        }
        if (level.getBlockEntity(pos) instanceof WaveformDiodeBlockEntity diode) {
            return diode.getOutputSignal();
        }
        return 0;
	}

    @Override
    public boolean getWeakChanges(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        var direction = pContext.getHorizontalDirection();
        if (pContext.getPlayer() == null || !pContext.getPlayer().isCrouching()) {
            direction = direction.getOpposite();
        }
        return this.defaultBlockState().setValue(FACING, direction);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
