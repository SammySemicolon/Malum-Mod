package com.sammy.malum.common.item.curiosities.weapons.wand;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.lodestone.modules.toolkit.item.LodestoneItemProperties;

import static com.sammy.malum.registry.common.MalumBaseItemAttributes.*;
import static team.lodestar.wayward_attributes.core.registry.WaywardBaseItemAttributes.*;

public class SouledIronWandItem extends AbstractWandItem{

    public SouledIronWandItem(Tier tier, LodestoneItemProperties properties, float attackDamage, float attackSpeed, float magicDamage, float spellCapacity, float spellRecoveryRate) {
        super(tier, properties.attributes(b -> b.setValue(MAGIC_DAMAGE, magicDamage).setValue(WAND_SPELL_CAPACITY, spellCapacity).setValue(WAND_SPELL_RECOVERY_RATE, spellRecoveryRate)), attackDamage, attackSpeed);
    }

    @Override
    public void castSpell(Level level, Player player, ItemStack wand, InteractionHand hand) {

    }

    @Override
    public void spawnSpellParticles(Level level, Player player, ItemStack wand, InteractionHand hand, Vec3 particlePos, double chargeDelta) {

    }
}
