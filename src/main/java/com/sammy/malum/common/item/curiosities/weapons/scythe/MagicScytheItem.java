package com.sammy.malum.common.item.curiosities.weapons.scythe;

import com.sammy.malum.common.item.spirit.*;
import com.sammy.malum.core.systems.spirit.SpiritLike;
import com.sammy.malum.registry.common.magic.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import team.lodestar.lodestone.modules.toolkit.item.*;
import team.lodestar.wayward_attributes.core.registry.WaywardAttributeTypes;

import static team.lodestar.wayward_attributes.core.registry.WaywardBaseItemAttributes.*;


public class MagicScytheItem extends MalumScytheItem {

    public MagicScytheItem(Tier tier, LodestoneItemProperties properties, float attackDamage, float attackSpeed, float magicDamage, float sweepDamage, float sweepRadius) {
        super(tier, properties.attributes(b -> b.setValue(MAGIC_DAMAGE, magicDamage)), attackDamage, attackSpeed, sweepDamage, sweepRadius);
    }
}
