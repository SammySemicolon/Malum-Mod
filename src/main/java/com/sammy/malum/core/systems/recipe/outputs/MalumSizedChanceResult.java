package com.sammy.malum.core.systems.recipe.outputs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public record MalumSizedChanceResult(ItemStack result, float chance) {
    public static final Codec<MalumSizedChanceResult> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.CODEC.fieldOf("item").forGetter(MalumSizedChanceResult::result),
            Codec.FLOAT.optionalFieldOf("chance", 1.0F).forGetter(MalumSizedChanceResult::chance)
    ).apply(instance, MalumSizedChanceResult::new));

    public MalumSizedChanceResult(Item item, int count, float chance) {
        this(new ItemStack(item, count), chance);
    }

    public MalumSizedChanceResult(Item item, float chance) {
        this(item, 1, chance);
    }

    public MalumSizedChanceResult(Item item, int count) {
        this(item, count, 1f);
    }

    public MalumSizedChanceResult(Item item) {
        this(item, 1f);
    }

    public Optional<ItemStack> roll(RandomSource random) {
        float rand = random.nextFloat();
        if (rand < chance()) {
            return Optional.of(result());
        }
        return Optional.empty();
    }
}
