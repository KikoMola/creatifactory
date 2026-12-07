package com.kikomola.creatisfactory.progress;

import com.kikomola.creatisfactory.Creatisfactory;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Eventos de la progresión: carga de tiers, sincronización, bloqueo de contenido y comandos. */
@EventBusSubscriber(modid = Creatisfactory.ID)
public final class ProgressEvents {

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new TierManager());
        event.addListener(new PhaseManager());
        event.addListener(new com.kikomola.creatisfactory.upgrade.UpgradeManager());
    }

    /** Al entrar un jugador y tras /reload: los tiers pueden haber cambiado. */
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        event.getRelevantPlayers().forEach(Progression::syncTo);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        Progression.flushSync(event.getServer());
    }

    /** Impide colocar bloques de un tier no desbloqueado. En creativo no se bloquea nada. */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (!isLockedFor(player, stack))
            return;
        event.setUseItem(TriState.FALSE);
        if (event.getLevel().isClientSide)
            player.displayClientMessage(lockedMessage(event.getLevel(), stack.getItem()), true);
    }

    /** Respaldo para colocaciones que no pasan por el clic derecho (desplegadores, otros mods). */
    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.isCreative())
            return;
        Item item = event.getPlacedBlock().getBlock().asItem();
        if (Progression.isLocked(player.level(), item))
            event.setCanceled(true);
    }

    private static boolean isLockedFor(Player player, ItemStack stack) {
        return !player.isCreative() && stack.getItem() instanceof BlockItem
                && Progression.isLocked(player.level(), stack.getItem());
    }

    public static Component lockedMessage(Level level, Item item) {
        TierDefinition tier = Progression.view(level).unlockingTier(item);
        Component tierName = tier == null ? Component.literal("?") : tier.name();
        return Component.translatable("creatisfactory.progress.locked", item.getDefaultInstance().getHoverName(), tierName)
                .withStyle(ChatFormatting.RED);
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(Creatisfactory.ID)
                .then(Commands.literal("progress").executes(ctx -> showProgress(ctx.getSource())))
                .then(Commands.literal("tier").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("complete").executes(ctx -> {
                            Progression.completeTier(ctx.getSource().getServer());
                            return showProgress(ctx.getSource());
                        }))
                        .then(Commands.literal("set").then(Commands.argument("tier", IntegerArgumentType.integer(0))
                                .executes(ctx -> {
                                    Progression.setTier(ctx.getSource().getServer(), IntegerArgumentType.getInteger(ctx, "tier"));
                                    return showProgress(ctx.getSource());
                                }))))
                .then(Commands.literal("meteor").requires(s -> s.hasPermission(2))
                        .executes(ctx -> {
                            // Lanza un meteorito a 20 bloques delante del jugador (o de donde se ejecute)
                            net.minecraft.server.level.ServerLevel level = ctx.getSource().getLevel();
                            net.minecraft.world.phys.Vec3 look = ctx.getSource().getRotation() == null ? net.minecraft.world.phys.Vec3.ZERO
                                    : net.minecraft.world.phys.Vec3.directionFromRotation(0, ctx.getSource().getRotation().y);
                            net.minecraft.world.phys.Vec3 at = ctx.getSource().getPosition().add(look.scale(20));
                            int x = net.minecraft.util.Mth.floor(at.x), z = net.minecraft.util.Mth.floor(at.z);
                            int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                            com.kikomola.creatisfactory.content.meteor.Meteors.launch(level, new net.minecraft.core.BlockPos(x, y, z));
                            ctx.getSource().sendSuccess(() -> Component.literal("Meteor -> " + x + " " + y + " " + z), true);
                            return 1;
                        }))
                .then(Commands.literal("phase").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("set").then(Commands.argument("phase", IntegerArgumentType.integer(0, 4))
                                .executes(ctx -> {
                                    Progression.setPhase(ctx.getSource().getServer(), IntegerArgumentType.getInteger(ctx, "phase"));
                                    return showProgress(ctx.getSource());
                                })))));
    }

    private static int showProgress(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        ProgressSnapshot snapshot = Progression.snapshot(server);
        TierDefinition current = snapshot.current();
        if (current == null) {
            source.sendSuccess(() -> Component.translatable("creatisfactory.progress.all_done"), false);
            return 1;
        }
        source.sendSuccess(() -> Component.translatable("creatisfactory.progress.current", current.tier(), current.name(),
                Math.round(snapshot.completion() * 100), snapshot.phase()), false);
        for (int i = 0; i < current.deliveries().size(); i++) {
            TierDefinition.Delivery delivery = current.deliveries().get(i);
            int have = snapshot.delivered(i);
            source.sendSuccess(() -> Component.literal("  " + have + "/" + delivery.count() + " ")
                    .append(delivery.icon().getHoverName()), false);
        }
        return 1;
    }

    private ProgressEvents() {
    }
}
