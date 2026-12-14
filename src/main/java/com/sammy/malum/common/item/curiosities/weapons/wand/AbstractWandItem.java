package com.sammy.malum.common.item.curiosities.weapons.wand;

import com.sammy.malum.core.handlers.GeasEffectHandler;
import com.sammy.malum.core.systems.item.MalumItemAttributeBuilder;
import com.sammy.malum.registry.common.MalumAttachmentTypes;
import com.sammy.malum.registry.common.MalumAttributes;
import com.sammy.malum.registry.common.magic.MalumGeasEffectTypes;
import com.sammy.malum.registry.common.sound.MalumGearSoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.lodestone.modules.toolkit.item.LodestoneCombatItem;
import team.lodestar.lodestone.modules.toolkit.item.LodestoneItemProperties;
import team.lodestar.lodestone.modules.toolkit.sound.SoundPlayer;

import java.util.function.Consumer;

public abstract class AbstractWandItem extends LodestoneCombatItem {

    public AbstractWandItem(Tier tier, float attackDamage, float attackSpeed, LodestoneItemProperties properties, Consumer<MalumItemAttributeBuilder> consumer) {
        super(tier, attackDamage, attackSpeed, properties.mergeAttributes(MalumItemAttributeBuilder.create().act(consumer).build()));
    }

    public abstract void castSpell(Level level, Player player, ItemStack wand, InteractionHand hand);

    public abstract void spawnSpellParticles(Level level, Player player, ItemStack wand, InteractionHand hand, Vec3 particlePos, double chargeDelta);

    public boolean canCastSpell(LivingEntity entity) {
        if (entity instanceof Player player && player.isCreative()) {
            return true;
        }
        var data = entity.getData(MalumAttachmentTypes.WAND_CHARGE);
        return !data.isDepleted();
    }

    public WandBehavior getWandBehavior(ItemStack stack) {
        return WandBehavior.INSTANT_CAST;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var wand = player.getItemInHand(hand);
        var attributes = player.getAttributes();
        if (canCastSpell(player)) {
            double duration = attributes.getValue(MalumAttributes.WAND_CHARGE_TIME) * 20;
            if (duration <= 0) {
                castSpell(level, player, wand, hand);
                return InteractionResultHolder.success(wand);
            }
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(wand);
        }
        return InteractionResultHolder.pass(wand);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack wand, int remainingUseDuration) {
        if (!(entity instanceof Player player)) {
            return;
        }
        int useDuration = getUseDuration(wand, entity);
        var attributes = entity.getAttributes();
        double duration = attributes.getValue(MalumAttributes.WAND_CHARGE_TIME) * 20;
        int useTime = useDuration - remainingUseDuration;
        var hand = entity.getUsedItemHand();

        if (level.isClientSide) {
            var particlePos = getSpellParticlePos(entity, hand);
            double chargeDelta = Math.min(duration, useTime) / duration;
            spawnSpellParticles(level, player, wand, hand, particlePos, chargeDelta);
            return;
        }
        if (useTime > duration) {
            return;
        }
        if (useTime == duration) {
            SoundPlayer.create(MalumGearSoundEvents.STAFF_CHARGED)
                    .volume(0.75f)
                    .pitch(1.5f, 1.75f);

            if (GeasEffectHandler.hasGeas(entity, MalumGeasEffectTypes.OATH_OF_THE_OVEREAGER_FIST)) {
                player.getCooldowns().addCooldown(this, 5);
                entity.releaseUsingItem();
            }
        }
    }

    @Override
    public void releaseUsing(ItemStack wand, Level level, LivingEntity entity, int timeCharged) {
        if (!(entity instanceof Player player)) {
            return;
        }
        var attributes = player.getAttributes();
        if (!canCastSpell(entity)) {
            return;
        }
        double duration = attributes.getValue(MalumAttributes.WAND_CHARGE_TIME) * 20;
        int useTime = getUseDuration(wand, entity) - timeCharged;
        if (useTime >= duration) {
            var hand = entity.getUsedItemHand();
            castSpell(level, player, wand, hand);
        }
    }

    public Vec3 getSpellParticlePos(LivingEntity entity, InteractionHand hand) {
        return getProjectileSpawnPos(entity, hand, 1.5f, 0.6f);
    }

    public Vec3 getProjectileSpawnPos(LivingEntity entity, InteractionHand hand, float distance, float spread) {
        int angle = hand == InteractionHand.MAIN_HAND ? 225 : 90;
        double radians = Math.toRadians(angle - entity.yHeadRot);
        double x = spread * Math.sin(radians);
        float y = entity.getBbHeight() * 0.9f;
        double z = spread * Math.cos(radians);
        return entity.position().add(entity.getLookAngle().scale(distance)).add(x, y, z);
    }

    public enum WandBehavior {
        INSTANT_CAST,
        CHARGED_CAST
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.BOW;
    }
}