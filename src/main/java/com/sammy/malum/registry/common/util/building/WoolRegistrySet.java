package com.sammy.malum.registry.common.util.building;

import com.google.common.base.*;
import com.sammy.malum.common.block.building.banner.alchemized.AlchemizedBannerBlock;
import com.sammy.malum.datagen.block.MalumBlockStateDatagen;
import com.sammy.malum.datagen.block.MalumBlockStateSmithTypes;
import com.sammy.malum.registry.common.MalumContent;
import com.sammy.malum.registry.common.block.properties.MalumBlockProperties;
import com.sammy.malum.registry.common.util.DyedVariantBundle;
import com.sammy.malum.registry.common.util.MalumRegistrySet;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.material.*;
import team.lodestar.lodestone.modules.datagen.BlockStateSmithTypes;
import team.lodestar.lodestone.modules.datagen.DatagenSystemCommons;
import team.lodestar.lodestone.modules.datagen.smith.blockstate.BlockStateSystemData;
import team.lodestar.lodestone.modules.toolkit.block.*;
import team.lodestar.lodestone.modules.toolkit.creative_tab.CreativeTabCategoryBuilder;

import java.util.List;

public class WoolRegistrySet extends MalumRegistrySet {

    public static List<WoolRegistrySet> getMalumSets() {
        return List.of(MalumContent.BuildingBlocks.ALCHEMIZED_WOOL);
    }

    private final DyedVariantBundle<BlockBlockItemHolder<Block, BlockItem>> block;
    private final DyedVariantBundle<BlockBlockItemHolder<Block, BlockItem>> carpet;

    private final DyedVariantBundle<BlockBlockItemHolder<Block, BlockItem>> banner;

    public WoolRegistrySet(String id) {
        super(id);
        Function<DyeColor, LodestoneBlockProperties> woolProperties = MalumBlockProperties::ALCHEMIZED_WOOL;
        block = new DyedVariantBundle<>(name("%c_%s_wool"), (s, c) -> MalumContent.registerBlock(s, () -> new LodestoneDirectionalBlock(woolProperties.apply(c))));
        carpet = new DyedVariantBundle<>(name("%c_%s_wool_carpet"), (s, c) -> MalumContent.registerBlock(s, () -> new WoolCarpetBlock(c, woolProperties.apply(c))));
        banner = new DyedVariantBundle<>(name("%c_%s_banner"), (s, c) -> MalumContent.registerBlock(s, () -> new AlchemizedBannerBlock(c, woolProperties.apply(c))));
    }

    public DyedVariantBundle<BlockBlockItemHolder<Block, BlockItem>> getBlock() {
        return block;
    }

    public DyedVariantBundle<BlockBlockItemHolder<Block, BlockItem>> getCarpet() {
        return carpet;
    }

    public DyedVariantBundle<BlockBlockItemHolder<Block, BlockItem>> getBanner() {
        return banner;
    }

    public static void addWools(CreativeTabCategoryBuilder builder) {
        for (WoolRegistrySet set : getMalumSets()) {
            set.addToCreativeTab(builder);
        }
    }

    public void addToCreativeTab(CreativeTabCategoryBuilder builder) {
        builder.nextLine();
        block.addToCreativeTab(builder::addItems);
        builder.nextLine();
        carpet.addToCreativeTab(builder::addItems);
        builder.nextLine();
        banner.addToCreativeTab(builder::addItems);
    }

    public void addBlockStates(MalumBlockStateDatagen datagen, BlockStateSystemData<MalumBlockStateDatagen> data) {
        datagen.setTexturePath("building/wool");
        block.forEachVariant((c, b) -> BlockStateSmithTypes.DIRECTIONAL_BLOCK.act(data, b));
        carpet.forEachVariant((c, b) -> BlockStateSmithTypes.CARPET_BLOCK.act(data, b));
        banner.forEachVariant((c, b) -> MalumBlockStateSmithTypes.BANNER.act(data, b));
        DatagenSystemCommons.BLOCK_TEXTURE.clearFolder();
    }
}