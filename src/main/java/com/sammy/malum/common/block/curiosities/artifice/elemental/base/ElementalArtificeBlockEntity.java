package com.sammy.malum.common.block.curiosities.artifice.elemental.base;

import com.sammy.malum.common.block.curiosities.artifice.ConfigurableArtificeBlockEntity;
import com.sammy.malum.common.block.curiosities.artifice.elemental.ElementalArtificeUpdateData;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.*;
import team.lodestar.lodestone.modules.toolkit.blockentity.LodestoneBlockEntityType;

public abstract class ElementalArtificeBlockEntity extends ConfigurableArtificeBlockEntity<ElementalArtificeUpdateData> {

    public ElementalArtificeBlockEntity(LodestoneBlockEntityType<? extends ElementalArtificeBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        stateData = new ElementalArtificeUpdateData();
    }
}