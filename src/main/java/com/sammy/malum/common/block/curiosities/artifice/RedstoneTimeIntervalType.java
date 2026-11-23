package com.sammy.malum.common.block.curiosities.artifice;

import com.sammy.malum.common.block.curiosities.artifice.waveform.WaveformDiodeBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum RedstoneTimeIntervalType implements StringRepresentable {
    REDSTONE_TICK("redstone_tick", 2),
    SECOND("second", 20),
    MINUTE("minute", 1200);

    public static final EnumCodec<RedstoneTimeIntervalType> CODEC = StringRepresentable.fromEnum(RedstoneTimeIntervalType::values);

    public final String name;
    public final int timeScale;

    RedstoneTimeIntervalType(String name, int timeScale) {
        this.name = name;
        this.timeScale = timeScale;
    }

    public String getName() {
        return toString().toLowerCase(Locale.ROOT);
    }

    public Component getText(WaveformDiodeBlockEntity blockEntity) {
        return getText(blockEntity.frequency);
    }

    public Component getText(int frequency) {
        return getText(frequency > 1);
    }

    public Component getText(boolean plural) {
        var key = plural ? getPluralLangKey() : getLangKey();
        return Component.translatable(key);
    }

    public String getLangKey() {
        return "malum.waveform_artifice." + getName();
    }

    public String getPluralLangKey() {
        return getLangKey() + "_plural";
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}