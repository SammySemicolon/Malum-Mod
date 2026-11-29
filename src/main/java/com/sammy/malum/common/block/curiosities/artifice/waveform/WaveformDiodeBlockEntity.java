package com.sammy.malum.common.block.curiosities.artifice.waveform;

import com.sammy.malum.common.block.curiosities.artifice.ArtificeTinkeringInfo;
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

public class WaveformDiodeBlockEntity extends ConfigurableArtificeBlockEntity {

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
    public SpiritDiodeConfigurationInfo defaultTinkeringState() {
        return new SpiritDiodeConfigurationInfo(type, frequency);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider pRegistries) {
        super.loadAdditional(tag, pRegistries);
        type = RedstoneTimeIntervalType.valueOf(tag.getString("type"));
        frequency = tag.getInt("frequency");

        scheduledInput = ScheduledRedstoneValue.CODEC.parse(NbtOps.INSTANCE, tag.get("scheduled_input")).result().orElse(null);
        scheduledOutput = ScheduledRedstoneValue.CODEC.parse(NbtOps.INSTANCE, tag.get("scheduled_output")).result().orElse(null);
        inputSignal = tag.getInt("input_signal");
        outputSignal = tag.getInt("output_signal");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("type", type.name());
        tag.putInt("frequency", frequency);


        if (scheduledInput != null) {
            ScheduledRedstoneValue.CODEC.encodeStart(NbtOps.INSTANCE, scheduledInput).result().ifPresent(nbt -> tag.put("scheduled_input", nbt));
        }
        if (scheduledOutput != null) {
            ScheduledRedstoneValue.CODEC.encodeStart(NbtOps.INSTANCE, scheduledOutput).result().ifPresent(nbt -> tag.put("scheduled_output", nbt));
        }
        tag.putInt("input_signal", inputSignal);
        tag.putInt("output_signal", outputSignal);
    }

    @Override
    public void setInfo(ArtificeTinkeringInfo info) {
        if (info instanceof SpiritDiodeConfigurationInfo spiritDiodeConfigurationInfo) {
            type = spiritDiodeConfigurationInfo.type();
            frequency = spiritDiodeConfigurationInfo.frequency();
        }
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