package com.sammy.malum.client.model.block;

import com.google.common.collect.Lists;
import com.sammy.malum.common.block.building.TomeBlock;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.MultipartModelData;
import net.neoforged.neoforge.common.util.ConcatenatedListView;

import javax.annotation.Nullable;
import java.util.BitSet;
import java.util.Collections;
import java.util.List;

public class TomeMultiPartModel extends BakedModelWrapper<MultiPartBakedModel> {

    public TomeMultiPartModel(MultiPartBakedModel originalModel) {
        super(originalModel);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction direction, RandomSource random, ModelData modelData, RenderType renderType) {
        if (state == null) {
            return Collections.emptyList();
        }
        BitSet bitset = originalModel.getSelectors(state);
        List<List<BakedQuad>> list = Lists.newArrayList();

        int values = bitset.length();
        long seed = -1;
        for (int i = 0; i < values; i++) {
            if (!bitset.get(i)) {
                continue;
            }
            if (i % 3 == 0) { //Books
                seed = random.nextLong();
            }
            else if (i % 3 == 2) { //Covers
                if (random.nextFloat() > 0.25f) {
                    continue;
                }
            }

            var model = originalModel.selectors.get(i).getRight();

            if (renderType == null || model.getRenderTypes(state, random, modelData).contains(renderType)) {
                var data = MultipartModelData.resolve(modelData, model);

                var nestedRandom = RandomSource.create(seed);
                list.add(model.getQuads(state, direction, nestedRandom, data, renderType));
            }
        }

        return ConcatenatedListView.of(list);
    }
}