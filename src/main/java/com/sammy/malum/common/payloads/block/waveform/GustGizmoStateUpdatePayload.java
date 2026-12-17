package com.sammy.malum.common.payloads.block.waveform;

import com.sammy.malum.common.block.curiosities.artifice.elemental.ElementalArtificeUpdateData;
import com.sammy.malum.common.payloads.block.BlockEntityDataUpdatePayload;
import io.netty.buffer.*;
import net.minecraft.core.*;
import net.minecraft.network.*;
import net.minecraft.network.codec.*;

public class GustGizmoStateUpdatePayload extends BlockEntityDataUpdatePayload<ElementalArtificeUpdateData> {

    public GustGizmoStateUpdatePayload(BlockPos pos, ElementalArtificeUpdateData info) {
        super(pos, info);
    }

    public GustGizmoStateUpdatePayload(RegistryFriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, ElementalArtificeUpdateData> getInfoCodec() {
        return ElementalArtificeUpdateData.STREAM_CODEC;
    }
}