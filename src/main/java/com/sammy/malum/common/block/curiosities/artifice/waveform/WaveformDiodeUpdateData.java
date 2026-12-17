package com.sammy.malum.common.block.curiosities.artifice.waveform;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.common.block.curiosities.artifice.OpenStateUpdateData;
import com.sammy.malum.common.block.curiosities.artifice.RedstoneTimeIntervalType;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public final class WaveformDiodeUpdateData extends OpenStateUpdateData {

    public static final Codec<WaveformDiodeUpdateData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RedstoneTimeIntervalType.CODEC.fieldOf("type").forGetter(WaveformDiodeUpdateData::getType),
            Codec.INT.fieldOf("frequency").forGetter(WaveformDiodeUpdateData::getFrequency),
            Codec.BOOL.fieldOf("open").forGetter(WaveformDiodeUpdateData::isOpen)
    ).apply(instance, WaveformDiodeUpdateData::new));

    public static StreamCodec<RegistryFriendlyByteBuf, WaveformDiodeUpdateData> STREAM_CODEC = StreamCodec.composite(
            RedstoneTimeIntervalType.STREAM_CODEC, WaveformDiodeUpdateData::getType,
            ByteBufCodecs.VAR_INT, WaveformDiodeUpdateData::getFrequency,
            ByteBufCodecs.BOOL, WaveformDiodeUpdateData::isOpen,
            WaveformDiodeUpdateData::new
    );
    private final RedstoneTimeIntervalType type;
    private final int frequency;

    public WaveformDiodeUpdateData(RedstoneTimeIntervalType type, int frequency, boolean open) {
        super(open);
        this.type = type;
        this.frequency = frequency;
    }

    public RedstoneTimeIntervalType getType() {
        return type;
    }

    public int getFrequency() {
        return frequency;
    }

}
