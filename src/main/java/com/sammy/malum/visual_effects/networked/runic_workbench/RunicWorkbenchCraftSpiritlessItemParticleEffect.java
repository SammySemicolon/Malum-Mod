package com.sammy.malum.visual_effects.networked.runic_workbench;

import java.util.Optional;

import com.sammy.malum.common.block.curiosities.sorcery.runic_workbench.RunicWorkbenchBlockEntity;
import com.sammy.malum.visual_effects.block.RunicWorkbenchParticleEffects;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectColorData;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectType;
import io.netty.buffer.ByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectExtraData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectPositionData;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public class RunicWorkbenchCraftSpiritlessItemParticleEffect extends MalumNetworkedParticleEffectType<RunicWorkbenchEffectData> {

    public RunicWorkbenchCraftSpiritlessItemParticleEffect(String id) {
        super(id);
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectColorData>> getColorCodec() {
        return Optional.empty();
    }

    @Override
    public Optional<StreamCodec<ByteBuf, ? extends NetworkedParticleEffectExtraData>> getExtraCodec() {
        return Optional.of((StreamCodec<ByteBuf, RunicWorkbenchEffectData>) (Object) RunicWorkbenchEffectData.STREAM_CODEC);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void act(Level level, RandomSource random, NetworkedParticleEffectPositionData positionData, MalumNetworkedParticleEffectColorData colorData, RunicWorkbenchEffectData extraData) {
        if (!(level.getBlockEntity(positionData.getAsBlockPos()) instanceof RunicWorkbenchBlockEntity runicWorkbench)) {
            return;
        }
        RunicWorkbenchParticleEffects.craftItemParticles(level, runicWorkbench, extraData);
    }
}