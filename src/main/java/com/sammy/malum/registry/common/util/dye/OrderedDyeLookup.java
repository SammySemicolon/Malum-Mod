package com.sammy.malum.registry.common.util.dye;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;

public class OrderedDyeLookup {

    public static OrderedDyeLookup INSTANCE;

    private final List<DyeColor> ordered;

    public OrderedDyeLookup(List<DyeColor> ordered) {
        this.ordered = ordered;
    }

    public List<DyeColor> getDyes() {
        return ordered;
    }

    public static void bakeDyeOrder() {
        //TODO: Dye Depot Compat
        INSTANCE = new OrderedDyeLookup(List.of(
                DyeColor.WHITE,
                DyeColor.LIGHT_GRAY,
                DyeColor.GRAY,
                DyeColor.BLACK,
                DyeColor.BROWN,
                DyeColor.RED,
                DyeColor.ORANGE,
                DyeColor.YELLOW,
                DyeColor.LIME,
                DyeColor.GREEN,
                DyeColor.CYAN,
                DyeColor.LIGHT_BLUE,
                DyeColor.BLUE,
                DyeColor.PURPLE,
                DyeColor.MAGENTA,
                DyeColor.PINK
        ));
    }
}
