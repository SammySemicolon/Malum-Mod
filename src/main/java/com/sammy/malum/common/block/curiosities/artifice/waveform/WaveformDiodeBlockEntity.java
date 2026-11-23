package com.sammy.malum.common.block.curiosities.artifice.waveform;

import com.sammy.malum.common.block.curiosities.artifice.ArtificeTinkeringInfo;
import com.sammy.malum.common.block.curiosities.artifice.ConfigurableArtificeBlockEntity;
import com.sammy.malum.common.block.curiosities.artifice.RedstoneTimeIntervalType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.*;
import net.minecraft.world.level.block.state.BlockState;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntityType;

import static net.minecraft.network.chat.Component.translatable;

public class WaveformDiodeBlockEntity extends ConfigurableArtificeBlockEntity {

    public RedstoneTimeIntervalType type = RedstoneTimeIntervalType.REDSTONE_TICK;
    public int frequency = 20;

    public int acceptedSignal = -1;
    public int outputSignal;

    public WaveformDiodeBlockEntity(LodestoneBlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public SpiritDiodeConfigurationInfo defaultTinkeringState() {
        return new SpiritDiodeConfigurationInfo(type, frequency);
    }

    @Override
    protected void loadAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries) {
        super.loadAdditional(pTag, pRegistries);
        type = RedstoneTimeIntervalType.valueOf(pTag.getString("type"));
        frequency = pTag.getInt("frequency");

        acceptedSignal = pTag.getInt("accepted_signal");
        outputSignal = pTag.getInt("output_signal");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("type", type.name());
        tag.putInt("frequency", frequency);

        tag.putInt("proposed_signal", acceptedSignal);
        tag.putInt("output_signal", outputSignal);
    }

    @Override
    public void setInfo(ArtificeTinkeringInfo info) {
        if (info instanceof SpiritDiodeConfigurationInfo spiritDiodeConfigurationInfo) {
            type = spiritDiodeConfigurationInfo.type();
            frequency = spiritDiodeConfigurationInfo.frequency();
        }
    }

    public int getAdjustedFrequency() {
        return frequency * type.timeScale;
    }

    public int getAcceptedSignal() {
        return Mth.clamp(acceptedSignal, 0, 15);
    }

    public boolean hasAcceptedSignal() {
        return acceptedSignal >= 0;
    }

    public int getOutputSignal() {
        return Mth.clamp(outputSignal, 0, 15);
    }
}