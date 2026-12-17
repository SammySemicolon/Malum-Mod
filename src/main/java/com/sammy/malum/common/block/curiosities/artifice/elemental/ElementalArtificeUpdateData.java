package com.sammy.malum.common.block.curiosities.artifice.elemental;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.common.block.curiosities.artifice.OpenStateUpdateData;
import com.sammy.malum.common.payloads.block.BlockEntityDataUpdatePayload;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Objects;

public final class ElementalArtificeUpdateData extends OpenStateUpdateData {

    public static final Codec<ElementalArtificeUpdateData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("strength").forGetter(ElementalArtificeUpdateData::getStrength),
            Codec.BOOL.fieldOf("modified").forGetter(ElementalArtificeUpdateData::isModified),
            Codec.BOOL.fieldOf("open").forGetter(ElementalArtificeUpdateData::isOpen)
    ).apply(instance, ElementalArtificeUpdateData::new));

    public static StreamCodec<RegistryFriendlyByteBuf, ElementalArtificeUpdateData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ElementalArtificeUpdateData::getStrength,
            ByteBufCodecs.BOOL, ElementalArtificeUpdateData::isModified,
            ByteBufCodecs.BOOL, ElementalArtificeUpdateData::isOpen,
            ElementalArtificeUpdateData::new
    );
    private final int strength;
    private final boolean modified;

    public ElementalArtificeUpdateData(int strength, boolean modified, boolean open) {
        super(open);
        this.strength = strength;
        this.modified = modified;
    }

    public ElementalArtificeUpdateData(ElementalArtificeUpdateData existing) {
        this(existing.strength, existing.modified, false);
    }

    public ElementalArtificeUpdateData() {
        this(1, false, false);
    }

    public int getStrength() {
        return strength;
    }

    public boolean isModified() {
        return modified;
    }
}
