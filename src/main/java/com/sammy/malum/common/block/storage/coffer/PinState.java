package com.sammy.malum.common.block.storage.coffer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class PinState {

    public static Codec<PinState> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.BOOL.optionalFieldOf("active", false).forGetter(PinState::isActive),
            Codec.BOOL.optionalFieldOf("locked", false).forGetter(PinState::isLocked)
    ).apply(obj, PinState::new));

    public static StreamCodec<ByteBuf, PinState> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, PinState::isActive,
            ByteBufCodecs.BOOL, PinState::isLocked,
            PinState::new
    );


    protected boolean active;
    protected boolean locked;

    public PinState(boolean active, boolean locked) {
        this.active = active;
        this.locked = locked;
    }

    public PinState() {
    }

    public boolean isActive() {
        return active;
    }

    public void flipActive() {
        if (locked) {
            return;
        }
        active = !active;
    }

    public boolean isLocked() {
        return locked;
    }

    public void flipLocked() {
        locked = !locked;
    }


}
