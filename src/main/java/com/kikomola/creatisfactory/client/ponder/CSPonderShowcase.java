package com.kikomola.creatisfactory.client.ponder;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Escenas cortas de presentación: aparece el montaje y se explica en unas pocas frases. */
public final class CSPonderShowcase {

    private static void showcase(SceneBuilder builder, SceneBuildingUtil util, String id, String title, BlockPos focus,
                                 String... texts) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title(id, title);
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
        for (String text : texts) {
            scene.overlay().showText(90)
                    .attachKeyFrame()
                    .pointAt(util.vector().blockSurface(focus, Direction.WEST))
                    .placeNearTarget()
                    .text(text);
            scene.idle(100);
        }
    }

    public static void fluidMeter(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "fluid_meter", "Measuring Fluid Flow", u.grid().at(2, 1, 2),
                "The Fluid Meter is a straight pipe section that measures how much fluid flows through it per minute",
                "Its reading shows on both sides, and with a frequency it reaches Control Displays and Engineer's Tablets",
                "If the flow stops after having run, it raises an alert");
    }

    public static void networkMonitor(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "network_monitor", "Watching a Kinetic Network", u.grid().at(2, 1, 2),
                "Placed on a shaft, the Network Monitor reads the whole kinetic network it belongs to",
                "Goggles show capacity, usage, stored energy and the five biggest consumers",
                "When the network is overstressed it raises an alert on its frequency");
    }

    public static void storageSensor(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "storage_sensor", "Reading Storage", u.grid().at(2, 2, 2),
                "Attach a Storage Sensor to a chest, vault, tank or Stock Keeper",
                "The filter slot counts only one item; the value box sets the alert threshold in percent",
                "Below the threshold, or when full, it emits redstone and raises an alert");
    }

    public static void controlDisplay(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "control_display", "Building a Control Display", u.grid().at(1, 1, 3),
                "Control Display panels facing the same way join into one big screen",
                "Give each panel a frequency: the screen lists every sensor on all of them, with 10 minutes of history",
                "Any sensor in alert turns red and makes the screen emit redstone");
    }

    public static void flywheel(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "flywheel", "Storing Energy in a Flywheel", u.grid().at(2, 1, 2),
                "The Inertia Flywheel charges with spare stress while the network has it",
                "When the source stops or the network is overstressed, it becomes a generator at the last speed it saw",
                "A redstone signal stops it from charging or discharging");
    }

    public static void springBattery(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "spring_battery", "Stacking Spring Batteries", u.grid().at(2, 3, 2),
                "Spring Batteries stack up to 8 high and act as one big, slow battery",
                "The needle on every side shows the charge of the whole column",
                "Perfect for keeping windmill networks running when the wind stops");
    }

    public static void priorityClutch(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "priority_clutch", "Prioritising Branches", u.grid().at(2, 1, 2),
                "The Priority Clutch watches the network on the side the power comes from",
                "If it stays overstressed for a second, the clutch cuts off the other side",
                "It reconnects on its own once there is enough spare stress for that branch");
    }

    public static void centrifugalGovernor(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "centrifugal_governor", "Overclocking with a Governor", u.grid().at(2, 1, 2),
                "The Centrifugal Governor doubles the speed on the side away from the source",
                "Machines behind it run twice as fast, but use twice the stress, plus the governor's own");
    }

    public static void cylinderAnalyzer(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "cylinder_analyzer", "Analysing Memory Cylinders", u.grid().at(2, 2, 2),
                "Memory Cylinders are found in abandoned workshops and fallen probe balloons",
                "Insert one into a Cylinder Analyzer powered from below; it pauses without rotation",
                "When it finishes, right-click it and choose one of three upgrades for the whole world");
    }

    public static void cardPunch(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "card_punch", "Punching Cards", u.grid().at(2, 2, 2),
                "The Card Punch turns paper into Punched Cards with rotation from below",
                "Feed it by hand, belt or funnel, and take the cards out with a funnel or by hand");
    }

    public static void astrolabeTerminal(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "astrolabe_terminal", "The Great Astrolabe", u.grid().at(2, 1, 2),
                "Some tiers wait for a phase of the Great Astrolabe. Deliver each phase to the Astrolabe Terminal",
                "It accepts items by hand, belt, funnel or Create packages; right-click it to see what's missing",
                "Each phase makes the Astrolabe above it grow: rings, gears, a telescope, and finally the lit core");
    }

    public static void meteorDetector(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "meteor_detector", "Tracking Meteors", u.grid().at(2, 1, 2),
                "Once the Astrolabe has its telescope, meteors start falling near players",
                "The Meteor Detector shows the countdown and distance, and emits redstone while one is incoming",
                "Right-click it for the exact spot. Mine the fragments in the crater for Meteoric Iron");
    }

    public static void proportionalSplitter(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "proportional_splitter", "Splitting in Proportion", u.grid().at(2, 1, 2),
                "The Proportional Splitter takes items from the back and shares them between left, front and right",
                "The three boxes on top are the weights of each output: 1, 2 and 3 send exactly 1, 2 and 3 of every 6 items",
                "An output with weight 0, with nothing in front or jammed is skipped; the others keep their ratio");
    }

    public static void priorityMerger(SceneBuilder b, SceneBuildingUtil u) {
        showcase(b, u, "priority_merger", "Merging with Priority", u.grid().at(2, 1, 2),
                "The Priority Merger joins what comes from the back and the sides into a single output at the front",
                "The back always goes first; the sides only get through when the back has nothing waiting",
                "Use it to spend by-products or leftovers first, and top up with fresh material only what's missing");
    }

    private CSPonderShowcase() {
    }
}
