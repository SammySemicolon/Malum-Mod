package com.sammy.malum.common.data.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.core.systems.spirit.SpiritArcanaType;
import com.sammy.malum.core.systems.spirit.SpiritLike;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record SpiritJarContentsComponent(SpiritArcanaType spirit, int count) implements SpiritLike {
    public static Codec<SpiritJarContentsComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SpiritArcanaType.CODEC.fieldOf("spirit").forGetter(SpiritJarContentsComponent::spirit),
            Codec.INT.fieldOf("count").forGetter(SpiritJarContentsComponent::count)
    ).apply(instance, SpiritJarContentsComponent::new));

    public static StreamCodec<ByteBuf, SpiritJarContentsComponent> STREAM_CODEC = StreamCodec.composite(
        SpiritArcanaType.STREAM_CODEC, SpiritJarContentsComponent::spirit,
        ByteBufCodecs.VAR_INT, SpiritJarContentsComponent::count,
        SpiritJarContentsComponent::new
    );

    public SpiritJarContentsComponent(SpiritLike spirit, int count) {
        this(spirit.getSpirit(), count);
    }

    public ItemStack createStack() {
        return createStack(count);
    }

    public ItemStack createStack(int count) {
        return spirit.getSpiritStack(count);
    }

    public SpiritJarContentsComponent add(int added) {
        return new SpiritJarContentsComponent(spirit, count + added);
    }

    public SpiritJarContentsComponent remove(int removed) {
        int amount = Math.max(count - removed, 0);
        if (amount == 0) {
            return null;
        }
        return new SpiritJarContentsComponent(spirit, amount);
    }

    @Override
    public @NotNull SpiritArcanaType getSpirit() {
        return spirit;
    }
}
