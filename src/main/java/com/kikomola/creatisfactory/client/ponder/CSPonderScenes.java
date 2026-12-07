package com.kikomola.creatisfactory.client.ponder;

import com.kikomola.creatisfactory.content.beltcounter.BeltCounterBlock;
import com.kikomola.creatisfactory.content.beltcounter.BeltCounterBlockEntity;
import com.kikomola.creatisfactory.registry.CSBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Escenas de Ponder de los bloques de la fase A. */
public final class CSPonderScenes {

    public static void beltCounter(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("belt_counter", "Measuring Item Flow with the Belt Counter");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(0, 1, 2, 4, 1, 3), Direction.DOWN);
        scene.idle(15);

        BlockPos counter = util.grid().at(2, 2, 2);
        scene.world().setBlock(counter, CSBlocks.BELT_COUNTER.getDefaultState()
                .setValue(BeltCounterBlock.HORIZONTAL_AXIS, Direction.Axis.X), false);
        scene.world().showSection(util.select().position(counter), Direction.DOWN);
        scene.idle(10);

        scene.overlay().showText(70)
                .attachKeyFrame()
                .pointAt(util.vector().topOf(counter))
                .placeNearTarget()
                .text("The Belt Counter sits on top of a flat belt, just like a tunnel");
        scene.idle(80);

        BlockPos input = util.grid().at(4, 1, 2);
        for (int i = 0; i < 6; i++) {
            scene.world().createItemOnBelt(input, Direction.UP, new ItemStack(Items.IRON_INGOT));
            scene.idle(10);
            if (i == 3)
                setRate(scene, util, counter, 60);
        }
        setRate(scene, util, counter, 120);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .pointAt(util.vector().blockSurface(counter, Direction.NORTH))
                .placeNearTarget()
                .text("It counts every item that crosses it and shows the flow in items per minute, averaged over the last 60 seconds");
        for (int i = 0; i < 8; i++) {
            scene.world().createItemOnBelt(input, Direction.UP, new ItemStack(Items.IRON_INGOT));
            scene.idle(11);
        }

        scene.overlay().showText(70)
                .attachKeyFrame()
                .colored(PonderPalette.RED)
                .pointAt(util.vector().blockSurface(counter, Direction.SOUTH))
                .placeNearTarget()
                .text("It emits a redstone signal that grows with the flow");
        for (int i = 0; i < 6; i++) {
            scene.world().createItemOnBelt(input, Direction.UP, new ItemStack(Items.IRON_INGOT));
            scene.idle(12);
        }

        scene.overlay().showText(80)
                .attachKeyFrame()
                .pointAt(util.vector().topOf(counter))
                .placeNearTarget()
                .text("The flow that gives a full signal is set with the value panel on its top");
        scene.idle(90);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .pointAt(util.vector().topOf(counter))
                .placeNearTarget()
                .text("Engineer's Goggles show the flow of each item, and Display Links can send it to any display");
        scene.idle(90);
    }

    private static void setRate(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos counter, int rate) {
        scene.world().modifyBlockEntityNBT(util.select().position(counter), BeltCounterBlockEntity.class,
                nbt -> nbt.putInt("Rate", rate));
    }

    public static void milestoneTable(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("milestone_table", "Completing Tiers at the Milestone Table");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);

        BlockPos table = util.grid().at(0, 1, 2);
        scene.world().showSection(util.select().position(table), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .pointAt(util.vector().topOf(table))
                .placeNearTarget()
                .text("The Milestone Table takes the deliveries of the current tier. Completing them unlocks the next one");
        scene.idle(90);

        scene.overlay().showControls(util.vector().topOf(table), Pointing.DOWN, 40)
                .rightClick()
                .withItem(AllItems.ANDESITE_ALLOY.asStack());
        scene.idle(10);
        scene.overlay().showText(70)
                .attachKeyFrame()
                .pointAt(util.vector().blockSurface(table, Direction.WEST))
                .placeNearTarget()
                .text("Right-click it with the requested items to deliver them");
        scene.idle(80);

        scene.overlay().showControls(util.vector().topOf(table), Pointing.DOWN, 40)
                .rightClick()
                .whileSneaking()
                .withItem(AllBlocks.SHAFT.asStack());
        scene.idle(10);
        scene.overlay().showText(70)
                .pointAt(util.vector().blockSurface(table, Direction.WEST))
                .placeNearTarget()
                .text("Sneak while doing it to deliver every matching item in your inventory");
        scene.idle(80);

        scene.world().showSection(util.select().fromTo(1, 1, 2, 4, 1, 3), Direction.DOWN);
        scene.idle(15);
        BlockPos input = util.grid().at(4, 1, 2);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .pointAt(util.vector().topOf(util.grid().at(2, 1, 2)))
                .placeNearTarget()
                .text("Belts, funnels and hoppers can feed it too. It only takes what the tier still needs");
        for (int i = 0; i < 6; i++) {
            scene.world().createItemOnBelt(input, Direction.UP, AllItems.ANDESITE_ALLOY.asStack(8));
            scene.idle(14);
            scene.world().removeItemsFromBelt(util.grid().at(1, 1, 2));
        }
        scene.idle(10);

        scene.overlay().showControls(util.vector().topOf(table), Pointing.DOWN, 40).rightClick();
        scene.idle(10);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .pointAt(util.vector().topOf(table))
                .placeNearTarget()
                .text("With an empty hand it shows the progress of every tier, the next one and what it unlocks");
        scene.idle(90);

        scene.overlay().showText(90)
                .attachKeyFrame()
                .colored(PonderPalette.RED)
                .independent(40)
                .text("Blocks from a tier that hasn't been unlocked yet can't be placed in survival");
        scene.idle(100);
    }

    private CSPonderScenes() {
    }
}
