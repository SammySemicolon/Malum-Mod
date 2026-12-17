package com.sammy.malum.common.payloads.block;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.ApiStatus;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

public abstract class BlockEntityDataUpdatePayload<T extends BlockEntityDataUpdatePayload.StateUpdatePayloadData> extends OneSidedPayloadData {
    private final BlockPos pos;
    private final T data;

    public BlockEntityDataUpdatePayload(BlockPos pos, T data) {
        this.pos = pos;
        this.data = data;
    }

    public BlockEntityDataUpdatePayload(RegistryFriendlyByteBuf buf) {
        this.pos = BlockPos.STREAM_CODEC.decode(buf);
        this.data = getInfoCodec().decode(buf);
    }

    public abstract StreamCodec<RegistryFriendlyByteBuf, T> getInfoCodec();

    @Override
    public void handle(IPayloadContext iPayloadContext) {
        if (iPayloadContext.player().level() instanceof ServerLevel level) {
            if (level.getBlockEntity(pos) instanceof StateUpdatePayloadResponder<?> responder) {
                responder.castAndAccept(level, data);
            }
        }
    }

    @Override
    public void serialize(RegistryFriendlyByteBuf buf) {
        BlockPos.STREAM_CODEC.encode(buf, pos);
        getInfoCodec().encode(buf, data);
    }


    public interface StateUpdatePayloadResponder<T extends StateUpdatePayloadData> {

        @ApiStatus.Internal
        private void castAndAccept(ServerLevel level, StateUpdatePayloadData data) {
            acceptStateData(level, (T) data);
        }

        void acceptStateData(ServerLevel level, T data);

        void setStateData(T data);

        T getStateData();

        Codec<T> getStateDataCodec();
    }

    public interface StateUpdatePayloadData {

    }
}