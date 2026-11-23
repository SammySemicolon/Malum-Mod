package com.sammy.malum.common.block.curiosities.artifice.waveform.wavebreaker;

import com.sammy.malum.common.block.curiosities.artifice.waveform.WaveformDiodeBlock;
import com.sammy.malum.registry.common.sound.*;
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
    public boolean handleOutputSignal(Level level, BlockPos pos, BlockState state, WaveBreakerBlockEntity diode, int liveSignal) {
        if (diode.acceptedSignal != 0 && diode.pendingSignal == 0) {
            diode.pendingSignal = diode.acceptedSignal;
            SoundPlayer.create(MalumBlockSoundEvents.WAVEBREAKER_STORE).play(level, pos, SoundSource.BLOCKS);
            return true;
        }
        if (diode.outputSignal != diode.pendingSignal) {
            diode.outputSignal = diode.pendingSignal;
            if (diode.outputSignal > 0) {
                SoundPlayer.create(MalumBlockSoundEvents.WAVEBREAKER_RELEASE).play(level, pos, SoundSource.BLOCKS);
            }
        }
        diode.pendingSignal = diode.acceptedSignal;
        return liveSignal != diode.outputSignal;
    }

    @Override
    public int redstoneTicksUntilUpdate(Level level, BlockPos pos, BlockState state, WaveBreakerBlockEntity diode, int liveSignal) {
        if (diode.pendingSignal == diode.outputSignal || diode.pendingSignal == 0) {
            return 4;
        }
        return super.redstoneTicksUntilUpdate(level, pos, state, diode, liveSignal);
    }

    @Override
    public boolean acceptInputSignal(Level level, BlockPos pos, BlockState state, WaveBreakerBlockEntity diode, int liveSignal) {
        return diode.pendingSignal == diode.outputSignal;
    }
}
