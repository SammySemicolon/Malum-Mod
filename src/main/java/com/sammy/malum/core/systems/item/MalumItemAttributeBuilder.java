package com.sammy.malum.core.systems.item;

import com.google.common.collect.ImmutableList;
import com.sammy.malum.registry.common.MalumAttributes;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import team.lodestar.wayward_attributes.core.registry.WaywardAttributeTypes;

import java.util.function.Consumer;

import static net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND;
import static net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE;
import static net.minecraft.world.item.Item.BASE_ATTACK_DAMAGE_ID;

public class MalumItemAttributeBuilder {

    private final ImmutableList.Builder<Entry> entries = ImmutableList.builder();

    private EquipmentSlotGroup group = MAINHAND;

    public static MalumItemAttributeBuilder create() {
        return new MalumItemAttributeBuilder();
    }

    public MalumItemAttributeBuilder act(Consumer<MalumItemAttributeBuilder> consumer) {
        consumer.accept(this);
        return this;
    }
    public MalumItemAttributeBuilder setEquipmentSlot(EquipmentSlotGroup group) {
        this.group = group;
        return this;
    }

    public MalumItemAttributeBuilder addBaseAttackDamage(float amount) {
        return add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, amount, ADD_VALUE), MAINHAND);
    }

    public MalumItemAttributeBuilder addBaseMagicDamage(float amount) {
        return add(WaywardAttributeTypes.MAGIC_DAMAGE, new AttributeModifier(WaywardAttributeTypes.BASE_MAGIC_DAMAGE, amount, ADD_VALUE), group);
    }

    public MalumItemAttributeBuilder addBaseSpellCapacity(float amount) {
        return add(MalumAttributes.WAND_SPELL_CAPACITY, new AttributeModifier(MalumAttributes.BASE_CHARGE_CAPACITY, amount, ADD_VALUE), group);
    }

    public MalumItemAttributeBuilder addBaseSpellRecoveryRate(float amount) {
        return add(MalumAttributes.WAND_SPELL_RECOVERY_RATE, new AttributeModifier(MalumAttributes.BASE_WAND_SPELL_RECOVERY_RATE, amount, ADD_VALUE), group);
    }

    public MalumItemAttributeBuilder add(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
        this.entries.add(new Entry(attribute, modifier, slot));
        return this;
    }

    public ItemAttributeModifiers build() {
        return new ItemAttributeModifiers(this.entries.build(), true);
    }
}