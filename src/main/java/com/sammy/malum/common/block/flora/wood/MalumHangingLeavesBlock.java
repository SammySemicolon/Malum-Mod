package com.sammy.malum.common.block.flora.wood;

import com.sammy.malum.registry.common.MalumContent;
import net.minecraft.core.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;

import java.awt.*;

import static com.sammy.malum.MalumMod.RANDOM;
import static net.minecraft.core.Direction.AxisDirection.*;

@SuppressWarnings("NullableProblems")
public class MalumHangingLeavesBlock extends Block implements SimpleWaterloggedBlock, StagedLeavesBlock {

    protected static final VoxelShape SHAPE = Block.box(3.0D, 3.0D, 3.0D, 13.0D, 16.0D, 13.0D);
    public static final BooleanProperty BASE = BooleanProperty.create("base");
    public static final IntegerProperty COLOR = MalumLeavesBlock.COLOR;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public MalumHangingLeavesBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BASE, true).setValue(COLOR, 0).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BASE, COLOR, WATERLOGGED);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        BlockState state = context.getLevel().getBlockState(pos);
        return super.getStateForPlacement(context);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        var axis = facing.getAxis();
        if (axis.isVertical()) {
            if (facing.getAxisDirection().equals(POSITIVE)) {
                if (facingState.hasProperty(COLOR)) {
                    var color = facingState.getValue(COLOR);
                    state = state.setValue(COLOR, color);
                }
            }
            else {
                state = state.setValue(BASE, !facingState.hasProperty(COLOR));
            }
        }
        return !state.canSurvive(level, currentPos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand handIn, BlockHitResult hitResult) {
        if (stack.getItem().equals(MalumContent.Spirits.INFERNAL_SPIRIT.get())) {
            level.setBlockAndUpdate(pos, state.cycle(COLOR));
            player.swing(handIn);
            player.playSound(SoundEvents.BLAZE_SHOOT, 1F, 1.5f + RANDOM.nextFloat() * 0.5f);
            return ItemInteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, handIn, hitResult);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        var block = level.getBlockState(pos.above()).getBlock();
        return block instanceof LeavesBlock || block instanceof MalumHangingLeavesBlock;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext pContext) {
        return SHAPE;
    }

    @Override
    public IntegerProperty getColorProperty() {
        return COLOR;
    }
}