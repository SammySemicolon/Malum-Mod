package com.sammy.malum.common.block.curiosities.artifice.waveform.wavecharger;

import com.sammy.malum.common.block.curiosities.artifice.waveform.WaveformDiodeBlock;
import com.sammy.malum.registry.common.sound.*;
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
    public boolean handleOutputSignal(Level level, BlockPos pos, BlockState state, WaveChargerBlockEntity diode, int liveSignal) {
        int startingSignal = diode.outputSignal;
        float pitch = 1 + startingSignal / 60f;

        if (startingSignal > liveSignal) {
            diode.outputSignal--;
            SoundPlayer.create(MalumBlockSoundEvents.WAVECHARGER_DROP).pitch(pitch).play(level, pos, SoundSource.BLOCKS);
            return true;
        }
        if (startingSignal < liveSignal) {
            diode.outputSignal++;
            SoundPlayer.create(MalumBlockSoundEvents.WAVECHARGER_GAIN).pitch(pitch).play(level, pos, SoundSource.BLOCKS);
            return true;
        }
        return false;
    }

    @Override
    public boolean acceptInputSignal(Level level, BlockPos pos, BlockState state, WaveChargerBlockEntity diode, int liveSignal) {
        return liveSignal != diode.outputSignal;
    }
}
