package com.sammy.malum.visual_effects.networked.attack.sundering_anchor;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.registry.common.MalumParticles;
import com.sammy.malum.visual_effects.WeaponParticleEffects;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectColorData;
import com.sammy.malum.visual_effects.networked.MalumNetworkedWeaponParticleEffectType;
import io.netty.buffer.ByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.modules.rendering.particle.standard.data.GenericParticleData;
import team.lodestar.lodestone.modules.rendering.particle.standard.data.spin.SpinParticleData;
import team.lodestar.lodestone.modules.rendering.particle.standard.world.behaviors.PointyDirectionalParticleBehavior;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SunderingAnchorSlashParticleEffect extends MalumNetworkedWeaponParticleEffectType<SunderingAnchorSlashParticleEffect.SunderingAnchorSlashEffectData> {

    public static class SunderingAnchorSlashEffectData extends WeaponParticleEffectData {
        public static final Codec<SunderingAnchorSlashEffectData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("direction").forGetter(SunderingAnchorSlashEffectData::getDirection),
                Codec.BOOL.fieldOf("mirror").forGetter(SunderingAnchorSlashEffectData::isMirrored),
                Codec.FLOAT.fieldOf("slashRotation").forGetter(SunderingAnchorSlashEffectData::getSlashRotation),
                Codec.INT.fieldOf("slashCount").forGetter(SunderingAnchorSlashEffectData::slashCount)
        ).apply(instance, SunderingAnchorSlashEffectData::new));

        public static final StreamCodec<ByteBuf, SunderingAnchorSlashEffectData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VECTOR3F.map(Vec3::new, Vec3::toVector3f), SunderingAnchorSlashEffectData::getDirection,
            ByteBufCodecs.BOOL, SunderingAnchorSlashEffectData::isMirrored,
            ByteBufCodecs.FLOAT, SunderingAnchorSlashEffectData::getSlashRotation,
            ByteBufCodecs.VAR_INT, SunderingAnchorSlashEffectData::slashCount,
            SunderingAnchorSlashEffectData::new
        );

        public final int slashCount;

        public SunderingAnchorSlashEffectData(Vec3 direction, boolean isMirrored, float slashRotation, int slashCount) {
            super(direction, isMirrored, slashRotation);
            this.slashCount = slashCount;
        }
        public SunderingAnchorSlashEffectData(int slashCount) {
            super(Vec3.ZERO, false, 0);
            this.slashCount = slashCount;
        }

        public int slashCount() {
            return slashCount;
        }

        @Override
        public WeaponParticleEffectData modify(Vec3 direction, boolean isMirrored, float slashRotation) {
            return new SunderingAnchorSlashEffectData(direction, isMirrored, slashRotation, slashCount);
        }
    }

    public SunderingAnchorSlashParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(SunderingAnchorSlashEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, MalumNetworkedParticleEffectColorData colorData, SunderingAnchorSlashEffectData extraData) {
        int slashCount = extraData.slashCount;
        for (int i = 0; i < slashCount; i++) {
            float spinOffset = extraData.getSlashRotation() + Easing.SINE_IN_OUT.asWeighedRandom(random, -3.14f, 3.14f) + (extraData.isMirrored() ? 3.14f : 0);
            var direction = extraData.getDirection();
            for (int j = 0; j < 2; j++) {
                var slash = WeaponParticleEffects.spawnSlashParticle(level, positionData.getAsVector(), MalumParticles.THIN_SLASH, colorData);
                int lifeDelay = (i+j) * 2;
                slash.getBuilder()
                        .setSpinData(SpinParticleData.create(0).setSpinOffset(spinOffset).build())
                        .setScaleData(GenericParticleData.create(Easing.SINE_IN_OUT.asWeighedRandom(random, 1f, 2f)).build())
                        .setMotion(direction.scale(Easing.SINE_IN_OUT.asWeighedRandom(random, 0.8f, 1.3f)))
                        .setLifeDelay(lifeDelay)
                        .setLifetime(4)
                        .setBehavior(PointyDirectionalParticleBehavior.pointyDirectional(direction));
                slash.spawnParticles();
            }
        }
    }
}