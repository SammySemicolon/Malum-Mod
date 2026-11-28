package com.sammy.malum.visual_effects.networked.runic_workbench;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record RunicWorkbenchEffectData(ItemStack primaryInput, ItemStack secondaryInput) implements NetworkedParticleEffectExtraData {
    public static final Codec<RunicWorkbenchEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.CODEC.fieldOf("primaryInput").forGetter(RunicWorkbenchEffectData::primaryInput),
            ItemStack.CODEC.fieldOf("secondaryInput").forGetter(RunicWorkbenchEffectData::secondaryInput)
    ).apply(instance, RunicWorkbenchEffectData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, RunicWorkbenchEffectData> STREAM_CODEC = StreamCodec.composite(
        ItemStack.STREAM_CODEC, RunicWorkbenchEffectData::primaryInput,
        ItemStack.STREAM_CODEC, RunicWorkbenchEffectData::secondaryInput,
        RunicWorkbenchEffectData::new
    );
}