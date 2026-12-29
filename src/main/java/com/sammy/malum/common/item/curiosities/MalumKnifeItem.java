package com.sammy.malum.common.item.curiosities;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import team.lodestar.lodestone.modules.toolkit.attribute.BaseItemAttributeRegistry;
import team.lodestar.lodestone.modules.toolkit.item.*;

import vectorwing.farmersdelight.common.item.KnifeItem;

import static team.lodestar.lodestone.modules.toolkit.attribute.BaseItemAttributeRegistry.*;

public class MalumKnifeItem extends KnifeItem {

    public MalumKnifeItem(Tier tier, LodestoneItemProperties properties, float attackDamage, float attackSpeed) {
        super(tier, properties.attributes(b -> b.setValue(ATTACK_DAMAGE, attackDamage).setValue(ATTACK_SPEED, attackSpeed)));
    }
}