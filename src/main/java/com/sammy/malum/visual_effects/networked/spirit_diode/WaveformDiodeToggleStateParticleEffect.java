package com.sammy.malum.visual_effects.networked.spirit_diode;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.visual_effects.block.SpiritDiodeParticleEffects;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectColorData;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;

import java.util.Optional;

public class WaveformDiodeToggleStateParticleEffect extends MalumNetworkedParticleEffectType<WaveformDiodeToggleStateParticleEffect.WaveformDiodeStateSwapParticleData> {

    public record WaveformDiodeStateSwapParticleData(boolean state) implements NetworkedParticleEffectExtraData {
        public static final Codec<WaveformDiodeStateSwapParticleData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.BOOL.fieldOf("state").forGetter(WaveformDiodeStateSwapParticleData::state)
        ).apply(instance, WaveformDiodeStateSwapParticleData::new));

        public static final StreamCodec<ByteBuf, WaveformDiodeStateSwapParticleData> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.BOOL, WaveformDiodeStateSwapParticleData::state,
                        WaveformDiodeStateSwapParticleData::new
                );
    }

    public WaveformDiodeToggleStateParticleEffect(String id) {
        super(id);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, MalumNetworkedParticleEffectColorData colorData, WaveformDiodeStateSwapParticleData extraData) {
        SpiritDiodeParticleEffects.toggleSpiritDiode(positionData, colorData, extraData.state);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of(WaveformDiodeStateSwapParticleData.STREAM_CODEC);
    }
}