package com.sammy.malum.common.block.curiosities.artifice;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.common.payloads.block.BlockEntityDataUpdatePayload;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Objects;

public class OpenStateUpdateData implements BlockEntityDataUpdatePayload.StateUpdatePayloadData {

    private final boolean open;

    public OpenStateUpdateData(boolean open) {
        this.open = open;
    }

    public boolean isOpen() {
        return open;
    }
}
