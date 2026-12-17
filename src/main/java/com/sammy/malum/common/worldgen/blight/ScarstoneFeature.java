package com.sammy.malum.common.worldgen.blight;

import com.sammy.malum.common.block.blight.ColumnarBlightBlock;
import com.sammy.malum.common.block.blight.scarstone.*;
import com.sammy.malum.common.worldgen.WorldgenHelper;
import com.sammy.malum.registry.common.*;
import com.sammy.malum.registry.common.MalumContent;
import net.minecraft.core.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.configurations.*;
import team.lodestar.lodestone.modules.toolkit.worldgen.LodestoneWorldgenBuilder;

import java.util.*;
import java.util.stream.*;

public class ScarstoneFeature extends Feature<NoneFeatureConfiguration> {

    public ScarstoneFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var pos = context.origin();
        generateScarstone(level, pos, 6).place(level);
        return true;
    }

    public static LodestoneWorldgenBuilder generateScarstone(WorldGenLevel level, BlockPos pos, int radius) {
        var random = level.getRandom();

        var builder = LodestoneWorldgenBuilder.create().addAdditionalPlacement(BlightFeature::cleanupFoliage);
        var scarstoneLayer = builder.createLayer();
        var floraLayer = builder.createLayer();

        List<BlockPos> scarredArea = fetchCoveringPositions(level, pos, radius);
        for (BlockPos blockPos : scarredArea) {
            BlockState state = level.getBlockState(blockPos);
            if (state.is(MalumTags.Blocks.BLIGHT_REPLACEABLE) || state.is(MalumTags.Blocks.BLIGHT)) {
                scarstoneLayer.add(blockPos, MalumContent.Blight.SCARSTONE.get()).setImportant();
            }
        }

        List<BlockPos> crystalPositions = WorldgenHelper.shuffle(fetchCoveringPositions(level, pos, radius-1), random);
        if (!crystalPositions.isEmpty()) {
            int floraCount = Math.min(random.nextInt(radius * 2 + 1, radius * 4 + 1), crystalPositions.size() - 1);
            for (BlockPos blockPos : crystalPositions) {
                BlockPos above = blockPos.above();
                BlockState state = level.getBlockState(above);
                if (!state.getFluidState().isEmpty()) {
                    continue;
                }
                if (!state.canBeReplaced()) {
                    continue;
                }
                Block block;
                if (random.nextFloat() < 0.7f) {
                    block = random.nextFloat() < 0.4f ? MalumContent.Blight.LARGE_STRANGE_CRYSTAL.get() : MalumContent.Blight.STRANGE_CRYSTAL.get();
                } else {
                    block = MalumContent.Blight.STRANGEROOT.get();
                }
                var entry = floraLayer.add(above, block).setImportant();
                if (block.equals(MalumContent.Blight.LARGE_STRANGE_CRYSTAL.get())) {
                    entry.addAdditionalPlacement((l, e) -> e.place(l, e.position().above(), e.blockState().setValue(LargeStrangeCrystalBlock.HALF, DoubleBlockHalf.UPPER)));
                }
                floraCount--;
                if (floraCount == 0) {
                    break;
                }
            }
        }
        return builder;
    }
    public static List<BlockPos> fetchCoveringPositions(ServerLevelAccessor level, BlockPos center, int radius) {
        return BlightFeature.fetchCoveringPositions(level, center, radius, ScarstoneFeature::canBeRemoved).stream().filter(
                        p -> {
                            if (level.getBlockState(p).getBlock() instanceof ColumnarBlightBlock) {
                                return false;
                            }
                            BlockState above = level.getBlockState(p.above());
                            return above.canBeReplaced() || above.is(MalumTags.Blocks.BLIGHT_REMOVABLE) || above.is(MalumTags.Blocks.BLIGHTED_PLANTS);
                        })
                .collect(Collectors.toList());
    }
    public static boolean canBeRemoved(BlockState state) {
        return state.canBeReplaced();
    }
}