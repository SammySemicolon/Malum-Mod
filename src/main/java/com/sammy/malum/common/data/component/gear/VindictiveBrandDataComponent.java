package com.sammy.malum.common.data.component.gear;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.StreamCodec;

public record VindictiveBrandDataComponent() {

    public static final VindictiveBrandDataComponent UNIT = new VindictiveBrandDataComponent();
    public static final Codec<VindictiveBrandDataComponent> CODEC = Codec.unit(VindictiveBrandDataComponent::new);

    public static StreamCodec<ByteBuf, VindictiveBrandDataComponent> STREAM_CODEC = StreamCodec.unit(UNIT);

}
