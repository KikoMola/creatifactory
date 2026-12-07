package com.kikomola.creatisfactory.network;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.analyzer.CylinderAnalyzerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** El jugador elige la opción {@code index} del analizador en {@code pos}. */
public record ChooseUpgradePayload(BlockPos pos, int index) implements CustomPacketPayload {
    public static final Type<ChooseUpgradePayload> TYPE = new Type<>(Creatisfactory.asResource("choose_upgrade"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChooseUpgradePayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ChooseUpgradePayload::pos,
            ByteBufCodecs.VAR_INT, ChooseUpgradePayload::index,
            ChooseUpgradePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ChooseUpgradePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player))
            return;
        if (player.distanceToSqr(payload.pos().getCenter()) > 64)
            return;
        if (player.level().getBlockEntity(payload.pos()) instanceof CylinderAnalyzerBlockEntity be)
            be.choose(player.server, player, payload.index());
    }
}
