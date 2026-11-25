package com.sammy.malum.common.block.curiosities.artifice.waveform.wavebanker;

import com.sammy.malum.common.block.curiosities.artifice.waveform.ScheduledRedstoneValue;
import com.sammy.malum.common.block.curiosities.artifice.waveform.WaveformDiodeBlock;
import com.sammy.malum.registry.common.sound.MalumBlockSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import team.lodestar.lodestone.modules.toolkit.sound.SoundPlayer;

public class WaveBankerBlock extends WaveformDiodeBlock<WaveBankerBlockEntity> {
    public WaveBankerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void processInputSignal(Level level, BlockPos pos, BlockState state, WaveBankerBlockEntity diode, ScheduledRedstoneValue input) {
        if (input.isIncrease()) {
            diode.scheduleOutputChange(diode.inputSignal);
            SoundPlayer.create(MalumBlockSoundEvents.WAVEBANKER_STORE).play(level, pos, SoundSource.BLOCKS);
        }
        else {
            int delay = getRedstonePulseDelay(level, pos, state, diode);
            diode.scheduleOutputChange(diode.inputSignal, delay);
        }
    }

    @Override
    public void processOutputSignal(Level level, BlockPos pos, BlockState state, WaveBankerBlockEntity diode, ScheduledRedstoneValue output, int liveInput) {
        if (output.isDecrease()) {
            SoundPlayer.create(MalumBlockSoundEvents.WAVEBANKER_DROP).play(level, pos, SoundSource.BLOCKS);
        }
    }
}
