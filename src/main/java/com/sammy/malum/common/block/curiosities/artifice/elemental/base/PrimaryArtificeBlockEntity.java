package com.sammy.malum.common.block.curiosities.artifice.elemental.base;

import com.sammy.malum.common.block.curiosities.artifice.elemental.ArtificeBlockConnectionData;
import com.sammy.malum.common.block.curiosities.artifice.elemental.SequencedBlockConnectionArray;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntityType;

import java.util.HashSet;

public abstract class PrimaryArtificeBlockEntity extends ElementalArtificeBlockEntity {

    protected ArtificeBlockConnectionData connectionData;

    public PrimaryArtificeBlockEntity(LodestoneBlockEntityType<? extends PrimaryArtificeBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract ArtificeBlockConnectionData bakeConnectionData(ServerLevel level, SequencedBlockConnectionArray array);

    public abstract void activate(ServerLevel level, boolean powered);

    public abstract void gatherConnectionData(ServerLevel level, HashSet<SecondaryArtificeBlockEntity> connectedBlocks);

    public abstract void clearConnectionData();

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        connectionData = ArtificeBlockConnectionData.CODEC.parse(NbtOps.INSTANCE, tag.get("connection_data")).result().orElse(null);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (connectionData != null) {
            ArtificeBlockConnectionData.CODEC.encodeStart(NbtOps.INSTANCE, connectionData).result().ifPresent(nbt -> tag.put("connection_data", nbt));
        }
    }

    public final void setConnectionData(ArtificeBlockConnectionData connectionData) {
        this.connectionData = connectionData;
        setDirty();
    }

    public ArtificeBlockConnectionData getConnectionData() {
        return connectionData;
    }
}