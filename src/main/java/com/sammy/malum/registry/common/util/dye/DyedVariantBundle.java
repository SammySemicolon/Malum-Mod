package com.sammy.malum.registry.common.util.dye;

import com.google.common.collect.ImmutableMap;
import com.sammy.malum.common.creativetab.entry.group.GroupedEntry;
import com.sammy.malum.common.creativetab.entry.group.selector.GroupSelectionTracker;
import com.sammy.malum.registry.common.util.MalumRegistrySet;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import team.lodestar.lodestone.modules.toolkit.creative_tab.CreativeTabCategoryBuilder;

import java.util.List;
import java.util.function.*;

import static com.sammy.malum.registry.common.MalumContent.registerBlock;

public final class DyedVariantBundle<T extends ItemLike> extends MalumRegistrySet {

    private static final List<DyeColor> ORDERED = List.of(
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
    );
    private final ImmutableMap<DyeColor, T> variants;

    public DyedVariantBundle(String id, BiFunction<String, DyeColor, T> registry) {
        super(id.replace("%c_", ""));
        var builder = ImmutableMap.<DyeColor, T>builder();
        for (DyeColor color : DyeColor.values()) {
            String entryId = id.replace("%c", color.getName());
            T object = registry.apply(entryId, color);
            builder.put(color, object);
        }
        variants = builder.build();
    }

    public void addToCreativeTab(GroupSelectionTracker<DyeColor> tracker, CreativeTabCategoryBuilder builder) {
        builder.addEntry(GroupedEntry.groupVariant(tracker, this::getDefaultInstance));
    }

    public ImmutableMap<DyeColor, T> getVariants() {
        return variants;
    }

    public T getVariant(DyeColor color) {
        return variants.get(color);
    }

    public ItemStack getDefaultInstance(DyeColor color) {
        return getVariant(color).asItem().getDefaultInstance();
    }

    public void forEachVariant(BiConsumer<DyeColor, T> consumer) {
        for (DyeColor dyeColor : variants.keySet()) {
            consumer.accept(dyeColor, variants.get(dyeColor));
        }
    }
}