package com.sammy.malum.client.renderer.entity.bolt.wand;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.sammy.malum.common.entity.bolt.wand.ArcaneBolt;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.modules.core.easing.EasingSequence;
import team.lodestar.lodestone.modules.rendering.vfx.body.trail.TrailVFXBody;
import team.lodestar.lodestone.modules.rendering.LodestoneMaterials;
import team.lodestar.lodestone.modules.rendering.vfx.MaterialData;
import team.lodestar.lodestone.modules.rendering.vfx.data.VFXDataType;
import team.lodestar.lodestone.modules.rendering.vfx.data.vertex.VertexDataType;

import static com.sammy.malum.registry.client.MalumRenderTypeTokens.*;
import static net.minecraft.client.renderer.RenderStateShard.*;

public class ArcaneBoltRenderer extends EntityRenderer<ArcaneBolt> {

    protected static final EasingSequence WIDTH = EasingSequence.create()
            .then(0.75f).setEasing(Easing.SINE_IN_OUT)
            .then(0).setDuration(0.25f).setEasing(Easing.LINEAR)
            .buildSequence();

    protected static final TrailVFXBody TRAIL = TrailVFXBody.create(DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP).setWidth(WIDTH)
            .addModifier(b -> {
                float delta = b.access(VFXDataType.TRAIL).getDelta();
                b.access(VertexDataType.COLOR).setAlpha(delta);
            });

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

        for (int i = 0; i < 2; i++) {
            boolean isSecondary = i == 1;
            var definition = entity.getTrailDefinition(isSecondary);
            var material = LodestoneMaterials.ADDITIVE_TEXTURE.apply(CONCENTRATED_TRAIL.withStateData(NO_CULL));
            TRAIL.setDefinition(definition).setMaterial(material);
            TRAIL.render();
        }

        super.render(entity, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
    }

    @Override
    public ResourceLocation getTextureLocation(ArcaneBolt entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}