package com.sammy.malum.common.data.component;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.core.handlers.GeasEffectHandler;
import com.sammy.malum.core.systems.geas.GeasEffect;
import com.sammy.malum.core.systems.geas.GeasEffectType;
import com.sammy.malum.registry.common.item.MalumDataComponents;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Nullable;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public record GeasDataComponent(@Nullable GeasEffectType geasEffectType, boolean isCreative) {

    public static Codec<GeasDataComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            GeasEffectType.CODEC.lenientOptionalFieldOf("geasEffectType").forGetter(g -> Optional.ofNullable(g.geasEffectType)),
            Codec.BOOL.fieldOf("isCreative").forGetter(g -> g.isCreative)
    ).apply(instance, (g, c) -> new GeasDataComponent(g.orElse(null), c)));

    public static StreamCodec<ByteBuf, GeasDataComponent> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.optional(GeasEffectType.STREAM_CODEC), c -> Optional.ofNullable(c.geasEffectType),
        ByteBufCodecs.BOOL, GeasDataComponent::isCreative,
        (g, c) -> new GeasDataComponent(g.orElse(null), c)
    );

    @SuppressWarnings("DataFlowIssue")
    public static Optional<GeasDataComponent> getStoredGeasEffect(ItemStack stack) {
        if (!stack.has(MalumDataComponents.GEAS_EFFECT)) {
            return Optional.empty();
        }
        var component = stack.get(MalumDataComponents.GEAS_EFFECT);
        if (component.isInvalid()) {
            return Optional.empty();
        }
        return Optional.of(component);
    }

    public static GeasEffect getEquippedGeasEffectFromStack(LivingEntity entity, ItemStack stack) {
        var component = getStoredGeasEffect(stack).orElse(null);
        if (component == null) {
            return null;
        }
        var geas = component.geasEffectType();
        return GeasEffectHandler.getGeasData(entity).getGeasEffect(entity, geas);
    }

    public boolean isInvalid() {
        return geasEffectType == null;
    }
}