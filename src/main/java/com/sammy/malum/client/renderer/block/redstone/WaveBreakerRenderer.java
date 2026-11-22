package com.sammy.malum.client.renderer.block.redstone;

import com.sammy.malum.MalumMod;
import com.sammy.malum.common.block.curiosities.artifice.waveform.wavebreaker.WaveBreakerBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;


public class WaveBreakerRenderer extends SpiritDiodeRenderer<WaveBreakerBlockEntity> {

    public WaveBreakerRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "malum.waveform_artifice.wavebreaker");
    }
}
