package com.sammy.malum.common.item.curiosities.curios.sets.esoteric;

import com.google.common.collect.Multimap;
import com.sammy.malum.MalumMod;
import com.sammy.malum.common.item.curiosities.curios.MalumCurioItem;
import com.sammy.malum.registry.common.MalumAttributeTypes;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

public class CurioArcaneSpoilRing extends MalumCurioItem {

    public CurioArcaneSpoilRing(Properties builder) {
        super(builder, MalumTrinketFamily.ORNATE);
    }

    @Override
    public void addAttributeModifiers(Multimap<Holder<Attribute>, AttributeModifier> map, SlotContext slotContext, ItemStack stack) {
        addAttributeModifier(map, MalumAttributeTypes.SPIRIT_SPOILS,
                new AttributeModifier(MalumMod.malumPath("arcane_spoil_ring"), 1f, AttributeModifier.Operation.ADD_VALUE));
    }
}