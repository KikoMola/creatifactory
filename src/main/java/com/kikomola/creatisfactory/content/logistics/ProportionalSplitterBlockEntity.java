package com.kikomola.creatisfactory.content.logistics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Reparte lo que entra por detrás entre sus tres salidas en una proporción fija (pesos 0-16), item a item, con un
 * reparto por turnos ponderado: con pesos 1:2:3 salen exactamente 1, 2 y 3 de cada 6. Las salidas sin destino o
 * atascadas se saltan y el resto mantiene su proporción.
 */
public class ProportionalSplitterBlockEntity extends RouterBlockEntity {
    public static final int LEFT = 0, FRONT = 1, RIGHT = 2;
    public static final int MAX_WEIGHT = 16;
    /**
     * Ticks que una salida puede pasar sin aceptar nada antes de darla por atascada y saltarla. Una cinta lenta o
     * una máquina procesando tardan en aceptar el siguiente item: eso no es un atasco y no debe desviar el reparto.
     * En cintas el margen crece con lo lentas que sean (ver {@link #jamTicks}).
     */
    public static final int JAM_TICKS = 200;
    private static final String[] NAMES = {"left", "front", "right"};

    private final ItemStack[] buffer = {ItemStack.EMPTY};
    private final int[] credit = new int[3];
    /** Sin inicializador: SmartBlockEntity llama a addBehaviours desde su constructor, antes que a los de esta clase. */
    private WeightBehaviour[] weights;
    private final IItemHandler handler = inputOnly(this::accept);
    /** Items que ha mandado por cada salida desde que se colocó (para las gafas y las pruebas). */
    private final long[] sent = new long[3];
    private final int[] stuck = new int[3];

    public ProportionalSplitterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this)
                .onlyInsertWhen(side -> side == facing())
                .setInsertionHandler((transported, side, simulate) -> accept(transported.stack, simulate)));
        weights = new WeightBehaviour[3];
        for (int i = 0; i < 3; i++) {
            weights[i] = new WeightBehaviour(this, i);
            behaviours.add(weights[i]);
        }
    }

    public Direction output(int index) {
        return switch (index) {
            case LEFT -> left();
            case RIGHT -> right();
            default -> facing();
        };
    }

    public int getWeight(int index) {
        return weights[index].getValue();
    }

    public void setWeight(int index, int weight) {
        weights[index].setValue(weight);
    }

    public long getSent(int index) {
        return sent[index];
    }

    public ItemStack getBuffer() {
        return buffer[0];
    }

    private ItemStack accept(ItemStack stack, boolean simulate) {
        ItemStack rest = ItemRouting.merge(buffer, stack, simulate);
        if (!simulate && rest.getCount() != stack.getCount())
            setChanged();
        return rest;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || buffer[0].isEmpty())
            return;
        boolean[] blocked = new boolean[3];
        boolean[] used = new boolean[3];
        boolean changed = false;
        for (int attempt = 0; attempt < 6 && !buffer[0].isEmpty(); attempt++) {
            int total = 0, best = -1;
            boolean[] eligible = new boolean[3];
            for (int i = 0; i < 3; i++) {
                eligible[i] = getWeight(i) > 0 && !blocked[i] && ItemRouting.hasTarget(level, worldPosition, output(i))
                        && (stuck[i] < jamTicks(i) || canAccept(i));
                if (eligible[i])
                    total += getWeight(i);
            }
            if (total == 0)
                break;
            for (int i = 0; i < 3; i++) {
                if (!eligible[i])
                    continue;
                credit[i] += getWeight(i);
                if (best < 0 || credit[i] > credit[best])
                    best = i;
            }
            credit[best] -= total;
            if (used[best]) {
                // A esta salida ya le ha tocado en este tick: se espera al siguiente para no romper la proporción
                undo(eligible, best, total);
                break;
            }
            ItemStack rest = ItemRouting.insert(level, worldPosition, output(best), buffer[0].copyWithCount(1), false);
            if (rest.isEmpty()) {
                buffer[0].shrink(1);
                if (buffer[0].isEmpty())
                    buffer[0] = ItemStack.EMPTY;
                used[best] = true;
                stuck[best] = 0;
                sent[best]++;
                changed = true;
                continue;
            }
            undo(eligible, best, total);
            if (++stuck[best] < jamTicks(best))
                break; // Pausa normal (cinta ocupada): se espera a esta salida
            blocked[best] = true; // Atascada de verdad: el resto sigue con su proporción
        }
        for (int i = 0; i < 3; i++)
            credit[i] = Math.max(-3 * MAX_WEIGHT, Math.min(3 * MAX_WEIGHT, credit[i]));
        if (changed)
            setChanged();
    }

    private int jamTicks(int index) {
        return Math.max(JAM_TICKS, 3 * ItemRouting.busyTicks(level, worldPosition, output(index)));
    }

    private boolean canAccept(int index) {
        return ItemRouting.insert(level, worldPosition, output(index), buffer[0].copyWithCount(1), true).isEmpty();
    }

    private void undo(boolean[] eligible, int best, int total) {
        credit[best] += total;
        for (int i = 0; i < 3; i++)
            if (eligible[i])
                credit[i] -= getWeight(i);
    }

    @Override
    public List<ItemStack> getBuffers() {
        return List.of(buffer[0]);
    }

    @Override
    @Nullable
    public IItemHandler getItemHandler(@Nullable Direction side) {
        return side == null || side == Direction.UP || side == facing().getOpposite() ? handler : null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.creatisfactory.proportional_splitter")));
        int total = 0;
        for (int i = 0; i < 3; i++)
            total += getWeight(i);
        for (int i = 0; i < 3; i++) {
            int w = getWeight(i);
            String share = total == 0 || w == 0 ? "-" : Math.round(100f * w / total) + "%";
            tooltip.add(Component.literal("     ")
                    .append(Component.translatable("creatisfactory.splitter." + NAMES[i]).withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(": " + w + "  (" + share + ")").withStyle(w == 0 ? ChatFormatting.DARK_GRAY : ChatFormatting.AQUA)));
        }
        if (!buffer[0].isEmpty())
            tooltip.add(Component.literal("     ").append(buffer[0].getHoverName()).append(" x" + buffer[0].getCount())
                    .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!buffer[0].isEmpty())
            tag.put("Buffer", buffer[0].save(registries));
        tag.putIntArray("Credit", credit);
        tag.putLongArray("Sent", sent);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        buffer[0] = tag.contains("Buffer") ? ItemStack.parseOptional(registries, tag.getCompound("Buffer")) : ItemStack.EMPTY;
        int[] c = tag.getIntArray("Credit");
        for (int i = 0; i < 3 && i < c.length; i++)
            credit[i] = c[i];
        long[] s = tag.getLongArray("Sent");
        for (int i = 0; i < 3 && i < s.length; i++)
            sent[i] = s[i];
    }

    /** Peso de una salida. Cada una necesita su propio tipo y netId para convivir en el mismo bloque. */
    public static class WeightBehaviour extends ScrollValueBehaviour {
        private static final BehaviourType<?>[] TYPES = {new BehaviourType<>(), new BehaviourType<>(), new BehaviourType<>()};
        private final int index;

        WeightBehaviour(ProportionalSplitterBlockEntity be, int index) {
            super(Component.translatable("creatisfactory.splitter.weight." + NAMES[index]), be, new WeightSlot(index));
            this.index = index;
            between(0, MAX_WEIGHT);
            value = 1;
        }

        @Override
        public BehaviourType<?> getType() {
            return TYPES[index];
        }

        @Override
        public int netId() {
            return 1 + index;
        }

        // ScrollValueBehaviour guarda siempre en "ScrollValue": con tres en el mismo bloque se pisarían
        @Override
        public void write(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
            nbt.putInt("Weight" + NAMES[index], value);
        }

        @Override
        public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
            value = nbt.contains("Weight" + NAMES[index]) ? nbt.getInt("Weight" + NAMES[index]) : 1;
        }
    }

    /** Las tres casillas de peso van en la tapa, cada una junto al borde de su salida. */
    static class WeightSlot extends ValueBoxTransform {
        private final int index;

        WeightSlot(int index) {
            this.index = index;
        }

        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            Direction facing = state.getValue(RouterBlock.FACING);
            Direction side = index == LEFT ? facing.getCounterClockWise() : index == RIGHT ? facing.getClockWise() : facing;
            Vec3 toward = Vec3.atLowerCornerOf(side.getNormal()).scale(.27);
            Vec3 back = index == FRONT ? Vec3.ZERO : Vec3.atLowerCornerOf(facing.getNormal()).scale(-.08);
            return new Vec3(.5, 1 + .5 / 16, .5).add(toward).add(back);
        }

        @Override
        public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
            Direction facing = state.getValue(RouterBlock.FACING);
            TransformStack.of(ms)
                    .rotateYDegrees(AngleHelper.horizontalAngle(facing) + 180)
                    .rotateXDegrees(90);
        }

        @Override
        public float getScale() {
            return .4f;
        }
    }
}
