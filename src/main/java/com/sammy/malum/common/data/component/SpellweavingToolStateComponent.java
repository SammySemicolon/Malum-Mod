package com.sammy.malum.common.data.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

public record SpellweavingToolStateComponent(boolean isPrimed, int timer) {

    public SpellweavingToolStateComponent() {
        this(false, 0);
    }

    public static Codec<SpellweavingToolStateComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.fieldOf("isPrimed").forGetter(SpellweavingToolStateComponent::isPrimed),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("timer").forGetter(SpellweavingToolStateComponent::timer)
    ).apply(instance, SpellweavingToolStateComponent::new));

    public static StreamCodec<ByteBuf, SpellweavingToolStateComponent> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL, SpellweavingToolStateComponent::isPrimed,
        ByteBufCodecs.VAR_INT, SpellweavingToolStateComponent::timer,
        SpellweavingToolStateComponent::new
    );

}
