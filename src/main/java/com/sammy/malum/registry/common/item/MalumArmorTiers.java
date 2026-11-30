package com.sammy.malum.registry.common.item;

import com.sammy.malum.MalumMod;
import com.sammy.malum.registry.common.MalumContent;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.*;
import java.util.function.Supplier;

public class MalumArmorTiers {

    public static final Holder<ArmorMaterial> SOUL_HUNTER = create(MalumMod.malumPath("soul_hunter"), new int[]{2, 3, 4, 2}, SoundEvents.ARMOR_EQUIP_LEATHER)
            .setEnchantmentValue(16)
            .setRepairIngredient(Ingredient.of(MalumContent.Materials.SOULWOVEN_SILK))
            .register();

    public static final Holder<ArmorMaterial> SOULED_IRON = create(MalumMod.malumPath("souled_iron"), new int[]{2, 5, 6, 3}, SoundEvents.ARMOR_EQUIP_IRON)
            .setEnchantmentValue(16).setToughness(1)
            .setRepairIngredient(Ingredient.of(MalumContent.Materials.SOULED_IRON_INGOT))
            .register();

    public static final Holder<ArmorMaterial> SOUL_STAINED_STEEL = create(MalumMod.malumPath("soul_stained_steel"), new int[]{2, 6, 7, 4}, SoundEvents.ARMOR_EQUIP_IRON)
            .setEnchantmentValue(24).setToughness(2)
            .setRepairIngredient(Ingredient.of(MalumContent.Materials.SOUL_STAINED_STEEL_INGOT))
            .register();

    public static final Holder<ArmorMaterial> MALIGNANT_PEWTER = create(MalumMod.malumPath("malignant_pewter"), new int[]{3, 6, 8, 3}, SoundEvents.ARMOR_EQUIP_NETHERITE)
            .setEnchantmentValue(32).setToughness(2).setKnockbackResistance(0.1f)
            .setRepairIngredient(Ingredient.of(MalumContent.Materials.MALIGNANT_PEWTER_INGOT))
            .register();

    public static ArmorMaterialBuilder create(ResourceLocation id, int[] armorValues, Holder<SoundEvent> equipSound) {
        return new ArmorMaterialBuilder(id, armorValues, equipSound);
    }

    //TODO: Move to Lodestone
    public static class ArmorMaterialBuilder {

        private final ResourceLocation id;
        private final EnumMap<ArmorItem.Type, Integer> defense;
        private final Holder<SoundEvent> equipSound;
        private final List<ArmorMaterial.Layer> layers = new ArrayList<>();

        private Ingredient repairIngredient = Ingredient.EMPTY;

        private int enchantmentValue;
        private float toughness;
        private float knockbackResistance;

        public ArmorMaterialBuilder(ResourceLocation id, int[] armorValues, Holder<SoundEvent> equipSound) {
            this.id = id;
            this.defense = Util.make(new EnumMap<>(ArmorItem.Type.class), defense -> {
                defense.put(ArmorItem.Type.BOOTS, armorValues[0]);
                defense.put(ArmorItem.Type.LEGGINGS, armorValues[1]);
                defense.put(ArmorItem.Type.CHESTPLATE, armorValues[2]);
                defense.put(ArmorItem.Type.HELMET, armorValues[3]);
                defense.put(ArmorItem.Type.BODY, 0); //This literally is only used for animal armor. (There is no Malum animal armor)
            });
            this.equipSound = equipSound;
        }

        public ArmorMaterialBuilder addArmorLayer(ArmorMaterial.Layer layer) {
            layers.add(layer);
            return this;
        }

        public ArmorMaterialBuilder setRepairIngredient(Ingredient repairIngredient) {
            this.repairIngredient = repairIngredient;
            return this;
        }

        public ArmorMaterialBuilder setEnchantmentValue(int enchantmentValue) {
            this.enchantmentValue = enchantmentValue;
            return this;
        }

        public ArmorMaterialBuilder setToughness(float toughness) {
            this.toughness = toughness;
            return this;
        }

        public ArmorMaterialBuilder setKnockbackResistance(float knockbackResistance) {
            this.knockbackResistance = knockbackResistance;
            return this;
        }

        public Holder<ArmorMaterial> register() {
            var material = new ArmorMaterial(defense, enchantmentValue, equipSound, () -> repairIngredient, layers, toughness, knockbackResistance);
            return Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, id, material);
        }
    }
}