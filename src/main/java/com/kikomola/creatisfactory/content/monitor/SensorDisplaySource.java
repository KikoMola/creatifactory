package com.kikomola.creatisfactory.content.monitor;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Fuente de Display Link para cualquier {@link ISensor}: envía su valor con la unidad ("512 SU", "73 items"). */
public class SensorDisplaySource extends SingleLineDisplaySource {
    @Override
    protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof ISensor sensor))
            return EMPTY_LINE;
        SensorReading reading = sensor.getReading();
        if (reading == null)
            return EMPTY_LINE;
        return Component.literal(reading.valueText());
    }

    @Override
    protected boolean allowsLabeling(DisplayLinkContext context) {
        return true;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
