package com.kikomola.creatisfactory.network;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.content.monitor.SensorLinks;
import com.kikomola.creatisfactory.content.monitor.SensorReading;
import com.kikomola.creatisfactory.content.tablet.EngineersTabletItem;
import com.kikomola.creatisfactory.content.tablet.TabletClientHooks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/** La pantalla de la tablilla pide las lecturas cada segundo; el servidor usa la frecuencia del item en mano. */
public final class TabletPayloads {

    public record Request(boolean offhand) implements CustomPacketPayload {
        public static final Type<Request> TYPE = new Type<>(Creatisfactory.asResource("tablet_request"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Request> STREAM_CODEC =
                ByteBufCodecs.BOOL.map(Request::new, Request::offhand).cast();

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(Request request, IPayloadContext context) {
            if (!(context.player() instanceof ServerPlayer player))
                return;
            ItemStack stack = player.getItemInHand(request.offhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            if (!(stack.getItem() instanceof EngineersTabletItem))
                return;
            List<SensorReading> readings = SensorLinks.readings(player.server,
                    EngineersTabletItem.getFrequency(stack, player.registryAccess()));
            PacketDistributor.sendToPlayer(player, new Readings(readings));
        }
    }

    public record Readings(List<SensorReading> readings) implements CustomPacketPayload {
        public static final Type<Readings> TYPE = new Type<>(Creatisfactory.asResource("tablet_readings"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Readings> STREAM_CODEC =
                SensorReading.STREAM_CODEC.apply(ByteBufCodecs.list()).map(Readings::new, Readings::readings);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(Readings readings, IPayloadContext context) {
            TabletClientHooks.receive(readings.readings());
        }
    }

    private TabletPayloads() {
    }
}
