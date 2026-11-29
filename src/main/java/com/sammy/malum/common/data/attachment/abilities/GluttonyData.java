package com.sammy.malum.common.data.attachment.abilities;

import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sammy.malum.registry.common.MalumAttachmentTypes;
import io.netty.buffer.ByteBuf;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;

public class GluttonyData {

    public static Codec<GluttonyData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            UUIDUtil.CODEC.fieldOf("attacked_target").forGetter(GluttonyData::getAttackedTarget)
    ).apply(obj, GluttonyData::new));

    public static StreamCodec<ByteBuf, GluttonyData> STREAM_CODEC = StreamCodec.composite(
        UUIDUtil.STREAM_CODEC, GluttonyData::getAttackedTarget,
        GluttonyData::new
    );

    private UUID attackedTarget;

    public GluttonyData() {
    }

    public GluttonyData(UUID attackedTarget) {
        this.attackedTarget = attackedTarget;
    }

    public UUID getAttackedTarget() {
        return attackedTarget;
    }

    public static void directLocusts(LivingDamageEvent.Post event) {
        var source = event.getSource();
        if (!(source.getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        if (!attacker.hasData(MalumAttachmentTypes.GLUTTONY)) {
            return;
        }
        var data = attacker.getData(MalumAttachmentTypes.GLUTTONY);
        data.attackedTarget = event.getEntity().getUUID();
    }
}