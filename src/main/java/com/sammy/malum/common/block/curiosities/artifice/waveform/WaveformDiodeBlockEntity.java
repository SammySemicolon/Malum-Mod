package com.sammy.malum.common.block.curiosities.artifice.waveform;

import com.mojang.serialization.Codec;
import com.sammy.malum.common.block.curiosities.artifice.ConfigurableArtificeBlockEntity;
import com.sammy.malum.common.block.curiosities.artifice.RedstoneTimeIntervalType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.*;
import net.minecraft.world.level.block.state.BlockState;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntityType;

import static net.minecraft.network.chat.Component.translatable;

public class WaveformDiodeBlockEntity extends ConfigurableArtificeBlockEntity<WaveformDiodeUpdateData> {

    public RedstoneTimeIntervalType type = RedstoneTimeIntervalType.REDSTONE_TICK;
    public int frequency = 20;

    protected ScheduledRedstoneValue scheduledInput;
    protected ScheduledRedstoneValue scheduledOutput;

    public int inputSignal;
    public int outputSignal;

    public WaveformDiodeBlockEntity(LodestoneBlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public Codec<WaveformDiodeUpdateData> getStateDataCodec() {
        return WaveformDiodeUpdateData.CODEC;
    }

    @Override
    public WaveformDiodeUpdateData getDefaultStateData() {
        return new WaveformDiodeUpdateData(type, frequency, false);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider pRegistries) {
        super.loadAdditional(tag, pRegistries);
        scheduledInput = load(tag, ScheduledRedstoneValue.CODEC, "scheduled_input");
        scheduledOutput = load(tag, ScheduledRedstoneValue.CODEC, "scheduled_output");
        inputSignal = tag.getInt("input_signal");
        outputSignal = tag.getInt("output_signal");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        save(tag, ScheduledRedstoneValue.CODEC, "scheduled_input", scheduledInput);
        save(tag, ScheduledRedstoneValue.CODEC, "scheduled_output", scheduledOutput);
        tag.putInt("input_signal", inputSignal);
        tag.putInt("output_signal", outputSignal);
    }

    public void scheduleInputChange(int signalStrength) {
        assert level != null;
        this.scheduledInput = new ScheduledRedstoneValue(signalStrength);
        scheduleBlockTick(1);
    }

    public void scheduleOutputChange(int signalStrength) {
        scheduleOutputChange(signalStrength, 1);
    }

    public void scheduleOutputChange(int signalStrength, int delay) {
        assert level != null;
        this.scheduledOutput = new ScheduledRedstoneValue(signalStrength);
        scheduleBlockTick(delay);
    }

    public ScheduledRedstoneValue getScheduledInput() {
        return scheduledInput;
    }

    public ScheduledRedstoneValue getScheduledOutput() {
        return scheduledOutput;
    }

    public int getAdjustedFrequency() {
        return frequency * type.timeScale;
    }

    public int getInputSignal() {
        return Mth.clamp(inputSignal, 0, 15);
    }

    public int getOutputSignal() {
        return Mth.clamp(outputSignal, 0, 15);
    }

    //TODO: Move to LodestoneBlockEntity
    protected void scheduleBlockTick(int delay) {
        var pos = getBlockPos();
        var block = getBlockState().getBlock();
        assert level != null;
        level.scheduleTick(pos, block, delay);
    }
}