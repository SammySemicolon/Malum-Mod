package com.sammy.malum.client.renderer.block.banner;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sammy.malum.*;
import com.sammy.malum.client.renderer.texture.*;
import com.sammy.malum.client.renderer.texture.request.*;
import com.sammy.malum.client.texture.*;
import com.sammy.malum.common.block.building.banner.alchemized.AlchemizedBannerBlockEntity;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.*;
import org.joml.Vector3f;
import team.lodestar.lodestone.modules.rendering.LodestoneMaterials;
import team.lodestar.lodestone.systems.rendering.builder.WorldVFXBuilder;
import team.lodestar.lodestone.systems.rendering.rendeertype.TextureMaterialToken;

public class AlchemizedBannerRenderer extends MalumBannerRenderer<AlchemizedBannerBlockEntity> {
    public AlchemizedBannerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void renderBanner(AlchemizedBannerBlockEntity blockEntity, PoseStack poseStack, WorldVFXBuilder builder, Vector3f[] vertices) {
        var color = blockEntity.color;
        var texture = MalumMod.malumPath("textures/block/banners/alchemized_banner.png");
        if (color != DyeColor.WHITE) {
            var output = texture.withPath(s -> s.replace(".png", "_" + color.getName() + ".png"));
            var request = VFXBuilderTextureRenderRequest.paletteSwap(output, TextureLoaderReloadListener.DATA.woolColors, color)
                    .setDrawnTexture(texture);

            var dynamicTexture = DynamicTextureRenderer.create(request)
                    .setTextureSize(16, 32)
                    .bakeTexture();
            if (dynamicTexture == null) {
                return;
            }
            texture = request.getWriteLocation();
        }
        var token = TextureMaterialToken.createToken(texture);
        var banner = LodestoneMaterials.CUTOUT_TEXTURE.apply(token.withStateData(RenderStateShard.NO_CULL));
        builder.setRenderType(banner).renderQuad(poseStack, vertices);
    }


}
