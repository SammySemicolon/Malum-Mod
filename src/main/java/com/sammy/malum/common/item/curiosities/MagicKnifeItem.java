package com.sammy.malum.common.item.curiosities;

import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import team.lodestar.lodestone.registry.common.*;
import team.lodestar.lodestone.modules.toolkit.item.*;
import team.lodestar.wayward_attributes.core.registry.WaywardAttributeTypes;
import team.lodestar.wayward_attributes.core.registry.WaywardBaseItemAttributes;


public class MagicKnifeItem extends MalumKnifeItem {
    public MagicKnifeItem(Tier tier, LodestoneItemProperties properties, float attackDamage, float attackSpeed, float magicDamage) {
        super(tier, properties.attributes(b -> b.setValue(WaywardBaseItemAttributes.MAGIC_DAMAGE, magicDamage)), attackDamage, attackSpeed);
    }
}