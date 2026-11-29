package com.sammy.malum.visual_effects.networked.brazier;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.common.block.curiosities.sorcery.soul_brazier.SoulBrazierBlockEntity;
import com.sammy.malum.visual_effects.block.SoulBindingBrazierParticleEffects;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class SoulBrazierAcceptSacrificeParticleEffect extends MalumNetworkedParticleEffectType<SoulBrazierAcceptSacrificeParticleEffect.SoulBrazierEntityEffectData> {

    public record SoulBrazierEntityEffectData(int entityId) implements NetworkedParticleEffectExtraData {
        public static final Codec<SoulBrazierEntityEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("entityId").forGetter(SoulBrazierEntityEffectData::entityId)
        ).apply(instance, SoulBrazierEntityEffectData::new));

        public static final StreamCodec<ByteBuf, SoulBrazierEntityEffectData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SoulBrazierEntityEffectData::entityId,
            SoulBrazierEntityEffectData::new
        );
    }

    public SoulBrazierAcceptSacrificeParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(SoulBrazierEntityEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, MalumNetworkedParticleEffectColorData colorData, SoulBrazierEntityEffectData extraData) {
        if (!(level.getBlockEntity(positionData.getAsBlockPos()) instanceof SoulBrazierBlockEntity brazier)) {
            return;
        }
        if (level.getEntity(extraData.entityId) instanceof LivingEntity entity) {
            SoulBindingBrazierParticleEffects.acceptSacrificeParticles(brazier, entity, colorData);
        }
    }
}