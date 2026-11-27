package com.sammy.malum.common.block.curiosities.totem;

import com.sammy.malum.registry.common.sound.MalumSoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import team.lodestar.lodestone.modules.toolkit.sound.CachedBlockEntitySoundInstance;

public class TotemSoundInstance extends CachedBlockEntitySoundInstance<TotemBaseBlockEntity> {

    public static final float MAX_VOLUME = 0.6f;
    public static final int FADE_TICKS = 100;
    // Within this distance can reach full volume, beyond MAX_DISTANCE fades.
    public static final float FULL_VOLUME_DISTANCE = 4f;
    public static final float MAX_DISTANCE = 16f;

    private static final float FADE_STEP = MAX_VOLUME / FADE_TICKS;

    public TotemSoundInstance(TotemBaseBlockEntity blockEntity) {
        super(blockEntity, MalumSoundEvents.TOTEM_LOOP, 0, 1);
        this.attenuation = Attenuation.NONE;
    }

    @Override
    public void tick() {
        float target = getTargetVolume();
        if (volume < target) {
            volume = Math.min(target, volume + FADE_STEP);
        } else if (volume > target) {
            volume = Math.max(target, volume - FADE_STEP);
        }
        if (volume <= 0 && !isTotemActive()) {
            stop();
        }
        super.tick();
    }

    private float getTargetVolume() {
        if (!isTotemActive()) {
            return 0;
        }
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return 0;
        }
        double distance = Math.sqrt(player.distanceToSqr(x, y, z));
        float proximity = 1f - (float) Mth.clamp((distance - FULL_VOLUME_DISTANCE) / (MAX_DISTANCE - FULL_VOLUME_DISTANCE), 0, 1);
        return MAX_VOLUME * proximity;
    }

    private boolean isTotemActive() {
        return !blockEntity.isRemoved() && blockEntity.getState().equals(TotemBaseBlockEntity.TotemBaseState.ACTIVE);
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    public static void playSound(TotemBaseBlockEntity blockEntity) {
        playSound(blockEntity, new TotemSoundInstance(blockEntity));
    }
}
