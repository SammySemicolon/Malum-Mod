
package com.sammy.malum.common.block.curiosities.artifice.waveform.wavebreaker;

import com.sammy.malum.common.block.curiosities.artifice.waveform.WaveformDiodeBlockEntity;
import com.sammy.malum.registry.common.block.MalumBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

public class WaveBreakerBlockEntity extends WaveformDiodeBlockEntity {

    public int pendingSignal;

    public WaveBreakerBlockEntity(BlockPos pos, BlockState state) {
        super(MalumBlockEntities.WAVEBREAKER.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("pending_signal", pendingSignal);
    }

    @Override
    protected void loadAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries) {
        super.loadAdditional(pTag, pRegistries);
        pendingSignal = pTag.getInt("pending_signal");
    }
}
