package com.sammy.malum.visual_effects.networked.wind_gust;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.visual_effects.block.WindTunnelParticleEffects;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class WindTrailParticleEffect extends MalumNetworkedParticleEffectType<WindTrailParticleEffect.WindTrailParticleEffectData> {

    public record WindTrailParticleEffectData(int target, int delay, int duration) implements NetworkedParticleEffectExtraData {
        public static final Codec<WindTrailParticleEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("target").forGetter(WindTrailParticleEffectData::target),
                Codec.INT.fieldOf("delay").forGetter(WindTrailParticleEffectData::delay),
                Codec.INT.fieldOf("duration").forGetter(WindTrailParticleEffectData::duration)
        ).apply(instance, WindTrailParticleEffectData::new));

        public static final StreamCodec<ByteBuf, WindTrailParticleEffectData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, WindTrailParticleEffectData::target,
            ByteBufCodecs.VAR_INT, WindTrailParticleEffectData::delay,
            ByteBufCodecs.VAR_INT, WindTrailParticleEffectData::duration,
            WindTrailParticleEffectData::new
        );
    }

    public WindTrailParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(WindTrailParticleEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, MalumNetworkedParticleEffectColorData colorData, WindTrailParticleEffectData extraData) {
        if (level.getEntity(extraData.target()) instanceof Entity target) {
            WindTunnelParticleEffects.windTrailParticles(level, random, target, positionData.getAsVector(), colorData, extraData);
        }
    }
}