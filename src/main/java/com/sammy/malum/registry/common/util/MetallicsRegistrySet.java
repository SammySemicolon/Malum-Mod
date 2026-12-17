package com.sammy.malum.registry.common.util;

import com.mojang.datafixers.util.Pair;
import com.sammy.malum.MalumMod;
import com.sammy.malum.common.data.component.soulstone.StoredInSoulstoneMetal;
import com.sammy.malum.common.item.metallics.FracturedMetalImpetusItem;
import com.sammy.malum.common.item.metallics.MetalImpetusItem;
import com.sammy.malum.common.item.metallics.MetalNodeItem;
import com.sammy.malum.core.systems.recipe.outputs.MalumSizedChanceResult;
import com.sammy.malum.datagen.block.MalumBlockStateDatagen;
import com.sammy.malum.datagen.block.MalumBlockStateSmithTypes;
import com.sammy.malum.datagen.item.MalumItemModelSmithTypes;
import com.sammy.malum.datagen.recipe.RecipeDatagenCommons;
import com.sammy.malum.datagen.recipe.builder.OreDerealizationRecipeBuilder;
import com.sammy.malum.datagen.recipe.builder.SpiritFocusingRecipeBuilder;
import com.sammy.malum.datagen.recipe.builder.SpiritInfusionRecipeBuilder;
import com.sammy.malum.datagen.recipe.builder.SpiritRepairRecipeBuilder;
import com.sammy.malum.datagen.recipe.builder.furnace.ConjunctureCrystallariumRecipeBuilder;
import com.sammy.malum.registry.common.MalumContent;
import com.sammy.malum.registry.common.block.properties.MalumOreBlockProperties;
import com.sammy.malum.registry.common.block.properties.MalumStorageBlockProperties;
import com.sammy.malum.registry.common.item.MalumItemProperties;
import com.sammy.malum.registry.common.sound.MalumBlockSoundType;
import net.minecraft.advancements.Criterion;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.conditions.TagEmptyCondition;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.registries.DeferredItem;
import team.lodestar.lodestone.modules.datagen.smith.blockstate.BlockStateSystemData;
import team.lodestar.lodestone.modules.datagen.smith.itemmodel.data.ItemModelSystemData;
import team.lodestar.lodestone.modules.toolkit.block.BlockBlockItemHolder;
import team.lodestar.lodestone.modules.toolkit.block.LodestoneBlockProperties;
import team.lodestar.lodestone.modules.toolkit.block.LodestoneDirectionalBlock;
import team.lodestar.lodestone.modules.toolkit.creative_tab.CreativeTabCategoryBuilder;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import static com.sammy.malum.registry.common.MalumContent.AlchemyAndMetallics.ALCHEMICAL_IMPETUS;
import static com.sammy.malum.registry.common.MalumContent.Materials.CTHONIC_GOLD;
import static com.sammy.malum.registry.common.MalumContent.Materials.CTHONIC_GOLD_FRAGMENT;
import static com.sammy.malum.registry.common.MalumTags.Blocks.PREFERRED_SOULSTONE_BUD_SURFACE;
import static com.sammy.malum.registry.common.magic.MalumSpiritTypes.*;
import static net.minecraft.tags.BlockTags.BEACON_BASE_BLOCKS;
import static net.minecraft.world.item.crafting.Ingredient.of;

public class MetallicsRegistrySet extends MalumRegistrySet {

    public static List<MetallicsRegistrySet> getMalumSets() {
        return List.of(MalumContent.AlchemyAndMetallics.IRON_METALLICS,
                MalumContent.AlchemyAndMetallics.COPPER_METALLICS,
                MalumContent.AlchemyAndMetallics.GOLD_METALLICS,
                MalumContent.AlchemyAndMetallics.ZINC_METALLICS,
                MalumContent.AlchemyAndMetallics.LEAD_METALLICS,
                MalumContent.AlchemyAndMetallics.SILVER_METALLICS,
                MalumContent.AlchemyAndMetallics.ALUMINIUM_METALLICS,
                MalumContent.AlchemyAndMetallics.NICKEL_METALLICS);
    }

    protected final TagKey<Block> oreTag;
    protected final TagKey<Block> deepslateOreTag;

    protected final TagKey<Item> rawOreTag;
    protected final TagKey<Item> ingotTag;
    protected final TagKey<Item> nuggetTag;

    protected final DeferredItem<Item> impetus;
    protected final DeferredItem<Item> fracturedImpetus;
    protected final DeferredItem<Item> node;

    protected final DeferredItem<Item> derealizedMetal;
    protected final DeferredItem<Item> harmonizedMetal;

    protected final MalumBlockSoundType oreSound;
    protected final MalumBlockSoundType deepslateOreSound;

    protected final MalumBlockSoundType derealizedBlockSound;
    protected final MalumBlockSoundType harmonizedBlockSound;

    protected final BlockBlockItemHolder<Block, BlockItem> ore;
    protected final BlockBlockItemHolder<Block, BlockItem> deepslateOre;
    protected final BlockBlockItemHolder<Block, BlockItem> derealizedStorageBlock;
    protected final BlockBlockItemHolder<Block, BlockItem> harmonizedStorageBlock;


    public MetallicsRegistrySet(String id) {
        super(id);

        oreTag = createOreTag(false);
        deepslateOreTag = createOreTag(true);
        rawOreTag = createRawOreTag();
        ingotTag = createIngotTag();
        nuggetTag = createNuggetTag();

        var impetusName = id + "_impetus";
        var fracturedImpetusName = "fractured_" + impetusName;
        var nodeName = id + "_node";

        var derealized = "derealized_" + id;
        var harmonized = "harmonized_" + id;

        var oreName = derealized + "_ore";
        var deepslateOreName = "deepslate_" + oreName;
        var derealizedBlockName = "block_of_" + derealized;
        var harmonizedBlockName = "block_of_" + harmonized;

        impetus = MalumContent.register(impetusName, MalumItemProperties::IMPETUS, MetalImpetusItem::new);
        fracturedImpetus = MalumContent.register(fracturedImpetusName, MalumItemProperties::IMPETUS, FracturedMetalImpetusItem::new);
        node = MalumContent.register(nodeName, MalumItemProperties::IMPETUS, MetalNodeItem::new);

        derealizedMetal = MalumContent.register(derealized, MalumItemProperties::DEFAULT, Item::new);
        harmonizedMetal = MalumContent.register(harmonized, MalumItemProperties::DEFAULT, Item::new);

        oreSound = new MalumBlockSoundType(oreName);
        deepslateOreSound = new MalumBlockSoundType(deepslateOreName);
        derealizedBlockSound = new MalumBlockSoundType(derealizedBlockName);
        harmonizedBlockSound = new MalumBlockSoundType(harmonizedBlockName);

        ore = registerBlock(oreName, () -> new DropExperienceBlock(UniformInt.of(2, 4), makeOreProperties(false)));
        deepslateOre = registerBlock(deepslateOreName, () -> new DropExperienceBlock(UniformInt.of(3, 6), makeOreProperties(true)));
        derealizedStorageBlock = registerBlock(derealizedBlockName, () -> new LodestoneDirectionalBlock(makeStorageBlockProperties(false)));
        harmonizedStorageBlock = registerBlock(harmonizedBlockName, () -> new LodestoneDirectionalBlock(makeStorageBlockProperties(true)));
    }

    public String getId() {
        return id;
    }

    public void addToCreativeTab(CreativeTabCategoryBuilder builder) {
        builder.addItems(ore, deepslateOre, derealizedStorageBlock, harmonizedStorageBlock, derealizedMetal, harmonizedMetal, fracturedImpetus, impetus, node);
    }

    public LodestoneBlockProperties makeOreProperties(boolean isDeepslate) {
        return MalumOreBlockProperties.ORE_PROPERTIES(isDeepslate)
                .mapColor(MapColor.TERRACOTTA_GRAY)
                .addTag(Tags.Blocks.ORE_RATES_SINGULAR)
                .strength(isDeepslate ? 5.0f : 3.0F, 2.0F)
                .sound(isDeepslate ? deepslateOreSound : oreSound);
    }

    public LodestoneBlockProperties makeStorageBlockProperties(boolean isHarmonized) {
        return MalumStorageBlockProperties.GENERIC_STORAGE_BLOCK(isHarmonized ? harmonizedBlockSound : derealizedBlockSound, DyeColor.GRAY)
                .addTag(BEACON_BASE_BLOCKS)
                .needsPickaxe()
                .requiresCorrectToolForDrops()
                .strength(5.0F, 3.0F);
    }

    public BlockBlockItemHolder<Block, BlockItem> registerBlock(String name, Supplier<Block> block) {
        return MalumContent.registerBlock(name, block);
    }

    protected TagKey<Block> createOreTag(boolean isDeepslate) {
        var path = (isDeepslate ? "ores/deepslate/" : "ores/");
        return BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", path + id));
    }

    protected TagKey<Item> createRawOreTag() {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/" + id));
    }

    protected TagKey<Item> createIngotTag() {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/" + id));
    }

    protected TagKey<Item> createNuggetTag() {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "nuggets/" + id));
    }

    public TagKey<Block> getOreTag() {
        return oreTag;
    }

    public TagKey<Item> getNuggetTag() {
        return nuggetTag;
    }

    public TagKey<Item> getIngotTag() {
        return ingotTag;
    }

    public DeferredItem<Item> getImpetus() {
        return impetus;
    }

    public DeferredItem<Item> getFracturedImpetus() {
        return fracturedImpetus;
    }

    public DeferredItem<Item> getNode() {
        return node;
    }

    public DeferredItem<Item> getDerealizedMetal() {
        return derealizedMetal;
    }

    public DeferredItem<Item> getHarmonizedMetal() {
        return harmonizedMetal;
    }

    public MalumBlockSoundType getOreSound() {
        return oreSound;
    }

    public MalumBlockSoundType getDeepslateOreSound() {
        return deepslateOreSound;
    }

    public MalumBlockSoundType getDerealizedBlockSound() {
        return derealizedBlockSound;
    }

    public MalumBlockSoundType getHarmonizedBlockSound() {
        return harmonizedBlockSound;
    }

    public BlockBlockItemHolder<Block, BlockItem> getOre() {
        return ore;
    }

    public BlockBlockItemHolder<Block, BlockItem> getDeepslateOre() {
        return deepslateOre;
    }

    public BlockBlockItemHolder<Block, BlockItem> getDerealizedStorageBlock() {
        return derealizedStorageBlock;
    }

    public BlockBlockItemHolder<Block, BlockItem> getHarmonizedStorageBlock() {
        return harmonizedStorageBlock;
    }

    public void addBlockStates(MalumBlockStateDatagen datagen, BlockStateSystemData<MalumBlockStateDatagen> data) {
        datagen.setTexturePath("storage_blocks/metallics");
        MalumBlockStateSmithTypes.METALLIC_STORAGE_BLOCK.act(data, derealizedStorageBlock);
        MalumBlockStateSmithTypes.METALLIC_STORAGE_BLOCK.act(data, harmonizedStorageBlock);
    }

    public void addItemModels(ItemModelSystemData data) {
        MalumItemModelSmithTypes.IMPETUS_ITEM.act(data, impetus);
        MalumItemModelSmithTypes.IMPETUS_ITEM.act(data, fracturedImpetus);
        MalumItemModelSmithTypes.IMPETUS_ITEM.act(data, node);
        MalumItemModelSmithTypes.GENERATED_ITEM.act(data, derealizedMetal);
        MalumItemModelSmithTypes.GENERATED_ITEM.act(data, harmonizedMetal);
    }

    public void addTags(Function<TagKey<Block>, IntrinsicHolderTagsProvider.IntrinsicTagAppender<Block>> tag) {
        tag.apply(PREFERRED_SOULSTONE_BUD_SURFACE).add(ore.get(), deepslateOre.get());
        tag.apply(PREFERRED_SOULSTONE_BUD_SURFACE).addOptionalTag(oreTag);
    }

    public void addRecipes(RecipeOutput output) {
        Pair<String, Criterion<?>> hasNode = Pair.of("has_node", RecipeDatagenCommons.has(node));
        Pair<String, Criterion<?>> hasDerealizedMetal = Pair.of("has_derealized_metal", RecipeDatagenCommons.has(derealizedMetal));
        Pair<String, Criterion<?>> hasHarmonizedMetal = Pair.of("has_harmonized_metal", RecipeDatagenCommons.has(harmonizedMetal));

        var condition = output.withConditions(
                new NotCondition(new TagEmptyCondition(nuggetTag.location())),
                new NotCondition(new TagEmptyCondition(ingotTag.location())));

        //Impetus
        Item impetus = getImpetus().get();
        new SpiritInfusionRecipeBuilder(ALCHEMICAL_IMPETUS, impetus, 1)
                .addSpirit(EARTHEN_SPIRIT, 16)
                .addSpirit(INFERNAL_SPIRIT, 8)
                .addSpirit(AQUEOUS_SPIRIT, 8)
                .addExtraItem(SizedIngredient.of(Tags.Items.GUNPOWDERS, 6))
                .addExtraItem(SizedIngredient.of(CTHONIC_GOLD, 1))
                .addExtraItem(SizedIngredient.of(ingotTag, 6))
                .save(condition);

        //Impetus Repair
        new SpiritRepairRecipeBuilder(SizedIngredient.of(CTHONIC_GOLD_FRAGMENT, 2), 1f)
                .withValidItem(getFracturedImpetus().value())
                .addSpirit(AQUEOUS_SPIRIT, 8)
                .addSpirit(INFERNAL_SPIRIT, 8)
                .unlockedBy("has_impetus", RecipeDatagenCommons.has(impetus))
                .save(condition, MalumMod.malumPath(id + "_impetus_repair"));

        //Node Focusing
        new SpiritFocusingRecipeBuilder(900, 2, of(impetus), node, 3)
                .addSpirit(EARTHEN_SPIRIT, 2)
                .addSpirit(INFERNAL_SPIRIT, 2)
                .save(condition, MalumMod.malumPath(id + "_node_focusing"));

        //Node -> 6x Nugget
        RecipeDatagenCommons.smeltAndBlast(condition, MalumMod.malumPath(id + "_node"), of(node), RecipeCategory.MISC, hasNode, of(nuggetTag), 6, 0.5f);

        //Derealized Metal -> 6x Nugget
        RecipeDatagenCommons.smeltAndBlast(condition, MalumMod.malumPath(id + "derealized_metal"), of(derealizedMetal), RecipeCategory.MISC, hasDerealizedMetal, of(nuggetTag), 6, 0.5f);

        //Harmonized Metal -> 3x Node
        RecipeDatagenCommons.smeltAndBlast(condition, MalumMod.malumPath(id + "harmonized_metal"), of(harmonizedMetal), RecipeCategory.MISC, hasHarmonizedMetal, node, 3, 2f);

        //Metal Blocks
        RecipeDatagenCommons.blockIngotExchange(output, derealizedMetal, derealizedStorageBlock);
        RecipeDatagenCommons.blockIngotExchange(output, harmonizedMetal, harmonizedStorageBlock);

        var metalData = new StoredInSoulstoneMetal(id, nuggetTag);
        OreDerealizationRecipeBuilder.derealization(new TagMatchTest(oreTag), ore.getDefaultState())
                .setMetalData(metalData)
                .save(output);
        OreDerealizationRecipeBuilder.derealization(new TagMatchTest(deepslateOreTag), deepslateOre.getDefaultState())
                .setMetalData(metalData)
                .save(output);

        ConjunctureCrystallariumRecipeBuilder.crystallization(of(rawOreTag), new MalumSizedChanceResult(derealizedMetal.get()), 600)
                .setMetalData(metalData)
                .growDefaultCrystal()
                .save(output);
    }
}
