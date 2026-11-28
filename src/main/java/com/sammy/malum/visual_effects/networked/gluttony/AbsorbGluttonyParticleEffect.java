package com.sammy.malum.visual_effects.networked.gluttony;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.visual_effects.GluttonyParticleEffects;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectColorData;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectType;
import io.netty.buffer.ByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class AbsorbGluttonyParticleEffect extends MalumNetworkedParticleEffectType<AbsorbGluttonyParticleEffect.AbsorbGluttonyEffectData> {

    public record AbsorbGluttonyEffectData(float potency) implements NetworkedParticleEffectExtraData {
        public static final Codec<AbsorbGluttonyEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.fieldOf("potency").forGetter(AbsorbGluttonyEffectData::potency)
        ).apply(instance, AbsorbGluttonyEffectData::new));

        public static final StreamCodec<ByteBuf, AbsorbGluttonyEffectData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, AbsorbGluttonyEffectData::potency,
            AbsorbGluttonyEffectData::new
        );
    }

    public AbsorbGluttonyParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectColorData>> getColorCodec() {
        return Optional.empty();
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(AbsorbGluttonyEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, MalumNetworkedParticleEffectColorData colorData, AbsorbGluttonyEffectData extraData) {
        GluttonyParticleEffects.incrementGluttonyStatusEffect(positionData, extraData.potency);
    }
}