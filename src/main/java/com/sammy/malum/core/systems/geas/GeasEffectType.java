package com.sammy.malum.core.systems.geas;

import java.util.List;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.sammy.malum.common.data.component.GeasDataComponent;
import com.sammy.malum.core.systems.registry.SpiritHolder;
import com.sammy.malum.core.systems.spirit.SpiritArcanaType;
import com.sammy.malum.registry.common.MalumContent;
import com.sammy.malum.registry.common.item.MalumDataComponents;
import com.sammy.malum.registry.common.magic.MalumGeasEffectTypes;
import io.netty.buffer.ByteBuf;

import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;

public class GeasEffectType {

    public static final Codec<GeasEffectType> CODEC = MalumGeasEffectTypes.GEAS_TYPES_REGISTRY.byNameCodec();
    public static final StreamCodec<ByteBuf, GeasEffectType> STREAM_CODEC = ByteBufCodecs.idMapper(MalumGeasEffectTypes.GEAS_TYPES_REGISTRY);

    public final Supplier<GeasEffect> effect;
    public final List<SpiritHolder<SpiritArcanaType>> spiritTypes;

    private GeasEffect dummyEffectInstance;
    private ItemStack dummyCreativeStack;

    @SafeVarargs
    public GeasEffectType(Supplier<GeasEffect> effect, SpiritHolder<SpiritArcanaType>... spiritTypes) {
        this(effect, List.of(spiritTypes));
    }

    public GeasEffectType(Supplier<GeasEffect> effect, List<SpiritHolder<SpiritArcanaType>> spiritTypes) {
        this.effect = effect;
        this.spiritTypes = spiritTypes;
    }

    public String getDetailedCons() {
        return getLangKey() + ".cons";
    }

    public String getDetailedPros() {
        return getLangKey() + ".pros";
    }

    public String getDescription() {
        return getLangKey() + ".tooltip";
    }

    public String getLangKey() {
        return getRegistryName().getNamespace() + ".gui.geas." + getRegistryName().getPath();
    }

    public ResourceLocation getRegistryName() {
        return MalumGeasEffectTypes.GEAS_TYPES_REGISTRY.getKey(this);
    }

    public ResourceLocation getIcon() {
        return getRegistryName().withPath(p -> "textures/item/geas/" + p).withSuffix(".png");
    }

    public Holder<GeasEffectType> getHolder() {
        return MalumGeasEffectTypes.GEAS_TYPES_REGISTRY.getHolder(getRegistryName()).orElseThrow();
    }

    public boolean is(TagKey<GeasEffectType> tag) {
        return getHolder().is(tag);
    }

    public ItemStack createStack(boolean isCreative) {
        ItemStack geas = new ItemStack(MalumContent.GEAS.get());
        geas.set(MalumDataComponents.GEAS_EFFECT, new GeasDataComponent(this, isCreative));
        return geas;
    }

    public ItemStack createDefaultStack() {
        return createStack(false);
    }

    public ItemStack createCreativeStack() {
        return createStack(true);
    }

    public GeasEffect createEffect() {
        return effect.get();
    }

    public GeasEffect getDefaultInstance() {
        if (dummyEffectInstance == null) {
            dummyEffectInstance = effect.get();
        }
        return dummyEffectInstance;
    }

    public ItemStack getDummyCreativeStack() {
        if (dummyCreativeStack == null) {
            dummyCreativeStack = createCreativeStack();
        }
        return dummyCreativeStack;
    }
}