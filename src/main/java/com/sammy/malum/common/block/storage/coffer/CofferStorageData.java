package com.sammy.malum.common.block.storage.coffer;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.common.block.curiosities.artifice.elemental.ElementalArtificeUpdateData;
import com.sammy.malum.common.data.attachment.abilities.WandSpellData;
import com.sammy.malum.common.payloads.block.BlockEntityDataUpdatePayload;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.apache.commons.lang3.ArrayUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class CofferStorageData implements BlockEntityDataUpdatePayload.StateUpdatePayloadData {

    public static Codec<CofferStorageData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            PinState.CODEC.listOf().fieldOf("locked").forGetter(c -> c.pinStates)
    ).apply(obj, CofferStorageData::new));

    public static StreamCodec<ByteBuf, CofferStorageData> STREAM_CODEC = StreamCodec.composite(
            StreamCodec.of((buf, value) -> {
                for (int i = 0; i < 6; i++) {
                    PinState.STREAM_CODEC.encode(buf, value.get(i));
                }
            }, buf -> {
                ImmutableList.Builder<PinState> array = ImmutableList.builderWithExpectedSize(6);
                for (int i = 0; i < 6; i++) {
                    array.add(PinState.STREAM_CODEC.decode(buf));
                }
                return array.build();
            }), CofferStorageData::getPinStates,
            CofferStorageData::new
    );

    public final ImmutableList<PinState> pinStates;

    public CofferStorageData(List<PinState> pinStates) {
        this.pinStates = validate(pinStates);
    }

    public CofferStorageData() {
        this(Collections.emptyList());
    }

    public ImmutableList<PinState> getPinStates() {
        return pinStates;
    }

    public PinState getPinState(int index) {
        return getPinStates().get(index);
    }

    public void modifyPin(int index, Consumer<PinState> modifier) {
        modifier.accept(getPinState(index));
    }

    public ImmutableList<PinState> validate(List<PinState> pinStates) {
        int toAdd = 6;
        ImmutableList.Builder<PinState> builder = ImmutableList.builderWithExpectedSize(6);
        for (int i = 0; i < 6; i++) {
            if (pinStates.size() <= i) {
                break;
            }
            builder.add(pinStates.get(i));
            toAdd--;
        }
        for (int i = 0; i < toAdd; i++) {
            builder.add(new PinState());
        }
        return builder.build();
    }

    public boolean[] createPinArray() {
        return ArrayUtils.toPrimitive(pinStates.stream().map(PinState::isActive).toArray(Boolean[]::new));
    }

    public static class PinState {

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
            active = !active;
        }

        public boolean isLocked() {
            return locked;
        }

        public void flipLocked() {
            locked = !locked;
        }
    }
}
