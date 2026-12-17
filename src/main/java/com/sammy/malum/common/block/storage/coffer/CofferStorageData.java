package com.sammy.malum.common.block.storage.coffer;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.common.payloads.block.BlockEntityDataUpdatePayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.apache.commons.lang3.ArrayUtils;
import team.lodestar.lodestone.modules.toolkit.codec.LodestoneStreamCodecs;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class CofferStorageData implements BlockEntityDataUpdatePayload.StateUpdatePayloadData {

    public static Codec<CofferStorageData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            PinState.CODEC.listOf().fieldOf("pins").forGetter(CofferStorageData::getPinStates),
            RowFilterData.CODEC.listOf().fieldOf("rows").forGetter(CofferStorageData::getRowFilters)
    ).apply(obj, CofferStorageData::new));

    public static StreamCodec<RegistryFriendlyByteBuf, CofferStorageData> STREAM_CODEC = StreamCodec.composite(
            LodestoneStreamCodecs.knownSizeList(PinState.STREAM_CODEC, 6), CofferStorageData::getPinStates,
            LodestoneStreamCodecs.knownSizeList(RowFilterData.STREAM_CODEC, 6), CofferStorageData::getRowFilters,
            CofferStorageData::new
    );

    public final ImmutableList<PinState> pinStates;
    public final ImmutableList<RowFilterData> rowFilters;

    public CofferStorageData(List<PinState> pinStates, List<RowFilterData> rowFilters) {
        this.pinStates = validatePins(pinStates);
        this.rowFilters = validateRowFilterData(rowFilters);
    }

    public CofferStorageData() {
        this(Collections.emptyList(), Collections.emptyList());
    }

    public ImmutableList<PinState> getPinStates() {
        return pinStates;
    }

    public ImmutableList<RowFilterData> getRowFilters() {
        return rowFilters;
    }

    public PinState getPinState(int index) {
        return getPinStates().get(index);
    }

    public void modifyPin(int index, Consumer<PinState> modifier) {
        modifier.accept(getPinState(index));
    }

    public ImmutableList<PinState> validatePins(List<PinState> pinStates) {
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

    public ImmutableList<RowFilterData> validateRowFilterData(List<RowFilterData> rowFilters) {
        int toAdd = 6;
        ImmutableList.Builder<RowFilterData> builder = ImmutableList.builderWithExpectedSize(6);
        for (int i = 0; i < 6; i++) {
            if (rowFilters.size() <= i) {
                break;
            }
            builder.add(rowFilters.get(i));
            toAdd--;
        }
        for (int i = 0; i < toAdd; i++) {
            builder.add(new RowFilterData());
        }
        return builder.build();
    }

    public boolean[] createPinArray() {
        return ArrayUtils.toPrimitive(pinStates.stream().map(PinState::isActive).toArray(Boolean[]::new));
    }

}
