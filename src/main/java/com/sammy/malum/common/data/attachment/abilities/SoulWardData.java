package com.sammy.malum.common.data.attachment.abilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.config.CommonConfig;
import com.sammy.malum.registry.common.MalumAttachmentTypes;
import com.sammy.malum.registry.common.MalumAttributeTypes;
import com.sammy.malum.registry.common.sound.MalumSoundEvents;
import io.netty.buffer.ByteBuf;
import team.lodestar.lodestone.modules.toolkit.sound.SoundPlayer;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class SoulWardData {

    public static Codec<SoulWardData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.DOUBLE.optionalFieldOf("soul_ward", 0d).forGetter(SoulWardData::getSoulWard),
            Codec.DOUBLE.optionalFieldOf("soul_ward_cooldown", 0d).forGetter(SoulWardData::getSoulWardCooldown)
    ).apply(obj, SoulWardData::new));

    public static StreamCodec<ByteBuf, SoulWardData> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.DOUBLE, SoulWardData::getSoulWard,
        ByteBufCodecs.DOUBLE, SoulWardData::getSoulWardCooldown,
        SoulWardData::new
    );

    private double soulWard;
    private double soulWardCooldown;

    private boolean isDirty;

    public SoulWardData() {
    }

    public SoulWardData(double soulWard, double soulWardCooldown) {
        this.soulWard = soulWard;
        this.soulWardCooldown = soulWardCooldown;
    }

    public void tickData(LivingEntity living) {
        var capacity = living.getAttributeValue(MalumAttributeTypes.SOUL_WARD_CAPACITY);
            if (soulWard < capacity) {
                if (soulWardCooldown > 0) {
                    var recoveryRate = living.getAttributeValue(MalumAttributeTypes.SOUL_WARD_RECOVERY_RATE);
                    soulWardCooldown -= recoveryRate;
                }
                if (soulWardCooldown <= 0) {
                    recoverSoulWard(living, 1);
                }
            }
            else if (soulWard > capacity) {
                setSoulWard(capacity);
            }

        if (isDirty) {
            if (!living.level().isClientSide) {
                living.syncData(MalumAttachmentTypes.SOUL_WARD);
            }
            isDirty = false;
        }
    }

    public void recoverSoulWard(LivingEntity entity, double amount) {
        addCooldown(1f);
        var capacity = entity.getAttributeValue(MalumAttributeTypes.SOUL_WARD_CAPACITY);
        if (soulWard >= capacity) {
            return;
        }
        var multiplier = entity.getAttributeValue(MalumAttributeTypes.SOUL_WARD_RECOVERY_GAIN);
        var previousSoulward = soulWard;
        addSoulWard(amount * multiplier);
        if (soulWard > previousSoulward) {
            if (!(entity instanceof Player player) || !player.isCreative()) {
                var sound = soulWard >= capacity ? MalumSoundEvents.SOUL_WARD_FULL : MalumSoundEvents.SOUL_WARD_GAIN;
                double pitchOffset = (soulWard / capacity) * 0.5f + (Mth.ceil(soulWard) % 3) * 0.25f;
                SoundPlayer.create(sound).volume(0.25f).pitch(1f + pitchOffset).play(entity);
            }
        }
    }

    public void addSoulWard(double added) {
        setSoulWard(soulWard + added);
    }

    public void reduceSoulWard(double removed) {
        setSoulWard(soulWard - removed);
    }

    public void setSoulWard(double soulWard) {
        this.soulWard = Math.max(soulWard, 0);
        isDirty = true;
    }

    public void addCooldown(double multiplier) {
        double newCooldown = getRecoveryDuration() * multiplier;
        if (soulWardCooldown < newCooldown) {
            soulWardCooldown = Mth.floor(newCooldown);
            isDirty = true;
        }
    }

    public double getSoulWard() {
        return soulWard;
    }

    public double getSoulWardCooldown() {
        return soulWardCooldown;
    }

    public boolean isDepleted() {
        return soulWard <= 0;
    }

    public float getRecoveryDuration() {
        return Mth.floor(CommonConfig.CONFIG.soulWardRecoveryInterval.getValue());
    }
}