package com.sammy.malum.common.data.component;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.MalumMod;
import com.sammy.malum.registry.common.MalumContent;
import com.sammy.malum.registry.common.item.MalumDataComponents;
import io.netty.buffer.ByteBuf;

import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

//TODO: Define patterns actually as a data map or smth, storing the texturePath and translationKey here rather than just an id that points to said information kinda sucks
public record SoulwovenBannerPatternDataComponent(ResourceLocation type, ResourceLocation texturePath, String translationKey) {

    public static Codec<SoulwovenBannerPatternDataComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("type").forGetter(SoulwovenBannerPatternDataComponent::type),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(SoulwovenBannerPatternDataComponent::texturePath)
    ).apply(instance, SoulwovenBannerPatternDataComponent::new));

    public static StreamCodec<ByteBuf, SoulwovenBannerPatternDataComponent> STREAM_CODEC = StreamCodec.composite(
        ResourceLocation.STREAM_CODEC, SoulwovenBannerPatternDataComponent::type,
        ResourceLocation.STREAM_CODEC, SoulwovenBannerPatternDataComponent::texturePath,
        SoulwovenBannerPatternDataComponent::new
    );

    public static final List<SoulwovenBannerPatternDataComponent> REGISTERED_PATTERNS = new ArrayList<>();

    public static final SoulwovenBannerPatternDataComponent DEFAULT = register("default");

    public static final SoulwovenBannerPatternDataComponent SACRED = register("sequence");
    public static final SoulwovenBannerPatternDataComponent WICKED = register("sword");
    public static final SoulwovenBannerPatternDataComponent ARCANE = register("spawn");
    public static final SoulwovenBannerPatternDataComponent ELDRITCH = register("sanity");

    public static final SoulwovenBannerPatternDataComponent AERIAL = register("breeze");
    public static final SoulwovenBannerPatternDataComponent AQUEOUS = register("breath");
    public static final SoulwovenBannerPatternDataComponent EARTHEN = register("break");
    public static final SoulwovenBannerPatternDataComponent INFERNAL = register("burn");

    public static final SoulwovenBannerPatternDataComponent HORNS = register("horns");
    public static final SoulwovenBannerPatternDataComponent HUNGER = register("hunger");
    public static final SoulwovenBannerPatternDataComponent HEFT = register("heft");
    public static final SoulwovenBannerPatternDataComponent HALLUCINATION = register("hallucination");

    public static final SoulwovenBannerPatternDataComponent COLORFUL_WORLD = register("colorful_world");

    public static SoulwovenBannerPatternDataComponent register(String type) {
        return register(MalumMod.malumPath(type));
    }

    public static SoulwovenBannerPatternDataComponent register(ResourceLocation type) {
        var pattern = new SoulwovenBannerPatternDataComponent(type, ResourceLocation.fromNamespaceAndPath(type.getNamespace(), "textures/block/banners/soulwoven_banner_" + type.getPath() + ".png"));
        REGISTERED_PATTERNS.add(pattern);
        return pattern;
    }

    public SoulwovenBannerPatternDataComponent(ResourceLocation type, ResourceLocation texturePath) {
        this(type, texturePath, Util.makeDescriptionId("banner_pattern", type));
    }

    public ItemStack getDefaultStack() {
        ItemStack stack = MalumContent.BuildingBlocks.SOULWOVEN_BANNER.getItem().getDefaultInstance();
        stack.set(MalumDataComponents.SOULWOVEN_BANNER_PATTERN, this);
        return stack;
    }

    public ResourceLocation getRecipeId() {
        return type().withPrefix("banner_crafting_");
    }

    public CompoundTag save(CompoundTag tag) {
        if (!this.equals(DEFAULT)) {
            tag.put("pattern", CODEC.encodeStart(NbtOps.INSTANCE, this).getOrThrow());
        }
        return tag;
    }

    public static SoulwovenBannerPatternDataComponent load(@Nullable CompoundTag tag) {
        return tag != null && tag.contains("pattern") ? CODEC.parse(NbtOps.INSTANCE, tag.get("pattern")).result().orElse(DEFAULT) : DEFAULT;
    }
}