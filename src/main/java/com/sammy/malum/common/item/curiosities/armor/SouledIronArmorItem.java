package com.sammy.malum.common.item.curiosities.armor;

import com.sammy.malum.MalumMod;
import com.sammy.malum.registry.common.MalumAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import team.lodestar.wayward_attributes.core.registry.WaywardAttributeTypes;

import java.util.List;

import static com.sammy.malum.registry.common.item.MalumArmorTiers.SOULED_IRON;
import static com.sammy.malum.registry.common.item.MalumArmorTiers.SOUL_STAINED_STEEL;

public class SouledIronArmorItem extends MalumArmorItem {
    public SouledIronArmorItem(Type slot, Properties builder) {
        super(SOULED_IRON, slot, 20, builder);
    }

    @Override
    public List<ItemAttributeModifiers.Entry> createExtraAttributes() {
        var group = EquipmentSlotGroup.bySlot(getEquipmentSlot());
        var id = MalumMod.malumPath("souled_iron_armor." + type.getName());
        return List.of(
                new ItemAttributeModifiers.Entry(
                        WaywardAttributeTypes.MAGIC_RESISTANCE,
                        new AttributeModifier(id, 0.1, AttributeModifier.Operation.ADD_VALUE),
                        group)
        );
    }

    @Override
    public ResourceLocation getArmorTexture() {
        return MalumMod.malumPath("textures/models/armor/souled_iron.png");
    }
}