package com.sammy.malum.common.data.attachment;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import com.sammy.malum.common.block.curiosities.weeping_well.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;

import java.util.*;

public class WeepingWellData {

    public static final float MAX_REJECTION = 80;

    public static final Codec<WeepingWellData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.BOOL.optionalFieldOf("isNearWeepingWell", false).forGetter(h -> h.isNearWeepingWell),
            Codec.BOOL.optionalFieldOf("isInRejectedState", false).forGetter(h -> h.isInRejectedState),
            Codec.INT.optionalFieldOf("voidRejection", 0).forGetter(h -> h.voidRejection),
            Codec.INT.optionalFieldOf("primordialGoopTimer", 0).forGetter(h -> h.primordialGoopTimer)
    ).apply(obj, WeepingWellData::new));

    public boolean isNearWeepingWell;

    public boolean isInRejectedState;
    public int voidRejection;

    public int primordialGoopTimer;

    public WeepingWellData() {
    }

    public WeepingWellData(boolean isNearWeepingWell, boolean isInRejectedState, int voidRejection, int primordialGoopTimer) {
        this.isNearWeepingWell = isNearWeepingWell;
        this.isInRejectedState = isInRejectedState;
        this.voidRejection = voidRejection;
        this.primordialGoopTimer = primordialGoopTimer;
    }

    public void update(LivingEntity living) {
        var level = living.level();
        if (living instanceof Player) {
            if (level.getGameTime() % 80L == 0) {
                isNearWeepingWell = checkForWeepingWell(living).isPresent();
            }
        }
        if (isInGoop()) {
            primordialGoopTimer--;
            if (voidRejection < MAX_REJECTION) {
                voidRejection++;
                if (voidRejection == MAX_REJECTION) {
                    isInRejectedState = true;
                    return;
                }
            }
        }
        if (isInRejectedState) {
            if (voidRejection > 0) {
                voidRejection--;
                if (voidRejection == 0) {
                    isInRejectedState = false;
                }
            }
        }
        if (!isInGoop() && !isInRejectedState) {
            voidRejection = 0;
        }
    }

    public void setGoopStatus() {
        primordialGoopTimer = 2;
    }

    public boolean isInGoop() {
        return primordialGoopTimer > 0;
    }

    public boolean wasJustRejected() {
        return isInRejectedState && voidRejection == MAX_REJECTION;
    }

    public static Optional<VoidConduitBlockEntity> checkForWeepingWell(LivingEntity livingEntity) {
        var level = livingEntity.level();
        var conduits = VoidConduitBlockEntity.getLoadedConduits(level);
        if (conduits.isEmpty()) {
            return Optional.empty();
        }
        var origin = livingEntity.blockPosition();
        for (var pos : conduits) {
            if (Math.abs(pos.getX() - origin.getX()) <= 24
                    && Math.abs(pos.getY() - origin.getY()) <= 24
                    && Math.abs(pos.getZ() - origin.getZ()) <= 24
                    && level.isLoaded(pos)
                    && level.getBlockEntity(pos) instanceof VoidConduitBlockEntity conduit
                    && !conduit.isRemoved()) {
                return Optional.of(conduit);
            }
        }
        return Optional.empty();
    }
}