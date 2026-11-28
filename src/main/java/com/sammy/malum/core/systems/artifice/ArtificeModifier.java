package com.sammy.malum.core.systems.artifice;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ArtificeModifier(ArtificeAttributeType attribute, float value) {
    public static Codec<ArtificeModifier> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ArtificeAttributeType.CODEC.fieldOf("attribute").forGetter(ArtificeModifier::attribute),
            Codec.FLOAT.fieldOf("value").forGetter(ArtificeModifier::value)
    ).apply(instance, ArtificeModifier::new));

    public static final StreamCodec<ByteBuf, ArtificeModifier> STREAM_CODEC = StreamCodec.composite(
        ArtificeAttributeType.STREAM_CODEC, ArtificeModifier::attribute,
        ByteBufCodecs.FLOAT, ArtificeModifier::value,
        ArtificeModifier::new
    );
}