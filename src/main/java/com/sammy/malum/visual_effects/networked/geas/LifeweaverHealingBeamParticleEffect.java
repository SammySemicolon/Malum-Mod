package com.sammy.malum.visual_effects.networked.geas;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.visual_effects.GeasParticleEffects;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectColorData;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectType;
import io.netty.buffer.ByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class LifeweaverHealingBeamParticleEffect extends MalumNetworkedParticleEffectType<LifeweaverHealingBeamParticleEffect.LifeweaverHealingBeamEffectData> {

    public record LifeweaverHealingBeamEffectData(int targetId, int sourceId) implements NetworkedParticleEffectExtraData {
        public static final Codec<LifeweaverHealingBeamEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("targetId").forGetter(LifeweaverHealingBeamEffectData::targetId),
                Codec.INT.fieldOf("sourceId").forGetter(LifeweaverHealingBeamEffectData::sourceId)
        ).apply(instance, LifeweaverHealingBeamEffectData::new));

        public static final StreamCodec<ByteBuf, LifeweaverHealingBeamEffectData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, LifeweaverHealingBeamEffectData::targetId,
            ByteBufCodecs.VAR_INT, LifeweaverHealingBeamEffectData::sourceId,
            LifeweaverHealingBeamEffectData::new
        );
    }

    public LifeweaverHealingBeamParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(LifeweaverHealingBeamEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, MalumNetworkedParticleEffectColorData colorData, LifeweaverHealingBeamEffectData extraData) {
        GeasParticleEffects.lifeWeaverHealingBeam(level, random, positionData, colorData, extraData);
    }
}