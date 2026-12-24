package com.sammy.malum.client;

import com.sammy.malum.core.systems.spirit.SpiritArcanaType;
import com.sammy.malum.core.systems.spirit.SpiritLike;
import com.sammy.malum.core.systems.spirit.umbral.UmbralSpiritArcanaType;
import net.minecraft.client.renderer.RenderType;
import team.lodestar.lodestone.systems.rendering.StateShards;
import team.lodestar.lodestone.systems.rendering.builder.WorldVFXBuilder;
import team.lodestar.lodestone.modules.rendering.material.LodestoneMaterial;
import team.lodestar.lodestone.modules.rendering.uniform.UniformData;

public class SpiritBasedWorldVFXBuilder extends WorldVFXBuilder {

    public static SpiritBasedWorldVFXBuilder create(SpiritLike spirit) {
        return new SpiritBasedWorldVFXBuilder(spirit.getSpirit());
    }

    public static SpiritBasedWorldVFXBuilder create(SpiritArcanaType spiritType) {
        return new SpiritBasedWorldVFXBuilder(spiritType);
    }

    public final SpiritArcanaType spiritType;

    public SpiritBasedWorldVFXBuilder(SpiritArcanaType spiritType) {
        this.spiritType = spiritType;
    }

    @Override
    public WorldVFXBuilder setRenderType(RenderType renderType) {
        if (spiritType instanceof UmbralSpiritArcanaType && renderType instanceof LodestoneMaterial material) {
            var umbral = material.dynamicCopy("umbral", b -> b.apply(UniformData.LUMINESCENCE_AS_ALPHA));
            return super.setRenderType(umbral);
        }
        return super.setRenderType(renderType);
    }

    @Override
    public WorldVFXBuilder setAlpha(float a) {
        return super.setAlpha(a * spiritType.getAlphaMultiplier());
    }
}