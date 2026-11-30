package com.sammy.malum.compat.farmersdelight;

import com.sammy.malum.common.item.curiosities.MagicKnifeItem;
import com.sammy.malum.registry.common.MalumContent;
import com.sammy.malum.registry.common.item.MalumItemTiers;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import team.lodestar.lodestone.modules.toolkit.item.*;

import vectorwing.farmersdelight.common.utility.TextUtils;

public class FarmersDelightCompat {
    public static boolean LOADED;

    public static void init() {
        LOADED = ModList.get().isLoaded("farmersdelight");
    }


    public static Item createSouledIronKnife(LodestoneItemProperties properties) {
        if (LOADED) {
            return LoadedOnly.createSouledIronKnife(properties);
        }
        return new Item(properties);
    }
    public static Item createSoulStainedSteelKnife(LodestoneItemProperties properties) {
        if (LOADED) {
            return LoadedOnly.createSoulStainedSteelKnife(properties);
        }
        return new Item(properties);
    }

    public static class LoadedOnly {

        public static Item createSouledIronKnife(LodestoneItemProperties properties) {
            return new MagicKnifeItem(MalumItemTiers.SOULED_IRON, 1, 2, 2, properties);
        }
        public static Item createSoulStainedSteelKnife(LodestoneItemProperties properties) {
            return new MagicKnifeItem(MalumItemTiers.SOUL_STAINED_STEEL, 2, 2, 2, properties);
        }
    }

    public static class AndJeiLoadedOnly {

        public static void addInfo(IRecipeRegistration registration) {
            registration.addIngredientInfo(new ItemStack(MalumContent.Gear.SOUL_STAINED_STEEL_KNIFE.get()), VanillaTypes.ITEM_STACK, TextUtils.getTranslation("jei.info.knife"));
        }
    }
}
