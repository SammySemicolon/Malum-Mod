package com.sammy.malum.common.data.component.banner;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.common.data.listener.banner.MalumBannerPatternReloadListener;
import com.sammy.malum.common.data.listener.banner.MalumBannerPatternType;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

public record FancyBannerDataComponent(MalumBannerPatternType type) {

    public static Codec<FancyBannerDataComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            MalumBannerPatternReloadListener.DATA.getLookupCodec().fieldOf("pattern").forGetter(FancyBannerDataComponent::type)
    ).apply(instance, FancyBannerDataComponent::new));

    public static StreamCodec<ByteBuf, FancyBannerDataComponent> STREAM_CODEC = StreamCodec.composite(
        ResourceLocation.STREAM_CODEC.map(MalumBannerPatternReloadListener.DATA::get, MalumBannerPatternReloadListener.DATA::getID), FancyBannerDataComponent::type,
        FancyBannerDataComponent::new
    );
}