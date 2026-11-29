package com.sammy.malum.common.data.attachment.gear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class CurioData {

    public static Codec<CurioData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.optionalFieldOf("watcherNecklaceCooldown", 0).forGetter(c -> c.watcherNecklaceCooldown),
            Codec.INT.optionalFieldOf("hiddenBladeNecklaceCooldown", 0).forGetter(c -> c.hiddenBladeNecklaceCooldown)
    ).apply(obj, CurioData::new));

    public static StreamCodec<ByteBuf, CurioData> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, c -> c.watcherNecklaceCooldown,
        ByteBufCodecs.VAR_INT, c -> c.hiddenBladeNecklaceCooldown,
        CurioData::new
    );

    public int watcherNecklaceCooldown;
    public int hiddenBladeNecklaceCooldown;

    public CurioData() {
    }

    public CurioData(int watcherNecklaceCooldown, int hiddenBladeNecklaceCooldown) {
        this.watcherNecklaceCooldown = hiddenBladeNecklaceCooldown;
        this.hiddenBladeNecklaceCooldown = hiddenBladeNecklaceCooldown;
    }
}