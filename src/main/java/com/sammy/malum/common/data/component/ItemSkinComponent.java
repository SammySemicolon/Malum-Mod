package com.sammy.malum.common.data.component;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.MalumMod;
import com.sammy.malum.registry.common.item.MalumDataComponents;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record ItemSkinComponent(ResourceLocation name, int id) {

    public static Codec<ItemSkinComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("name").forGetter(ItemSkinComponent::name),
            Codec.INT.fieldOf("id").forGetter(ItemSkinComponent::id)
    ).apply(instance, ItemSkinComponent::new));

    public static StreamCodec<ByteBuf, ItemSkinComponent> STREAM_CODEC = StreamCodec.composite(
        ResourceLocation.STREAM_CODEC, ItemSkinComponent::name,
        ByteBufCodecs.VAR_INT, ItemSkinComponent::id,
        ItemSkinComponent::new
    );

    public static final List<ItemSkinComponent> REGISTERED_SKINS = new ArrayList<>();

    public static final ItemSkinComponent ACE = register("ace");
    public static final ItemSkinComponent AGENDER = register("agender");
    public static final ItemSkinComponent ARO = register("aro");
    public static final ItemSkinComponent AROACE = register("aroace");
    public static final ItemSkinComponent BI = register("bi");
    public static final ItemSkinComponent DEMIBOY = register("demiboy");
    public static final ItemSkinComponent DEMIGIRL = register("demigirl");
    public static final ItemSkinComponent ENBY = register("enby");
    public static final ItemSkinComponent GAY = register("gay");
    public static final ItemSkinComponent GENDERFLUID = register("genderfluid");
    public static final ItemSkinComponent GENDERQUEER = register("genderqueer");
    public static final ItemSkinComponent INTERSEX = register("intersex");
    public static final ItemSkinComponent LESBIAN = register("lesbian");
    public static final ItemSkinComponent PAN = register("pan");
    public static final ItemSkinComponent PLURAL = register("plural");
    public static final ItemSkinComponent POLY = register("poly");
    public static final ItemSkinComponent PRIDE = register("pride");
    public static final ItemSkinComponent TRANS = register("trans");

    public static ItemSkinComponent register(String name) {
        return register(MalumMod.malumPath(name));
    }

    public static ItemSkinComponent register(ResourceLocation name) {
        var pattern = new ItemSkinComponent(name, REGISTERED_SKINS.size());
        REGISTERED_SKINS.add(pattern);
        return pattern;
    }

    @SuppressWarnings("DataFlowIssue")
    public static int getSkinId(ItemStack stack) {
        if (!stack.has(MalumDataComponents.ITEM_SKIN)) {
            return -1;
        }
        return stack.get(MalumDataComponents.ITEM_SKIN.get()).id;
    }
    @SuppressWarnings("DataFlowIssue")
    public static int getAppliedSkinId(ItemStack stack) {
        if (!stack.has(MalumDataComponents.APPLIED_ITEM_SKIN)) {
            return -1;
        }
        return stack.get(MalumDataComponents.APPLIED_ITEM_SKIN.get()).id;
    }
}