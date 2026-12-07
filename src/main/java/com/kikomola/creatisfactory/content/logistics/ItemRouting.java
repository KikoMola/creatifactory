package com.kikomola.creatisfactory.content.logistics;

import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Sacar items de un bloque hacia el vecino: cintas, túneles, depósitos y demás entradas de Create, o inventarios. */
public final class ItemRouting {

    /** ¿Hay algo en esa cara que pueda recibir items? */
    public static boolean hasTarget(Level level, BlockPos from, Direction dir) {
        BlockPos target = from.relative(dir);
        DirectBeltInputBehaviour input = BlockEntityBehaviour.get(level, target, DirectBeltInputBehaviour.TYPE);
        if (input != null)
            return input.canInsertFromSide(dir);
        return level.getCapability(Capabilities.ItemHandler.BLOCK, target, dir.getOpposite()) != null;
    }

    /**
     * Cuántos ticks puede tardar normalmente esa salida en volver a aceptar tras recibir un item. Una cinta deja
     * 1 bloque entre items y avanza RPM/480 bloques por tick: a 16 RPM son 30 ticks.
     */
    public static int busyTicks(Level level, BlockPos from, Direction dir) {
        if (level.getBlockEntity(from.relative(dir)) instanceof com.simibubi.create.content.kinetics.belt.BeltBlockEntity belt) {
            float speed = Math.abs(belt.getBeltMovementSpeed());
            if (speed > 0)
                return (int) Math.ceil(1 / speed);
        }
        return 0;
    }

    /** Intenta meter {@code stack} en el bloque de al lado. Devuelve lo que no cabe. */
    public static ItemStack insert(Level level, BlockPos from, Direction dir, ItemStack stack, boolean simulate) {
        if (stack.isEmpty())
            return stack;
        BlockPos target = from.relative(dir);
        DirectBeltInputBehaviour input = BlockEntityBehaviour.get(level, target, DirectBeltInputBehaviour.TYPE);
        if (input != null) {
            if (!input.canInsertFromSide(dir))
                return stack;
            return input.handleInsertion(stack.copy(), dir, simulate);
        }
        IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, target, dir.getOpposite());
        if (handler == null)
            return stack;
        return ItemHandlerHelper.insertItemStacked(handler, stack.copy(), simulate);
    }

    /** Junta {@code incoming} en {@code buffer} (hasta una pila). Devuelve el resto; si no simula, deja el buffer nuevo en [0]. */
    public static ItemStack merge(ItemStack[] buffer, ItemStack incoming, boolean simulate) {
        ItemStack current = buffer[0];
        if (incoming.isEmpty())
            return incoming;
        if (!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, incoming))
            return incoming;
        int room = incoming.getMaxStackSize() - current.getCount();
        if (room <= 0)
            return incoming;
        int moved = Math.min(room, incoming.getCount());
        if (!simulate)
            buffer[0] = current.isEmpty() ? incoming.copyWithCount(moved) : current.copyWithCount(current.getCount() + moved);
        return incoming.copyWithCount(incoming.getCount() - moved);
    }

    private ItemRouting() {
    }
}
