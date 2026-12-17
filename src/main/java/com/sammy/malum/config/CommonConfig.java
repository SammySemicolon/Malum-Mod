package com.sammy.malum.config;

import net.neoforged.fml.config.ModConfig;
import team.lodestar.lodestone.modules.core.config.ConfigValueHolder;
import team.lodestar.lodestone.modules.core.config.LodestoneConfig;
import team.lodestar.lodestone.modules.core.config.LodestoneConfigHolder;

public class CommonConfig extends LodestoneConfig {

    public static final LodestoneConfigHolder<CommonConfig> HOLDER = new LodestoneConfigHolder<>(ModConfig.Type.COMMON, CommonConfig::new);
    public static final CommonConfig CONFIG = HOLDER.getConfig();

    public ConfigValueHolder<Double> magicDamageArmorPiercing = create("tweaks.magic_damage", (builder ->
            builder.comment("In Vanilla, magic armor ignores all armor and armor toughness.",
                            "This property of magic armor very quickly becomes way too strong in Malum, and thus we adjust it.",
                            "This config value defines the multiplier to armor when calculating the amount of damage taken by magic damage",
                            "If set to 1, magic damage will completely ignore armor. If set to 0, armor will be fully effective.")
                    .defineInRange("magic_damage_armor_pierce", 0.5, 0, 1)));

    public ConfigValueHolder<Boolean> hideRecipes = create("progression", (builder ->
            builder.comment("If set to true, malum will hide some of it's content related to a certain feature. This is the intended way to play the mod.")
                    .define("hide_recipes", true)));

    public ConfigValueHolder<Boolean> AWARD_CODEX_ON_KILL = create("progression", (builder ->
            builder.comment("If set to true, one of the first undead enemies a player slays will drop the encyclopedia arcana.")
                    .define("enable_codex_drop", true)));

    public ConfigValueHolder<Boolean> spiritItems = create("spirit", (builder ->
            builder.comment("If set to true, any spirits dropped will simply take the form of an item.")
                    .define("no_fancy_spirits", false)));

    public ConfigValueHolder<Boolean> SOULLESS_SPAWNERS = create("spirit", (builder ->
            builder.comment("If set to true, mob spawners will create soulless mobs instead.")
                    .define("lame_spawners", false)));

    public ConfigValueHolder<Boolean> USE_DEFAULT_SPIRIT_VALUES = create("spirit", (builder ->
            builder.comment("Whether entities without spirit jsons will use the default spirit data for their category.")
                    .define("default_spirit_values", true)));

    public ConfigValueHolder<Integer> soulWardRecoveryInterval = create("soul_ward", (builder ->
            builder.comment("Base time in ticks it takes for one point of soul ward to recover.")
                    .define("soul_ward_recovery_interval", 100)));

    public ConfigValueHolder<Double> soulWardPhysicalAbsorption = create("soul_ward", (builder ->
            builder.comment("The absorption ratio of physical damage types by soul ward.")
                    .defineInRange("soul_ward_physical_absorption", 0.4, 0, 1)));

    public ConfigValueHolder<Double> soulWardMagicAbsorption = create("soul_ward", (builder ->
            builder.comment("The absorption ratio of magic damage types by soul ward.")
                    .defineInRange("soul_ward_magic_absorption", 1.0, 0, 1)));

    public ConfigValueHolder<Integer> wandChargeRecoveryInterval = create("wand_charge", (builder ->
            builder.comment("Base time in ticks it takes for one point of wand charge to recover.")
                    .define("wand_charge_recovery_interval", 80)));

    public ConfigValueHolder<Integer> malignantAegisRate = create("malignant_aegis", (builder ->
            builder.comment("Base time in ticks it takes for one point of malignant aegis to recover.")
                    .define("malignant_aegis_recovery_rate", 200)));

    public ConfigValueHolder<Integer> staffChargeRate = create("staff_charge", (builder ->
            builder.comment("Base time in ticks it takes for one segment of a staff charge to recover.")
                    .define("staffChargeRate", 100)));
}
