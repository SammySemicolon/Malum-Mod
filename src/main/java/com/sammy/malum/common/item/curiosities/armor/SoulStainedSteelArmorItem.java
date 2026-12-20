package com.sammy.malum.common.item.curiosities.armor;

import com.sammy.malum.*;
import com.sammy.malum.registry.common.MalumAttributeTypes;
import net.minecraft.resources.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;

import java.util.*;

import static com.sammy.malum.registry.common.item.MalumArmorTiers.SOUL_STAINED_STEEL;

public class SoulStainedSteelArmorItem extends MalumArmorItem {
    public SoulStainedSteelArmorItem(ArmorItem.Type slot, Properties builder) {
        super(SOUL_STAINED_STEEL, slot, 24, builder);
    }

    @Override
    public List<ItemAttributeModifiers.Entry> createExtraAttributes() {
        var group = EquipmentSlotGroup.bySlot(getEquipmentSlot());
        var resourcelocation = MalumMod.malumPath("soul_stained_steel_armor." + type.getName());
        return List.of(
                new ItemAttributeModifiers.Entry(
                        MalumAttributeTypes.SOUL_WARD_CAPACITY,
                        new AttributeModifier(resourcelocation, 3f, AttributeModifier.Operation.ADD_VALUE),
                        group),

                new ItemAttributeModifiers.Entry(
                        MalumAttributeTypes.SOUL_WARD_RECOVERY_RATE,
                        new AttributeModifier(resourcelocation, 0.15f, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                        group)
        );
    }

    @Override
    public ResourceLocation getArmorTexture() {
        return MalumMod.malumPath("textures/models/armor/soul_stained_steel.png");
    }
}