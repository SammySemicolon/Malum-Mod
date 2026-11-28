package com.sammy.malum.common.data.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

public record CatalystFlingerStateComponent(int timer, int state, int stashedState) {

    public CatalystFlingerStateComponent() {
        this(0, 0, 0);
    }

    public static Codec<CatalystFlingerStateComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("timer").forGetter(CatalystFlingerStateComponent::timer),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("state").forGetter(CatalystFlingerStateComponent::state),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("stashed_state").forGetter(CatalystFlingerStateComponent::stashedState)
    ).apply(instance, CatalystFlingerStateComponent::new));

    public static StreamCodec<ByteBuf, CatalystFlingerStateComponent> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, CatalystFlingerStateComponent::timer,
        ByteBufCodecs.VAR_INT, CatalystFlingerStateComponent::state,
        ByteBufCodecs.VAR_INT, CatalystFlingerStateComponent::stashedState,
        CatalystFlingerStateComponent::new
    );

}
