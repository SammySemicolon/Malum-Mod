package com.sammy.malum.client.renderer.block.redstone;

import com.sammy.malum.MalumMod;
import com.sammy.malum.common.block.curiosities.artifice.waveform.wavebanker.WaveBankerBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import team.lodestar.lodestone.modules.core.easing.Easing;

public class WaveBankerRenderer extends SpiritDiodeRenderer<WaveBankerBlockEntity> {

    public WaveBankerRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "malum.waveform_artifice.wavebanker");
    }
}
