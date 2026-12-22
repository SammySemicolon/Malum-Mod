package com.sammy.malum.common.entity.bolt.wand;

import com.mojang.datafixers.util.Pair;
import com.sammy.malum.common.entity.bolt.AbstractBoltProjectile;
import com.sammy.malum.common.entity.bolt.staff.AbstractStaffBoltProjectile;
import com.sammy.malum.registry.common.MalumParticleEffectTypes;
import com.sammy.malum.registry.common.MalumParticles;
import com.sammy.malum.registry.common.entity.MalumEntityTypes;
import com.sammy.malum.registry.common.magic.MalumSpiritTypes;
import com.sammy.malum.visual_effects.SpiritLightSpecs;
import com.sammy.malum.visual_effects.networked.MalumNetworkedParticleEffectColorData;
import com.sammy.malum.visual_effects.networked.staff.BoltImpactParticleEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.modules.rendering.LodestoneRenderingSystem;
import team.lodestar.lodestone.modules.rendering.particle.standard.builder.WorldParticleBuilder;
import team.lodestar.lodestone.modules.rendering.particle.standard.data.GenericParticleData;
import team.lodestar.lodestone.modules.rendering.particle.standard.data.color.ColorParticleData;
import team.lodestar.lodestone.modules.rendering.particle.standard.data.spin.SpinParticleData;
import team.lodestar.lodestone.modules.rendering.particle.standard.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.modules.rendering.particle.standard.world.LodestoneWorldParticle;
import team.lodestar.lodestone.modules.rendering.particle.standard.world.behaviors.DirectionalParticleBehavior;
import team.lodestar.lodestone.modules.rendering.trail.TrailDefinition;

import java.util.function.Consumer;

public class ArcaneBolt extends AbstractWandBoltProjectile {

    protected final TrailDefinition trailDefinition = new TrailDefinition(20);

    public ArcaneBolt(Level level) {
        super(MalumEntityTypes.ARCANE_BOLT.get(), level);
    }

    @Override
    public int getMaxAge() {
        return 40;
    }

    @Override
    public Pair<BoltImpactParticleEffect, MalumNetworkedParticleEffectColorData> getImpactParticleEffect() {
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            trailDefinition.captureData(position(), getDeltaMovement());
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void spawnParticles() {
        Level level = level();
        Vec3 position = position();
        Vec3 norm = getDeltaMovement().normalize().scale(0.05f);
        var lightSpecs = SpiritLightSpecs.spiritLightSpecs(level, position, MalumSpiritTypes.WICKED_SPIRIT);
        lightSpecs.getBuilder()
                .setRenderTarget(LodestoneRenderingSystem.LATE_DEFERRED_RENDER)
                .multiplyLifetime(1.25f)
                .setMotion(norm);
        lightSpecs.getBloomBuilder()
                .setRenderTarget(LodestoneRenderingSystem.LATE_DEFERRED_RENDER)
                .multiplyLifetime(1.25f)
                .setMotion(norm);
        lightSpecs.spawnParticles();
    }

    public TrailDefinition getTrailDefinition() {
        return trailDefinition;
    }
}