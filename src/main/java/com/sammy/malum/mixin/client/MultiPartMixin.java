package com.sammy.malum.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sammy.malum.client.model.block.TomeMultiPartModel;
import com.sammy.malum.common.block.building.TomeBlock;
import net.minecraft.client.renderer.block.model.multipart.MultiPart;
import net.minecraft.client.resources.model.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiPart.class)
public class MultiPartMixin {

    @Shadow @Final private StateDefinition<Block, BlockState> definition;

    @WrapOperation(method = "bake", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/MultiPartBakedModel$Builder;build()Lnet/minecraft/client/resources/model/BakedModel;"))
    private BakedModel malum$bakeTomeModel(MultiPartBakedModel.Builder instance, Operation<BakedModel> original) {
        Block block = definition.getOwner();
        MultiPartBakedModel call = (MultiPartBakedModel) original.call(instance);
        if (block instanceof TomeBlock) {
            return new TomeMultiPartModel(call);
        }
        return call;
    }
}
