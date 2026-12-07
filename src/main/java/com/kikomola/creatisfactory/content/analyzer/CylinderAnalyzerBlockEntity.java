package com.kikomola.creatisfactory.content.analyzer;

import com.kikomola.creatisfactory.registry.CSItems;
import com.kikomola.creatisfactory.upgrade.UpgradeDefinition;
import com.kikomola.creatisfactory.upgrade.UpgradeManager;
import com.kikomola.creatisfactory.upgrade.Upgrades;
import com.mojang.serialization.Codec;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Gasta trabajo (RPM por tick) en descifrar el cilindro: sin giro o con la red sobrecargada se pausa. Al terminar
 * saca tres mejoras al azar del pool y espera a que un jugador elija una.
 */
public class CylinderAnalyzerBlockEntity extends KineticBlockEntity {
    /** Trabajo de un análisis, en RPM·tick: 64 RPM tardan 30 s. */
    public static final float WORK = 64 * 20 * 30;
    private static final Codec<List<UpgradeDefinition.Choice>> CHOICES_CODEC = UpgradeDefinition.Choice.CODEC.listOf();

    private ItemStack cylinder = ItemStack.EMPTY;
    private float progress;
    private List<UpgradeDefinition.Choice> choices = List.of();
    private final IItemHandler itemHandler = new CylinderSlot();

    public CylinderAnalyzerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    public boolean canInsert() {
        return cylinder.isEmpty() && choices.isEmpty();
    }

    public void insert(ItemStack stack) {
        cylinder = stack;
        progress = 0;
        notifyUpdate();
    }

    public boolean hasCylinder() {
        return !cylinder.isEmpty();
    }

    public ItemStack takeCylinder() {
        ItemStack taken = cylinder;
        cylinder = ItemStack.EMPTY;
        progress = 0;
        notifyUpdate();
        return taken;
    }

    public boolean hasChoices() {
        return !choices.isEmpty();
    }

    public List<UpgradeDefinition.Choice> getChoices() {
        return choices;
    }

    public float getProgress() {
        return Math.min(1, progress / WORK);
    }

    public boolean isWorking() {
        return hasCylinder() && getSpeed() != 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || cylinder.isEmpty() || !choices.isEmpty())
            return;
        float speed = Math.abs(getSpeed());
        if (speed == 0)
            return;
        progress += speed * Upgrades.modifier(level, "analyzer_speed");
        if (progress >= WORK)
            finishAnalysis();
        else if (level.getGameTime() % 10 == 0)
            sendData();
    }

    /** Acelera el análisis (pruebas y comandos). */
    public void addProgressForTesting(float work) {
        progress += work;
    }

    private void finishAnalysis() {
        MinecraftServer server = level.getServer();
        cylinder = ItemStack.EMPTY;
        progress = 0;
        List<ResourceLocation> rolled = server == null ? List.of() : Upgrades.roll(server, level.random);
        List<UpgradeDefinition.Choice> list = new ArrayList<>();
        for (ResourceLocation id : rolled) {
            UpgradeDefinition def = UpgradeManager.get(id);
            if (def != null)
                list.add(def.choice(id));
        }
        choices = List.copyOf(list);
        Vec3 center = Vec3.atCenterOf(worldPosition);
        if (choices.isEmpty() && level instanceof ServerLevel serverLevel) {
            // No queda nada por descubrir: el cilindro se convierte en experiencia
            ExperienceOrb.award(serverLevel, center, 40);
            level.playSound(null, worldPosition, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 1, 1);
        } else {
            level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5f, 1.2f);
        }
        notifyUpdate();
    }

    /** El jugador elige una de las opciones. */
    public void choose(MinecraftServer server, @Nullable ServerPlayer player, int index) {
        if (index < 0 || index >= choices.size())
            return;
        UpgradeDefinition.Choice choice = choices.get(index);
        if (Upgrades.unlock(server, choice.id(), player)) {
            choices = List.of();
        } else {
            // Alguien la eligió mientras tanto: se quita de la lista y se puede escoger otra
            List<UpgradeDefinition.Choice> rest = new ArrayList<>(choices);
            rest.remove(index);
            choices = List.copyOf(rest);
            if (player != null)
                player.displayClientMessage(Component.translatable("creatisfactory.analyzer.taken").withStyle(ChatFormatting.RED), true);
        }
        notifyUpdate();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        Component line;
        if (hasChoices())
            line = Component.translatable("creatisfactory.analyzer.ready").withStyle(ChatFormatting.AQUA);
        else if (!hasCylinder())
            line = Component.translatable("creatisfactory.analyzer.empty").withStyle(ChatFormatting.DARK_GRAY);
        else if (getSpeed() == 0)
            line = Component.translatable("creatisfactory.analyzer.paused").withStyle(ChatFormatting.GOLD);
        else
            line = Component.translatable("creatisfactory.analyzer.progress", Math.round(getProgress() * 100) + "%")
                    .withStyle(ChatFormatting.GRAY);
        tooltip.add(Component.literal("    ").append(line));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!cylinder.isEmpty())
            tag.put("Cylinder", cylinder.save(registries));
        tag.putFloat("Progress", progress);
        if (!choices.isEmpty())
            CHOICES_CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), choices)
                    .result().ifPresent(t -> tag.put("Choices", t));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        cylinder = tag.contains("Cylinder") ? ItemStack.parseOptional(registries, tag.getCompound("Cylinder")) : ItemStack.EMPTY;
        progress = tag.getFloat("Progress");
        choices = tag.contains("Choices")
                ? CHOICES_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("Choices"))
                .result().map(List::copyOf).orElse(List.of())
                : List.of();
    }

    /** Embudos y cintas pueden meter cilindros; no se sacan por automatización. */
    private class CylinderSlot implements IItemHandler {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return cylinder;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!stack.is(CSItems.MEMORY_CYLINDER.get()) || !canInsert())
                return stack;
            if (!simulate)
                insert(stack.copyWithCount(1));
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, @Nullable ItemStack stack) {
            return stack != null && stack.is(CSItems.MEMORY_CYLINDER.get());
        }
    }
}
