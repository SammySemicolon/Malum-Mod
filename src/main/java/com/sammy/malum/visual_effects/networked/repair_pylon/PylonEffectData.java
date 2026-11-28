package com.sammy.malum.visual_effects.networked.repair_pylon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;

import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;

public record PylonEffectData(BlockPos holderPos) implements NetworkedParticleEffectExtraData {
    public static final Codec<PylonEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockPos.CODEC.fieldOf("holderPos").forGetter(data -> data.holderPos)
    ).apply(instance, PylonEffectData::new));

    public static final StreamCodec<ByteBuf, PylonEffectData> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, PylonEffectData::holderPos,
        PylonEffectData::new
    );
}