package com.sammy.malum.common.payloads.block.waveform;

import com.sammy.malum.common.block.curiosities.artifice.waveform.WaveformDiodeUpdateData;
import com.sammy.malum.common.payloads.block.BlockEntityDataUpdatePayload;
import io.netty.buffer.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;

public class WaveformDiodeStateUpdatePayload extends BlockEntityDataUpdatePayload<WaveformDiodeUpdateData> {

    public WaveformDiodeStateUpdatePayload(BlockPos pos, WaveformDiodeUpdateData info) {
        super(pos, info);
    }

    public WaveformDiodeStateUpdatePayload(RegistryFriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, WaveformDiodeUpdateData> getInfoCodec() {
        return WaveformDiodeUpdateData.STREAM_CODEC;
    }
}