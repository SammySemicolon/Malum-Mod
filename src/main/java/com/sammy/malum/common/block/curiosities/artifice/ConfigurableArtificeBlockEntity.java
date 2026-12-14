package com.sammy.malum.common.block.curiosities.artifice;

import com.sammy.malum.common.payloads.block.BlockEntityDataUpdatePayload;
import com.sammy.malum.registry.common.*;
import com.sammy.malum.registry.common.sound.*;
import com.sammy.malum.visual_effects.networked.spirit_diode.WaveformDiodeToggleStateParticleEffect;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.modules.toolkit.blockentity.*;
import team.lodestar.lodestone.modules.rendering.particle.standard.data.color.*;
import team.lodestar.lodestone.modules.toolkit.sound.SoundPlayer;

import java.awt.*;

public abstract class ConfigurableArtificeBlockEntity<T extends OpenStateUpdateData> extends LodestoneBlockEntity implements BlockEntityDataUpdatePayload.StateUpdatePayloadResponder<T> {

    protected T stateData;

    public int closeDelay;

    public ConfigurableArtificeBlockEntity(LodestoneBlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider pRegistries) {
        super.loadAdditional(tag, pRegistries);
        stateData = load(tag, getStateDataCodec(), "state_data");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        save(tag, getStateDataCodec(), "state_data", stateData);
    }

    @Override
    public void acceptStateData(ServerLevel level, T data) {
        if (!canBeConfigured()) {
            return;
        }
        var configurationTarget = getConfigurationTarget();
        if (configurationTarget != this) {
            configurationTarget.acceptStateData(level, data);
            return;
        }
        var state = getBlockState();
        boolean isOpen = data.isOpen();
        if (state.getValue(BlockStateProperties.OPEN) != isOpen) {
            var pos = getBlockPos();
            setStateData(data);
            level.setBlock(pos, state.cycle(BlockStateProperties.OPEN), 3);

            var color = ColorParticleData.create(new Color(170, 15, 1), new Color(129, 12, 0));
            var sound = isOpen ? MalumBlockSoundEvents.WAVEFORM_CONFIG_OPEN : MalumBlockSoundEvents.WAVEFORM_CONFIG_CLOSE;
            float pitch = Easing.SINE_IN_OUT.asWeighedRandom(level.getRandom(), 0.9f, 1.1f);
            MalumParticleEffectTypes.WAVEFORM_DIODE_TOGGLE.createEffect()
                    .at(pos)
                    .customData(new WaveformDiodeToggleStateParticleEffect.WaveformDiodeStateSwapParticleData(isOpen))
                    .color(color)
                    .spawn(level);
            SoundPlayer.create(sound).volume(0.8f).pitch(pitch).play(this, SoundSource.BLOCKS);
            setDirty();
        }
        closeDelay = isOpen ? 100 : 0;
    }

    @Override
    public void setStateData(T stateData) {
        this.stateData = stateData;
    }

    @Override
    public T getStateData() {
        return stateData;
    }

    public abstract T getDefaultStateData();

    @Override
    public void serverTick(ServerLevel level) {
        if (closeDelay > 0) {
            closeDelay--;
            if (closeDelay == 0) {
                acceptStateData(level, getDefaultStateData());
            }
        }
    }

    public ConfigurableArtificeBlockEntity<T> getConfigurationTarget() {
        return this;
    }

    public boolean canBeConfigured() {
        return true;
    }
}