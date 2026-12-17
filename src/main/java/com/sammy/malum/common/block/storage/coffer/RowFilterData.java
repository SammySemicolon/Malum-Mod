package com.sammy.malum.common.block.storage.coffer;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;

public class RowFilterData {

    public static Codec<RowFilterData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Entry.CODEC.listOf().optionalFieldOf("entries", Collections.emptyList()).forGetter(RowFilterData::getEntries)
    ).apply(obj, RowFilterData::new));

    public static StreamCodec<RegistryFriendlyByteBuf, RowFilterData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.<RegistryFriendlyByteBuf, Entry>list().apply(Entry.STREAM_CODEC), RowFilterData::getEntries,
            RowFilterData::new
    );

    protected final ImmutableList<Entry> entries;

    public RowFilterData(List<Entry> entries) {
        this.entries = ImmutableList.copyOf(entries);
    }
    public RowFilterData() {
        this(ImmutableList.of());
    }

    public ImmutableList<Entry> getEntries() {
        return entries;
    }

    public record Entry(ItemStack stack, int startingSlot, int width) {

        public static Codec<Entry> CODEC = RecordCodecBuilder.create(obj -> obj.group(
                ItemStack.CODEC.fieldOf("stack").forGetter(Entry::stack),
                Codec.INT.fieldOf("starting_slot").forGetter(Entry::startingSlot),
                Codec.INT.fieldOf("width").forGetter(Entry::width)
        ).apply(obj, Entry::new));

        public static StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC, Entry::stack,
                ByteBufCodecs.INT, Entry::startingSlot,
                ByteBufCodecs.INT, Entry::width,
                Entry::new
        );
    }
}
