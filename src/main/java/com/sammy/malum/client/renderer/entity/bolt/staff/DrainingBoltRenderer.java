package com.sammy.malum.client.renderer.entity.bolt.staff;

import com.sammy.malum.client.renderer.entity.bolt.AbstractBoltEntityRenderer;
import com.sammy.malum.common.entity.bolt.staff.DrainingBolt;
import com.sammy.malum.common.item.curiosities.weapons.staff.*;
import com.sammy.malum.registry.client.MalumRenderTypeTokens;
import net.minecraft.client.renderer.entity.*;
import team.lodestar.lodestone.modules.rendering.LodestoneMaterials;
import team.lodestar.lodestone.modules.rendering.material.LodestoneMaterial;
import team.lodestar.lodestone.modules.rendering.uniform.UniformData;

public class DrainingBoltRenderer extends AbstractBoltEntityRenderer<DrainingBolt> {

    public DrainingBoltRenderer(EntityRendererProvider.Context context) {
        super(context, ErosionScepterItem.MALIGNANT_PURPLE, ErosionScepterItem.MALIGNANT_BLACK);
    }

    @Override
    public LodestoneMaterial getTrailRenderType(boolean isTransparent) {
        return LodestoneMaterials.TRANSPARENT_TWO_SIDED_TEXTURE_TRIANGLE.apply(MalumRenderTypeTokens.CONCENTRATED_TRAIL.withUniformData(UniformData.LUMINESCENCE_AS_ALPHA));
    }

    @Override
    public float getAlphaMultiplier() {
        return 1.8f;
    }

    @Override
    public float getScaleMultiplier() {
        return 1.6f;
    }
}
