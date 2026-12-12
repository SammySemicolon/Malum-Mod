package com.sammy.malum.common.item.curiosities.weapons.scythe;

import com.sammy.malum.common.item.spirit.ISpiritAffiliatedItem;
import com.sammy.malum.core.systems.spirit.SpiritLike;
import com.sammy.malum.registry.common.magic.MalumSpiritTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import team.lodestar.lodestone.modules.toolkit.item.LodestoneItemProperties;

import static com.sammy.malum.registry.common.item.MalumItemTiers.SOUL_STAINED_STEEL;

public class SoulStainedSteelScytheItem extends MagicScytheItem implements ISpiritAffiliatedItem {
    public SoulStainedSteelScytheItem(float attackDamage, float attackSpeed, float magicDamage, float sweepingDamage, float sweepingRadius, LodestoneItemProperties properties) {
        super(SOUL_STAINED_STEEL, attackDamage, attackSpeed, magicDamage, sweepingDamage, sweepingRadius, properties);
    }

    @Override
    public SpiritLike getDefiningSpiritType(ItemStack stack) {
        return MalumSpiritTypes.WICKED_SPIRIT;
    }
}
