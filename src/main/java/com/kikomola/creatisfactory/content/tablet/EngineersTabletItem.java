package com.kikomola.creatisfactory.content.tablet;

import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.kikomola.creatisfactory.content.monitor.SensorLinks;
import net.createmod.catnip.data.Couple;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Tablilla del ingeniero: copia la frecuencia de un sensor o pantalla (clic derecho sobre él) y muestra
 * en mano los sensores de esa frecuencia, estés donde estés.
 */
public class EngineersTabletItem extends Item {
    public EngineersTabletItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        LinkBehaviour link = BlockEntityBehaviour.get(level, context.getClickedPos(), LinkBehaviour.TYPE);
        Player player = context.getPlayer();
        if (link == null || player == null || player.isShiftKeyDown())
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            Couple<Frequency> key = link.getNetworkKey();
            setFrequency(context.getItemInHand(), level.registryAccess(), key.getFirst().getStack(), key.getSecond().getStack());
            player.displayClientMessage(Component.translatable("creatisfactory.tablet.linked").withStyle(ChatFormatting.GREEN), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide)
            TabletClientHooks.openScreen(hand);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void setFrequency(ItemStack tablet, HolderLookup.Provider registries, ItemStack first, ItemStack second) {
        CompoundTag tag = new CompoundTag();
        tag.put("FrequencyFirst", first.copyWithCount(1).saveOptional(registries));
        tag.put("FrequencyLast", second.copyWithCount(1).saveOptional(registries));
        tablet.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static Couple<Frequency> getFrequency(ItemStack tablet, HolderLookup.Provider registries) {
        CompoundTag tag = tablet.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return SensorLinks.key(ItemStack.parseOptional(registries, tag.getCompound("FrequencyFirst")),
                ItemStack.parseOptional(registries, tag.getCompound("FrequencyLast")));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        HolderLookup.Provider registries = context.registries();
        if (registries == null)
            return;
        Couple<Frequency> key = getFrequency(stack, registries);
        if (SensorLinks.isEmpty(key)) {
            tooltip.add(Component.translatable("creatisfactory.tablet.unlinked").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        tooltip.add(Component.translatable("creatisfactory.tablet.frequency",
                key.getFirst().getStack().getHoverName(), key.getSecond().getStack().getHoverName())
                .withStyle(ChatFormatting.GRAY));
    }
}
