package com.sammy.malum.datagen.block;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.neoforged.neoforge.client.model.generators.*;
import team.lodestar.lodestone.modules.datagen.DatagenSystemCommons;
import team.lodestar.lodestone.modules.datagen.ItemModelSmithTypes;
import team.lodestar.lodestone.modules.datagen.providers.block.LodestoneBlockModelProvider;
import team.lodestar.lodestone.modules.datagen.providers.block.LodestoneBlockStateSystem;
import team.lodestar.lodestone.modules.datagen.smith.blockstate.BlockStateSmith;
import team.lodestar.lodestone.modules.datagen.smith.itemmodel.*;

import java.util.ArrayList;
import java.util.List;

public class VariedBlockStateSmithTypes {

    public static final ConfiguredItemModelSmith AFFIXED = ItemModelSmithTypes.BLOCK_MODEL_ITEM.addModelParentAffix("0");

    public static BlockStateSmith<Block> VARIED_FULL_BLOCK = variedBlock(Block.class, VariedModelMapping.FULL_BLOCK);
    public static BlockStateSmith<Block> BOOKSHELF_BLOCK = variedBlock(Block.class, VariedModelMapping.BOOKSHELF_BLOCK);
    public static BlockStateSmith<StairBlock> VARIED_STAIRS_BLOCK = variedBlock(StairBlock.class, VariedModelMapping.STAIRS_BLOCK);
    public static BlockStateSmith<SlabBlock> VARIED_SLAB_BLOCK = variedBlock(SlabBlock.class, VariedModelMapping.SLAB_BLOCK);
    public static BlockStateSmith<WallBlock> VARIED_WALL_BLOCK = new BlockStateSmith<>(WallBlock.class, AFFIXED, VariedBlockStateSmithTypes::variedWallBlock);

    public static <T extends Block> BlockStateSmith<T> variedBlock(Class<T> blockClass, VariedModelMapping mapping) {
        return new BlockStateSmith<>(blockClass, AFFIXED, (block, provider) -> {
            var name = provider.getBlockName(block).replaceFirst("_(slab|stairs)", "");
            var textures = gatherTextures(provider, name);
            provider.getVariantBuilder(block).forAllStates(state -> gatherModels(provider, state, textures, mapping));
        });
    }

    private static ConfiguredModel[] gatherModels(LodestoneBlockStateSystem provider, BlockState state, List<ResourceLocation> textures, VariedModelMapping mapping) {
        int amount = textures.size();
        var name = provider.getBlockName(state.getBlock());
        int last = amount - 1;
        var builder = ConfiguredModel.builder();
        for (int i = 0; i < amount; i++) {
            var texture = textures.get(i);
            mapping.writeModel(provider, builder, state, texture, name+i);
            if (i == 0) {
                builder.weight(amount);
            }
            if (i != last) {
                builder = builder.nextModel();
            }
        }
        return builder.build();
    }

    public interface VariedModelMapping {

        VariedModelMapping FULL_BLOCK = (provider, builder, state, texture, modelName) -> builder.modelFile(provider.models().cubeAll(modelName, texture));
        VariedModelMapping BOOKSHELF_BLOCK = (provider, builder, state, texture, modelName) -> builder.modelFile(provider.models().cubeColumn(modelName, texture, provider.getBlockTexture(state.getBlock()).withSuffix("_end")));

        VariedModelMapping SLAB_BLOCK = (provider, builder, state, texture, modelName) -> {
            var models = provider.models();
            var type = state.getValue(SlabBlock.TYPE);
            var model = switch (type) {
                case DOUBLE -> models.getUncheckedFile(texture.withPath(s -> s.replace("_slab", "")));
                case BOTTOM -> models.slab(modelName + "_bottom", texture, texture, texture);
                case TOP -> models.slabTop(modelName + "_top", texture, texture, texture);
            };

            builder.modelFile(model);
        };
        VariedModelMapping STAIRS_BLOCK = (provider, builder, state, texture, modelName) -> {
            var models = provider.models();
            var facing = state.getValue(StairBlock.FACING);
            var half = state.getValue(StairBlock.HALF);
            var shape = state.getValue(StairBlock.SHAPE);
            int yRot = (int)facing.getClockWise().toYRot();
            if (shape == StairsShape.INNER_LEFT || shape == StairsShape.OUTER_LEFT) {
                yRot += 270;
            }

            if (shape != StairsShape.STRAIGHT && half == Half.TOP) {
                yRot += 90;
            }

            yRot %= 360;
            boolean uvlock = yRot != 0 || half == Half.TOP;

            ModelFile model;
            if (shape.equals(StairsShape.STRAIGHT)) {
                model = models.stairs(modelName, texture, texture, texture);
            }
            else if (!shape.equals(StairsShape.INNER_LEFT) && !shape.equals(StairsShape.INNER_RIGHT)){
                model = models.stairsOuter(modelName + "_outer", texture, texture, texture);
            }
            else {
                model = models.stairsInner(modelName + "_inner", texture, texture, texture);
            }
            builder.modelFile(model).rotationX(half == Half.BOTTOM ? 0 : 180).rotationY(yRot).uvLock(uvlock);
        };

        void writeModel(LodestoneBlockStateSystem provider, ConfiguredModel.Builder<?> builder, BlockState state, ResourceLocation texture, String modelName);
    }

    //TODO: make walls work with this whole system we now have here
    public static void variedWallBlock(WallBlock block, LodestoneBlockStateSystem provider) {
        var name = provider.getBlockName(block);
        var baseTextureName = name.replace("_wall", "");

        var textures = gatherTextures(provider, baseTextureName);
        int amount = textures.size();

        var postModels = new ArrayList<ModelFile>();
        var propModels = new ArrayList<ModelFile>();
        for (int i = 0, texturesSize = textures.size(); i < texturesSize; i++) {
            var texture = textures.get(i);
            var modelName = name + i;

            postModels.add(provider.models().wallPost(modelName + "_post", texture));
            propModels.add(provider.models().wallSide(modelName + "_side", texture));
            propModels.add(provider.models().wallSideTall(modelName + "_side_tall", texture));
        }


        var builder = provider.getMultipartBuilder(block);
        var part = builder.part();

        for (int i = 0; i < amount; i++) {
            var modelFile = postModels.get(i);
            part.modelFile(modelFile);
            if (i != amount -1) {
                part = part.nextModel();
            }
        }

        part.addModel().condition(WallBlock.UP, true).end();
        BlockStateProvider.WALL_PROPS.forEach((key, value) -> {
            var sidePart = builder.part();
            var tallSidePart = builder.part();
            for (int i = 0; i < amount; i++) {
                var sideModel = propModels.get(i * 2);
                int rotation = (((int) key.toYRot()) + 180) % 360;
                var tallSideModel = propModels.get(i * 2 + 1);
                sidePart.modelFile(sideModel).rotationY(rotation).uvLock(true);
                tallSidePart.modelFile(tallSideModel).rotationY(rotation).uvLock(true);
                if (i != amount - 1) {
                    sidePart = sidePart.nextModel();
                    tallSidePart = tallSidePart.nextModel();
                }
            }

            sidePart.addModel().condition(value, WallSide.LOW);
            tallSidePart.addModel().condition(value, WallSide.TALL);
        });
    }

    public static List<ResourceLocation> gatherTextures(LodestoneBlockStateSystem provider, String baseTextureName) {
        int gatheredTextures = 0;
        ArrayList<ResourceLocation> textures = new ArrayList<>();
        while (true) {
            var texture = provider.getBlockTexture(baseTextureName + gatheredTextures);
            ResourceLocation checkAhead = DatagenSystemCommons.BLOCK_TEXTURE.apply(texture, "block/").orElseThrow();
            if (!provider.models().existingFileHelper.exists(checkAhead, ModelProvider.TEXTURE)) {
                break;
            }
            textures.add(texture);
            gatheredTextures++;
        }
        return textures;
    }
}