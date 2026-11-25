package com.sammy.malum.common.block.curiosities.artifice.waveform.wavemaker;

import com.sammy.malum.common.block.curiosities.artifice.waveform.ScheduledRedstoneValue;
import com.sammy.malum.common.block.curiosities.artifice.waveform.WaveformDiodeBlock;
import com.sammy.malum.registry.common.sound.MalumBlockSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import team.lodestar.lodestone.modules.toolkit.sound.SoundPlayer;

public class WaveMakerBlock extends WaveformDiodeBlock<WaveMakerBlockEntity> {

    public WaveMakerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void processInputSignal(Level level, BlockPos pos, BlockState state, WaveMakerBlockEntity diode, ScheduledRedstoneValue input) {
//        diode.scheduleOutputChange(0);
    }

    @Override
    public void processOutputSignal(Level level, BlockPos pos, BlockState state, WaveMakerBlockEntity diode, ScheduledRedstoneValue output, int liveInput) {
//        int opposite = output.getOpposite();
//        if (diode.inverted) {
//            diode.scheduleOutputChange(opposite, 2);
//            SoundPlayer.create(MalumBlockSoundEvents.WAVEMAKER_PULSE).play(level, pos, SoundSource.BLOCKS);
//        }
//        else {
//            int delay = getRedstonePulseDelay(level, pos, state, diode);
//            diode.scheduleOutputChange(opposite, delay);
//        }
//        diode.inverted = !diode.inverted;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
//        if (oldState.getBlock().equals(this)) {
//            return;
//        }
//        if (level.getBlockEntity(pos) instanceof WaveMakerBlockEntity diode) {
//            diode.scheduleOutputChange(0);
//        }
    }
}
