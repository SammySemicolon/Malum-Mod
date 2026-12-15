package com.sammy.malum.common.entity.mob.cultist.cherub.goal;

import com.sammy.malum.common.entity.mob.cultist.cherub.CherubCultist;
import com.sammy.malum.common.entity.mob.cultist.cherub.CherubMoveControl;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import team.lodestar.lodestone.modules.core.easing.Easing;


import java.util.EnumSet;
import java.util.function.Predicate;

public class CherubOrbitEnemyGoal extends Goal {

    protected final CherubCultist cherub;
    protected final Predicate<CherubCultist> condition;

    protected final double speedModifier;
    protected final float orbitRadius;
    protected final float approachRadius;
    protected final int flightInterval;

    private int flightTime;
    private int randomizedFlightInterval;
    private int stockedRepositioning;
    private float orbitRate;

    public static CherubOrbitEnemyGoal aggressive(CherubCultist cherub, double speedModifier) {
        return new CherubOrbitEnemyGoal(cherub, CherubCultist::isFeisty, speedModifier, CherubCultist.AGGRESSIVE_ENEMY_ORBIT_RADIUS, CherubCultist.ENEMY_APPROACH_RADIUS, CherubCultist.DISRUPTIVE_FLIGHT_INTERVAL);
    }

    public static CherubOrbitEnemyGoal evasive(CherubCultist cherub, double speedModifier) {
        return new CherubOrbitEnemyGoal(cherub, CherubCultist::isScared, speedModifier, CherubCultist.EVASIVE_ENEMY_ORBIT_RADIUS, CherubCultist.ENEMY_APPROACH_RADIUS, CherubCultist.DISRUPTIVE_FLIGHT_INTERVAL);
    }

    public CherubOrbitEnemyGoal(CherubCultist cherub, Predicate<CherubCultist> condition, double speedModifier, float orbitRadius, float approachRadius, int flightInterval) {
        this.cherub = cherub;
        this.condition = condition;
        this.speedModifier = speedModifier;
        this.orbitRadius = orbitRadius;
        this.approachRadius = approachRadius;
        this.flightInterval = flightInterval;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!condition.test(cherub)) {
            return false;
        }
        var leader = cherub.getLeader();
        if (leader != null) {
            return false;
        }
        var target = cherub.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        return cherub.isTargetWithinRadius(approachRadius);
    }

    @Override
    public boolean canContinueToUse() {
        return cherub.getTarget() != null && cherub.getLeader() == null && condition.test(cherub);
    }

    @Override
    public void start() {
        var target = cherub.getTarget();
        if (target == null) {
            return;
        }
        var moveControl = cherub.getMoveControl();
        scrambleMovement(moveControl);
        flyTowardsTarget(moveControl, target);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        var target = cherub.getTarget();
        if (target == null) {
            return;
        }
        var moveControl = cherub.getMoveControl();
        flightTime++;
        if (flightTime >= randomizedFlightInterval) {
            scrambleMovement(moveControl);
            flightTime = 0;
        }
        flyTowardsTarget(moveControl, target);
    }

    public void flyTowardsTarget(CherubMoveControl moveControl, LivingEntity target) {
        var targetPosition = target.position().add(0, target.getBbHeight()/2f, 0);
        float orbit = orbitRate;
        double speed = speedModifier;

        if (randomizedFlightInterval < 10) {
            float delta = 1 - (randomizedFlightInterval / 10f);

            orbit /= Easing.CIRC_IN_OUT.lerp(delta, 1f, 16f);
            speed /= Easing.CIRC_OUT.lerp(delta, 1f, 4f);
        }
        moveControl.setWantedPosition(targetPosition.x, targetPosition.y, targetPosition.z, speed);
        moveControl.stepAngle(orbit);
    }

    public void scrambleMovement(CherubMoveControl moveControl) {
        moveControl.setRandomOrbitOffset(orbitRadius);
        orbitRate = Easing.SINE_IN_OUT.asWeighedRandom(cherub.getRandom(), -0.05f, 0.05f);

        float min = flightInterval * 0.8f;
        float max = flightInterval * 1.8f;
        randomizedFlightInterval = Mth.floor(Easing.SINE_IN_OUT.asWeighedRandom(cherub.getRandom(), min, max));
        if (stockedRepositioning > 0) {
            randomizedFlightInterval /= 3;
            stockedRepositioning--;
        }
    }
}