package com.sammy.malum.common.block.building.bridge;

import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BridgeBlockItem extends BlockItem {
    public BridgeBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Nullable
    @Override
    public BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        var pos = context.getClickedPos();
        var level = context.getLevel();
        var state = level.getBlockState(pos);
        var block = getBlock();
        if (!state.is(block)) {
            return context;
        } else {
            Direction direction;
            if (context.isSecondaryUseActive()) {
                direction = context.isInside() ? context.getClickedFace().getOpposite() : context.getClickedFace();
            } else {
                direction = context.getClickedFace() == Direction.UP ? context.getHorizontalDirection() : Direction.UP;
            }

            int i = 0;
            var mutable = pos.mutable().move(direction);

            while (i < BridgeBlock.MAX_DISTANCE) {
                if (!level.isClientSide && !level.isInWorldBounds(mutable)) {
                    int buildHeight = level.getMaxBuildHeight();
                    if (context.getPlayer() instanceof ServerPlayer serverPlayer && mutable.getY() >= buildHeight) {
                        serverPlayer.sendSystemMessage(Component.translatable("build.tooHigh", buildHeight - 1).withStyle(ChatFormatting.RED), true);
                    }
                    break;
                }

                state = level.getBlockState(mutable);
                if (!state.is(block)) {
                    if (state.canBeReplaced(context)) {
                        return BlockPlaceContext.at(context, mutable, direction);
                    }
                    break;
                }

                mutable.move(direction);
                if (direction.getAxis().isHorizontal()) {
                    i++;
                }
            }

            return null;
        }
    }

    @Override
    protected boolean mustSurvive() {
        return false;
    }
}
