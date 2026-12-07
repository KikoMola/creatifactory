package com.kikomola.creatisfactory.content.ending;

import com.kikomola.creatisfactory.Creatisfactory;
import com.kikomola.creatisfactory.network.CSPackets;
import com.kikomola.creatisfactory.network.CreditsPayload;
import com.kikomola.creatisfactory.progress.PhaseCompletedEvent;
import com.kikomola.creatisfactory.progress.ProgressData;
import com.kikomola.creatisfactory.upgrade.Upgrades;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Final de la partida: al completar la fase 4 (Ignición) se enciende el núcleo, aparece el título, suenan
 * campanas y a los pocos segundos salen los créditos. Además se abren las recetas de tier creativo.
 */
@EventBusSubscriber(modid = Creatisfactory.ID)
public final class Ending {
    public static final int FINAL_PHASE = 4;
    /** "Mejora" especial que abre las recetas de tier creativo. No está en el pool de cilindros. */
    public static final ResourceLocation CREATIVE_UNLOCK = Creatisfactory.asResource("astrolabe_complete");
    private static final int CREDITS_DELAY = 140;

    private static int creditsCountdown = -1;

    @SubscribeEvent
    public static void onPhaseCompleted(PhaseCompletedEvent event) {
        if (event.getPhase() >= FINAL_PHASE)
            finish(event.getServer());
    }

    public static void finish(MinecraftServer server) {
        ProgressData.get(server).addUpgrade(CREATIVE_UNLOCK);
        Upgrades.sync(server);
        Component title = Component.translatable("creatisfactory.ending.title").withStyle(ChatFormatting.GOLD);
        Component subtitle = Component.translatable("creatisfactory.ending.subtitle").withStyle(ChatFormatting.LIGHT_PURPLE);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.connection == null)
                continue;
            player.connection.send(new ClientboundSetTitlesAnimationPacket(20, 100, 30));
            player.connection.send(new ClientboundSetTitleTextPacket(title));
            player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
            player.level().playSound(null, player.blockPosition(), SoundEvents.END_PORTAL_SPAWN, SoundSource.MASTER, .7f, 1.2f);
            player.level().playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 1, 1);
            player.serverLevel().sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1, player.getZ(),
                    80, 1.5, 1.5, 1.5, .1);
            player.sendSystemMessage(Component.translatable("creatisfactory.ending.creative").withStyle(ChatFormatting.AQUA));
        }
        creditsCountdown = CREDITS_DELAY;
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (creditsCountdown < 0)
            return;
        if (--creditsCountdown == 0) {
            CSPackets.sendToAll(event.getServer(), new CreditsPayload());
            creditsCountdown = -1;
        }
    }

    private Ending() {
    }
}
