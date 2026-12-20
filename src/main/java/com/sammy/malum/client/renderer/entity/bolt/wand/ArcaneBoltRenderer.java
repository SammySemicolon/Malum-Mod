package com.sammy.malum.client.renderer.entity.bolt.wand;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sammy.malum.client.RenderUtils;
import com.sammy.malum.common.entity.bolt.AbstractBoltProjectile;
import com.sammy.malum.common.entity.bolt.wand.ArcaneBolt;
import com.sammy.malum.registry.client.MalumRenderTypeTokens;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.modules.rendering.trail.TrailVFXBody;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.builder.VFXBuilders;
import team.lodestar.lodestone.systems.rendering.builder.WorldVFXBuilder;
import team.lodestar.lodestone.systems.rendering.rendeertype.LodestoneRenderTypeBuilder;
import team.lodestar.lodestone.systems.rendering.uniform.UniformData;

import java.awt.*;

public class ArcaneBoltRenderer extends EntityRenderer<ArcaneBolt> {

    public ArcaneBoltRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0;
        this.shadowStrength = 0;
    }

    @Override
    public boolean shouldRender(ArcaneBolt entity, Frustum camera, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(ArcaneBolt entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn) {
        if (entity.isAwaitingSpawn()) {
            return;
        }
        TrailVFXBody
        super.render(entity, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
    }

    @Override
    public ResourceLocation getTextureLocation(ArcaneBolt entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}