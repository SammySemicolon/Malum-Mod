package com.sammy.malum.common.block.curiosities.artifice.waveform;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public class ScheduledRedstoneValue {

    public static final Codec<ScheduledRedstoneValue> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("value").forGetter(ScheduledRedstoneValue::getValue)
    ).apply(instance, ScheduledRedstoneValue::new));

    public static final Codec<List<ScheduledRedstoneValue>> LIST_CODEC = CODEC.listOf();

    private final int value;
    private int previousValue;

    public ScheduledRedstoneValue(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public int getOpposite() {
        return 15 - value;
    }

    public void setPreviousValue(int previousValue) {
        this.previousValue = previousValue;
    }

    public int getPreviousValue() {
        return previousValue;
    }

    public boolean isIncrease() {
        return previousValue < value;
    }

    public boolean isDecrease() {
        return previousValue > value;
    }
}
