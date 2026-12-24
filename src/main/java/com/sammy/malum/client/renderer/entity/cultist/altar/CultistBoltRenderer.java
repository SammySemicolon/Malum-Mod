package com.sammy.malum.client.renderer.entity.cultist.altar;

import com.sammy.malum.client.renderer.entity.bolt.AbstractBoltEntityRenderer;
import com.sammy.malum.common.entity.mob.cultist.altar.projectile.CursedBoltProjectile;
import com.sammy.malum.registry.client.MalumRenderTypeTokens;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import team.lodestar.lodestone.modules.rendering.LodestoneMaterials;
import team.lodestar.lodestone.modules.rendering.material.LodestoneMaterial;
import team.lodestar.lodestone.modules.rendering.uniform.UniformData;

public class CultistBoltRenderer extends AbstractBoltEntityRenderer<CursedBoltProjectile> {
    public CultistBoltRenderer(EntityRendererProvider.Context context) {
        super(context, CursedBoltProjectile.CULTIST_RED, CursedBoltProjectile.CULTIST_CRIMSON);
    }

    @Override
    public LodestoneMaterial getTrailRenderType(boolean isTransparent) {
        return LodestoneMaterials.TRANSPARENT_TWO_SIDED_TEXTURE_TRIANGLE.apply(MalumRenderTypeTokens.CONCENTRATED_TRAIL.withUniformData(UniformData.LUMINESCENCE_AS_ALPHA));
    }

    @Override
    public float getScaleMultiplier() {
        return 0.6f;
    }
}
