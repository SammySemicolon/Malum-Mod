package com.sammy.malum.common.data.attachment.abilities;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.config.CommonConfig;
import com.sammy.malum.registry.common.MalumAttachmentTypes;
import com.sammy.malum.registry.common.MalumAttributeTypes;
import com.sammy.malum.registry.common.sound.MalumSoundEvents;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import team.lodestar.lodestone.modules.toolkit.sound.SoundPlayer;

public class WandSpellData {

    public static Codec<WandSpellData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.DOUBLE.optionalFieldOf("wand_charges", 0d).forGetter(c -> c.wandCharge),
            Codec.DOUBLE.optionalFieldOf("wand_charge_cooldown", 0d).forGetter(c -> c.wandChargeCooldown)
    ).apply(obj, WandSpellData::new));

    public static StreamCodec<ByteBuf, WandSpellData> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.DOUBLE, c -> c.wandCharge,
        ByteBufCodecs.DOUBLE, c -> c.wandChargeCooldown,
        WandSpellData::new
    );

    private double wandCharge;
    private double wandChargeCooldown;

    private boolean isDirty;

    public WandSpellData() {
    }

    public WandSpellData(double wandCharge, double wandChargeCooldown) {
        this.wandCharge = wandCharge;
        this.wandChargeCooldown = wandChargeCooldown;
    }

    public double getWandCharge() {
        return wandCharge;
    }

    public double getWandChargeCooldown() {
        return wandChargeCooldown;
    }

    public void tickData(LivingEntity living) {
        var capacity = living.getAttributeValue(MalumAttributeTypes.WAND_SPELL_CAPACITY);
        if (wandCharge < capacity) {
            if (wandChargeCooldown > 0) {
                var recoveryRate = living.getAttributeValue(MalumAttributeTypes.WAND_SPELL_RECOVERY_RATE);
                wandChargeCooldown -= recoveryRate;
            }
            if (wandChargeCooldown <= 0) {
                recoverWandCharge(living, 1);
            }
        }
        else if (wandCharge > capacity) {
            setWandCharges(capacity);
        }

        if (isDirty) {
            if (!living.level().isClientSide) {
                living.syncData(MalumAttachmentTypes.SOUL_WARD);
            }
            isDirty = false;
        }
    }

    public void recoverWandCharge(LivingEntity entity, double amount) {
        addCooldown(1f);
        var capacity = entity.getAttributeValue(MalumAttributeTypes.WAND_SPELL_CAPACITY);
        if (wandCharge >= capacity) {
            return;
        }
        var multiplier = entity.getAttributeValue(MalumAttributeTypes.SOUL_WARD_RECOVERY_GAIN);
        var previousAmount = wandCharge;
        addWandCharge(amount * multiplier);
        if (wandCharge <= previousAmount) {
            return;
        }
        if (entity instanceof Player player && player.isCreative()) {
            return;
        }
        var sound = wandCharge >= capacity ? MalumSoundEvents.WAND_CHARGE_GAIN : MalumSoundEvents.SOUL_WARD_GAIN;
        double pitchOffset = (wandCharge / capacity) * 0.5f + (Mth.ceil(wandCharge) % 3) * 0.25f;
        SoundPlayer.create(sound).volume(0.25f).pitch(1f + pitchOffset).play(entity);
    }

    public void addWandCharge(double added) {
        setWandCharges(wandCharge + added);
    }

    public void reduceSoulWard(double removed) {
        setWandCharges(wandCharge - removed);
    }

    public void setWandCharges(double wandCharge) {
        this.wandCharge = Math.max(wandCharge, 0);
        isDirty = true;
    }

    public void addCooldown(double multiplier) {
        double newCooldown = getRecoveryDuration() * multiplier;
        if (wandChargeCooldown < newCooldown) {
            wandChargeCooldown = Mth.floor(newCooldown);
            isDirty = true;
        }
    }

    public boolean isDepleted() {
        return wandCharge <= 0;
    }

    public float getRecoveryDuration() {
        return Mth.floor(CommonConfig.CONFIG.wandChargeRecoveryInterval.getValue());
    }
}