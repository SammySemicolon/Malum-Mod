package com.sammy.malum.visual_effects.networked.blight;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectType;
import io.netty.buffer.ByteBuf;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;

import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public abstract class BlightParticleEffect extends MalumNetworkedParticleEffectType<BlightParticleEffect.BlightEffectData> {

    public record BlightEffectData(List<BlockPos> affectedArea) implements NetworkedParticleEffectExtraData {
        public static final Codec<BlightEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockPos.CODEC.listOf().fieldOf("affectedArea").forGetter(BlightEffectData::affectedArea)
        ).apply(instance, BlightEffectData::new));

        public static final StreamCodec<ByteBuf, BlightEffectData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.<ByteBuf, BlockPos>list().apply(BlockPos.STREAM_CODEC), BlightEffectData::affectedArea,
            BlightEffectData::new
        );
    }
    public BlightParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(BlightEffectData.STREAM_CODEC);
    }
}