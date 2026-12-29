package com.sammy.malum.registry.common;

import team.lodestar.lodestone.modules.toolkit.attribute.BaseItemAttribute;
import team.lodestar.lodestone.modules.toolkit.attribute.BaseItemAttributeRegistry;

import static team.lodestar.wayward_attributes.WaywardAttributes.path;

public class MalumBaseItemAttributes {

    public static final BaseItemAttribute WAND_SPELL_CAPACITY = BaseItemAttributeRegistry.register(MalumAttributeTypes.WAND_SPELL_CAPACITY, path("base_wand_spell_capacity"), 0);
    public static final BaseItemAttribute WAND_SPELL_RECOVERY_RATE = BaseItemAttributeRegistry.register(MalumAttributeTypes.WAND_SPELL_RECOVERY_RATE, path("base_wand_spell_recovery_rate"), 0);
    public static final BaseItemAttribute WAND_CHARGE_TIME = BaseItemAttributeRegistry.register(MalumAttributeTypes.WAND_CHARGE_TIME, path("base_wand_charge_time"), 0);

    public static void init() {

    }
}
