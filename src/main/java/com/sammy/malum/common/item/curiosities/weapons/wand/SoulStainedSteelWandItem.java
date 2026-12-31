package com.sammy.malum.common.item.curiosities.weapons.wand;

import com.sammy.malum.common.entity.bolt.wand.AbstractWandBoltProjectile;
import com.sammy.malum.common.entity.bolt.wand.ArcaneBolt;
import com.sammy.malum.common.item.curiosities.weapons.staff.AbstractStaffItem;
import com.sammy.malum.core.handlers.GeasEffectHandler;
import com.sammy.malum.registry.common.magic.MalumGeasEffectTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.lodestone.modules.toolkit.item.LodestoneItemProperties;
import team.lodestar.wayward_attributes.core.registry.WaywardAttributeTypes;

import static com.sammy.malum.registry.common.MalumBaseItemAttributes.WAND_SPELL_CAPACITY;
import static com.sammy.malum.registry.common.MalumBaseItemAttributes.WAND_SPELL_RECOVERY_RATE;
import static team.lodestar.wayward_attributes.core.registry.WaywardBaseItemAttributes.MAGIC_DAMAGE;

public class SoulStainedSteelWandItem extends AbstractWandItem {

    public SoulStainedSteelWandItem(Tier tier, LodestoneItemProperties properties, float attackDamage, float attackSpeed, float magicDamage, float spellCapacity, float spellRecoveryRate) {
        super(tier, properties.attributes(b -> b.setValue(MAGIC_DAMAGE, magicDamage).setValue(WAND_SPELL_CAPACITY, spellCapacity).setValue(WAND_SPELL_RECOVERY_RATE, spellRecoveryRate)), attackDamage, attackSpeed);
    }

    @Override
    public void castSpell(Level level, Player player, ItemStack wand, InteractionHand hand) {
        float magicDamage = (float) player.getAttributes().getValue(WaywardAttributeTypes.MAGIC_DAMAGE);
        var projectile = fireProjectile(player, hand, ArcaneBolt::new, 3f, 2f, magicDamage, 0);
        level.addFreshEntity(projectile);
    }

    public <T extends AbstractWandBoltProjectile> T fireProjectile(LivingEntity owner, InteractionHand hand, AbstractStaffItem.BoltFactory<T> factory, float velocity, float pitchOffset, float magicDamage, int spawnDelay) {
        var level = owner.level();
        var pos = getProjectileSpawnPos(owner, hand, 0.5f, 0.5f);
        var entity = factory.makeBolt(level);
        entity.setPos(pos);
        boolean isHoming = GeasEffectHandler.hasGeas(owner, MalumGeasEffectTypes.OATH_OF_THE_OVERKEEN_EYE);
        entity.shootFromStaff(owner, owner.getXRot(), owner.getYRot(), -pitchOffset, velocity, 0F);
        entity.setData(owner, magicDamage, spawnDelay, isHoming);
        return entity;
    }

    @Override
    public void spawnSpellParticles(Level level, Player player, ItemStack wand, InteractionHand hand, Vec3 particlePos, double chargeDelta) {

    }
}
