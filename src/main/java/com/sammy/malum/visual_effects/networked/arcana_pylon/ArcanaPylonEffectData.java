package com.sammy.malum.visual_effects.networked.arcana_pylon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ArcanaPylonEffectData(float intensity) implements NetworkedParticleEffectExtraData {
    public static final Codec<ArcanaPylonEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("intensity").forGetter(data -> data.intensity)
    ).apply(instance, ArcanaPylonEffectData::new));

    public static final StreamCodec<ByteBuf, ArcanaPylonEffectData> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.FLOAT, ArcanaPylonEffectData::intensity,
        ArcanaPylonEffectData::new
    );
}