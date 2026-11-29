package com.sammy.malum.common.block.curiosities.artifice.waveform.wavecharger;

import com.sammy.malum.common.block.curiosities.artifice.waveform.ScheduledRedstoneValue;
import com.sammy.malum.common.block.curiosities.artifice.waveform.WaveformDiodeBlock;
import com.sammy.malum.registry.common.sound.MalumBlockSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import team.lodestar.lodestone.modules.toolkit.sound.SoundPlayer;

public class WaveChargerBlock extends WaveformDiodeBlock<WaveChargerBlockEntity> {

    public WaveChargerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void processInputSignal(Level level, BlockPos pos, BlockState state, WaveChargerBlockEntity diode, ScheduledRedstoneValue input) {
        diode.scheduleOutputChange(diode.outputSignal);
    }

    @Override
    public void processOutputSignal(Level level, BlockPos pos, BlockState state, WaveChargerBlockEntity diode, ScheduledRedstoneValue output, int liveInput) {
        int current = diode.outputSignal;
        float pitch = 1 + current / 60f;

        if (current > liveInput) {
            current--;
            SoundPlayer.create(MalumBlockSoundEvents.WAVECHARGER_DROP).volume(2).pitch(pitch).play(level, pos, SoundSource.BLOCKS);
        }
        if (current < liveInput) {
            current++;
            SoundPlayer.create(MalumBlockSoundEvents.WAVECHARGER_GAIN).volume(2).pitch(pitch).play(level, pos, SoundSource.BLOCKS);
        }
        if (current != diode.outputSignal) {
            int delay = getRedstonePulseDelay(level, pos, state, diode);
            diode.scheduleOutputChange(current, delay);
        }
    }
}
