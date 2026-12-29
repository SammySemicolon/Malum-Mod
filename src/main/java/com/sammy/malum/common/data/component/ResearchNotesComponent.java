package com.sammy.malum.common.data.component;

import com.mojang.serialization.Codec;
import com.sammy.malum.registry.common.item.MalumDataComponents;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public record ResearchNotesComponent(List<ResourceLocation> notes) {

    public static final ResearchNotesComponent EMPTY = new ResearchNotesComponent(List.of());

    public static final Codec<ResearchNotesComponent> CODEC = ResourceLocation.CODEC.listOf()
            .xmap(ResearchNotesComponent::new, ResearchNotesComponent::notes);
    public static final StreamCodec<ByteBuf, ResearchNotesComponent> STREAM_CODEC = ResourceLocation.STREAM_CODEC
            .apply(ByteBufCodecs.list())
            .map(ResearchNotesComponent::new, ResearchNotesComponent::notes);

    public ResearchNotesComponent {
        notes = List.copyOf(notes);
    }

    public boolean contains(ResourceLocation note) {
        return notes.contains(note);
    }

    public boolean containsAll(Collection<ResourceLocation> others) {
        return notes.containsAll(others);
    }

    public ResearchNotesComponent with(Collection<ResourceLocation> others) {
        var merged = new ArrayList<>(notes);
        for (ResourceLocation note : others) {
            if (!merged.contains(note)) {
                merged.add(note);
            }
        }
        return new ResearchNotesComponent(merged);
    }

    public static void carryOver(ItemStack from, ItemStack to) {
        var research = from.get(MalumDataComponents.UNLOCKED_RESEARCH);
        if (research != null) {
            to.set(MalumDataComponents.UNLOCKED_RESEARCH, to.getOrDefault(MalumDataComponents.UNLOCKED_RESEARCH, EMPTY).with(research.notes()));
        }
    }
}
