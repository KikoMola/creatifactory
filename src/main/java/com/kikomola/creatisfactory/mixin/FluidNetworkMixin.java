package com.kikomola.creatisfactory.mixin;

import com.kikomola.creatisfactory.content.fluidmeter.FluidMeterTracker;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.fluids.FlowSource;
import com.simibubi.create.content.fluids.FluidNetwork;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.math.BlockFace;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/** Avisa a los caudalímetros de cada transferencia real de una red de fluidos de Create. */
@Mixin(value = FluidNetwork.class, remap = false)
public abstract class FluidNetworkMixin {
    @Shadow
    Level world;
    @Shadow
    List<Pair<BlockFace, FlowSource>> targets;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/fluids/capability/IFluidHandler;fill(Lnet/neoforged/neoforge/fluids/FluidStack;Lnet/neoforged/neoforge/fluids/capability/IFluidHandler$FluidAction;)I"))
    private int creatisfactory$recordTransfer(IFluidHandler handler, FluidStack stack, IFluidHandler.FluidAction action,
                                              Operation<Integer> original) {
        FluidStack fluid = stack.copy();
        int filled = original.call(handler, stack, action);
        if (action.execute() && filled > 0)
            FluidMeterTracker.onFill(world, targets, handler, fluid, filled);
        return filled;
    }
}
