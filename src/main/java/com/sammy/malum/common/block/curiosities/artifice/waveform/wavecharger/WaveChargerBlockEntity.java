package com.sammy.malum.common.block.curiosities.artifice.waveform.wavecharger;

import com.sammy.malum.common.block.curiosities.artifice.waveform.WaveformDiodeBlockEntity;
import com.sammy.malum.registry.common.block.MalumBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class WaveChargerBlockEntity extends WaveformDiodeBlockEntity {

    public WaveChargerBlockEntity(BlockPos pos, BlockState state) {
        super(MalumBlockEntities.WAVECHARGER.get(), pos, state);
    }
}
