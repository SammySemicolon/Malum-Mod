package com.sammy.malum.common.geas.pact.arcane;

import com.google.common.collect.*;
import com.sammy.malum.core.helpers.*;
import com.sammy.malum.core.systems.geas.*;
import com.sammy.malum.registry.common.*;
import com.sammy.malum.registry.common.magic.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.event.entity.living.*;
import team.lodestar.wayward_attributes.WaywardTags;

import java.util.function.*;

public class ReciprocationGeas extends GeasEffect {

    public ReciprocationGeas() {
        super(MalumGeasEffectTypes.PACT_OF_RECIPROCATION.get());
    }

    @Override
    public void outgoingDamageEvent(LivingDamageEvent.Pre event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (attacker instanceof ServerPlayer player) {
            if (event.getSource().is(WaywardTags.DamageTypeTags.IS_MAGIC)) {
                var data = player.getData(MalumAttachmentTypes.SOUL_WARD);
                double attackSpeed = Math.max(attacker.getAttributeValue(Attributes.ATTACK_SPEED), 0.01f);
                data.recoverSoulWard(player, 0.25f / attackSpeed);
            }
        }
    }

    @Override
    public void addTooltipComponents(LivingEntity entity, Consumer<Component> tooltipAcceptor, TooltipFlag tooltipFlag) {
        tooltipAcceptor.accept(TooltipComponentHelper.positiveGeasEffect("soul_ward_on_hit"));
        super.addTooltipComponents(entity, tooltipAcceptor, tooltipFlag);
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> createAttributeModifiers(LivingEntity entity, Multimap<Holder<Attribute>, AttributeModifier> modifiers) {
        addAttributeModifier(modifiers, MalumAttributeTypes.SOUL_WARD_CAPACITY, 12, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(modifiers, MalumAttributeTypes.SOUL_WARD_RECOVERY_GAIN, 1f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(modifiers, MalumAttributeTypes.SOUL_WARD_RECOVERY_RATE, -1f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        return modifiers;
    }
}
