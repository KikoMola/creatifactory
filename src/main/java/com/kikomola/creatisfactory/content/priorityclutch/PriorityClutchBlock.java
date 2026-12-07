package com.kikomola.creatisfactory.content.priorityclutch;

import com.kikomola.creatisfactory.registry.CSBlockEntities;
import com.simibubi.create.content.kinetics.transmission.GearshiftBlock;
import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Embrague de prioridad. {@code POWERED} significa "desconectado": lo controla el propio bloque según la carga de
 * la red, no la redstone. El lado que no trae la fuerza es la rama que se corta.
 */
public class PriorityClutchBlock extends GearshiftBlock {
    public PriorityClutchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(POWERED, false);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
    }

    /** Conecta o desconecta la rama, como hace el embrague de Create. */
    public void setDisconnected(Level level, BlockPos pos, BlockState state, boolean disconnected) {
        if (state.getValue(POWERED) == disconnected)
            return;
        detachKinetics(level, pos, true);
        level.setBlock(pos, state.setValue(POWERED, disconnected), Block.UPDATE_CLIENTS);
    }

    @Override
    public BlockEntityType<? extends SplitShaftBlockEntity> getBlockEntityType() {
        return CSBlockEntities.PRIORITY_CLUTCH.get();
    }
}
