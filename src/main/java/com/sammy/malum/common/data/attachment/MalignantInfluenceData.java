package com.sammy.malum.common.data.attachment;

import java.util.HashMap;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.config.CommonConfig;
import com.sammy.malum.registry.common.MalumAttachmentTypes;
import com.sammy.malum.registry.common.MalumAttributeTypes;
import com.sammy.malum.registry.common.sound.MalumSoundEvents;
import io.netty.buffer.ByteBuf;
import team.lodestar.lodestone.modules.toolkit.sound.SoundPlayer;

import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;

public class MalignantInfluenceData {

    public static Codec<MalignantInfluenceData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.optionalFieldOf("malignantAegis", 0).forGetter(MalignantInfluenceData::getMalignantAegis),
            Codec.INT.optionalFieldOf("aegisCooldown", 0).forGetter(MalignantInfluenceData::getAegisCooldown)
    ).apply(obj, MalignantInfluenceData::new));

    public static StreamCodec<ByteBuf, MalignantInfluenceData> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, MalignantInfluenceData::getMalignantAegis,
        ByteBufCodecs.VAR_INT, MalignantInfluenceData::getAegisCooldown,
        MalignantInfluenceData::new
    );

    protected final HashMap<Holder<Attribute>, Double> cachedAttributeValues = new HashMap<>();
    protected int malignantAegis;
    protected int aegisCooldown;
    protected boolean isDirty;

    public MalignantInfluenceData() {
    }

    public MalignantInfluenceData(int malignantAegis, int aegisCooldown) {
        this.malignantAegis = malignantAegis;
        this.aegisCooldown = aegisCooldown;
    }

    public void tickData(LivingEntity entity) {
        int limit = computeMalignantAegisCapacity(entity);
        if (getMalignantAegis() < limit) {
            if (aegisCooldown > 0) {
                aegisCooldown--;
            }
            if (aegisCooldown <= 0) {
                recoverAegis(entity, 1);
            }
        }
        if (getMalignantAegis() > limit) {
            setAegis(limit);
        }
        if (isDirty) {
            if (!entity.level().isClientSide) {
                entity.syncData(MalumAttachmentTypes.MALIGNANT_INFLUENCE);
            }
            isDirty = false;
        }
    }

    @SuppressWarnings("DataFlowIssue")
    public void recoverAegis(LivingEntity entity, double amount) {
        var capacity = entity.getAttribute(MalumAttributeTypes.MALIGNANT_AEGIS_CAPACITY);
        if (getMalignantAegis() < capacity.getValue()) {
            var multiplier = Optional.ofNullable(entity.getAttribute(MalumAttributeTypes.MALIGNANT_AEGIS_RECOVERY_GAIN)).map(AttributeInstance::getValue).orElse(1.0);
            var previousAegis = malignantAegis;
            addAegis(Mth.ceil(amount * multiplier));
            if (malignantAegis > previousAegis) {
                if (!(entity instanceof Player player) || !player.isCreative()) {
                    var sound = malignantAegis >= capacity.getValue() ? MalumSoundEvents.MALIGNANT_AEGIS_FULLY_CHARGED : MalumSoundEvents.MALIGNANT_AEGIS_GROW;
                    double pitchOffset = (malignantAegis / capacity.getValue()) * 0.5f;
                    SoundPlayer.create(sound).volume(0.75f).pitchVariance(1f + pitchOffset).play(entity);
                }
            }
        }
        addCooldown(entity, 1f);
    }

    public void addAegis(int added) {
        setAegis(malignantAegis + added);
    }

    public void reduceAegis(int removed) {
        setAegis(malignantAegis - removed);
    }

    public void setAegis(int malignantAegis) {
        this.malignantAegis = Math.max(malignantAegis, 0);
        isDirty = true;
    }

    public void addCooldown(LivingEntity entity, float multiplier) {
        double newCooldown = computeMalignantAegisCooldown(entity) * multiplier;
        if (aegisCooldown < newCooldown) {
            aegisCooldown = Mth.floor(newCooldown);
            isDirty = true;
        }
    }

    public void cacheValue(AttributeInstance attribute) {
        cachedAttributeValues.put(attribute.getAttribute(), attribute.getValue());
    }

    public boolean hasCachedValue(Holder<Attribute> attribute) {
        return cachedAttributeValues.containsKey(attribute);
    }

    public double getCachedValue(Holder<Attribute> attribute) {
        return cachedAttributeValues.getOrDefault(attribute, 0.0);
    }

    public int getMalignantAegis() {
        return malignantAegis;
    }

    public int getAegisCooldown() {
        return aegisCooldown;
    }

    public static Optional<MalignantInfluenceData> getMalignantAegisData(LivingEntity entity) {
        if (computeMalignantAegisCapacity(entity) <= 0) {
            return Optional.empty();
        }
        return Optional.of(entity.getData(MalumAttachmentTypes.MALIGNANT_INFLUENCE));
    }

    public static int computeMalignantAegisCapacity(LivingEntity entity) {
        double aegis = entity.getAttributeValue(MalumAttributeTypes.MALIGNANT_AEGIS_CAPACITY);
        return Mth.ceil(aegis);
    }

    public float computeMalignantAegisCooldown(LivingEntity entity) {
        double recoveryRate = entity.getAttributeValue(MalumAttributeTypes.MALIGNANT_AEGIS_RECOVERY_RATE);
        var cooldownDuration = CommonConfig.CONFIG.malignantAegisRate.getValue();
        return Mth.floor(cooldownDuration / recoveryRate);
    }
}