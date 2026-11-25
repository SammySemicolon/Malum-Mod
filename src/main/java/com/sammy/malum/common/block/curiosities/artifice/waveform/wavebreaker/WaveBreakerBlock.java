package com.sammy.malum.common.block.curiosities.artifice.waveform.wavebreaker;

import com.sammy.malum.common.block.curiosities.artifice.waveform.ScheduledRedstoneValue;
import com.sammy.malum.common.block.curiosities.artifice.waveform.WaveformDiodeBlock;
import com.sammy.malum.common.block.curiosities.artifice.waveform.wavecharger.WaveChargerBlockEntity;
import com.sammy.malum.registry.common.sound.MalumBlockSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import team.lodestar.lodestone.modules.toolkit.sound.SoundPlayer;

public class WaveBreakerBlock extends WaveformDiodeBlock<WaveBreakerBlockEntity> {

    public WaveBreakerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void processInputSignal(Level level, BlockPos pos, BlockState state, WaveBreakerBlockEntity diode, ScheduledRedstoneValue input) {
        if (input.isIncrease()) {
            int delay = getRedstonePulseDelay(level, pos, state, diode);
            diode.scheduleOutputChange(diode.inputSignal, delay);
            SoundPlayer.create(MalumBlockSoundEvents.WAVEBREAKER_STORE).play(level, pos, SoundSource.BLOCKS);
        }
        else {
            diode.scheduleOutputChange(diode.inputSignal);
        }
    }

    @Override
    public void processOutputSignal(Level level, BlockPos pos, BlockState state, WaveBreakerBlockEntity diode, ScheduledRedstoneValue output, int liveInput) {
        if (output.isIncrease()) {
            SoundPlayer.create(MalumBlockSoundEvents.WAVEBREAKER_RELEASE).play(level, pos, SoundSource.BLOCKS);
        }
    }
}
