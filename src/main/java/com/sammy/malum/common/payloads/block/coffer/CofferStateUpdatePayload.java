package com.sammy.malum.common.payloads.block.coffer;

import com.sammy.malum.common.block.curiosities.artifice.elemental.ElementalArtificeUpdateData;
import com.sammy.malum.common.block.storage.coffer.CofferStorageData;
import com.sammy.malum.common.payloads.block.BlockEntityDataUpdatePayload;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class CofferStateUpdatePayload extends BlockEntityDataUpdatePayload<CofferStorageData> {

    public CofferStateUpdatePayload(BlockPos pos, CofferStorageData info) {
        super(pos, info);
    }

    public CofferStateUpdatePayload(RegistryFriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, CofferStorageData> getInfoCodec() {
        return CofferStorageData.STREAM_CODEC;
    }
}