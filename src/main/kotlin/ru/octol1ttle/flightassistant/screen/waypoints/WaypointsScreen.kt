package ru.octol1ttle.flightassistant.screen.waypoints

import net.minecraft.ChatFormatting
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import ru.octol1ttle.flightassistant.api.flightplan.ActiveSegment
import ru.octol1ttle.flightassistant.api.flightplan.Waypoint
import ru.octol1ttle.flightassistant.api.util.extensions.*
import ru.octol1ttle.flightassistant.impl.computer.autoflight.FlightPlanComputer
import ru.octol1ttle.flightassistant.screen.FABaseScreen
import ru.octol1ttle.flightassistant.screen.components.CycleTextOnlyButton
import ru.octol1ttle.flightassistant.screen.components.SmartStringWidget
import kotlin.math.max

class WaypointsScreen(parent: Screen) : FABaseScreen(parent, Component.translatable("menu.flightassistant.fms")) {
    private lateinit var resetTakeoffLanding: Button
    private lateinit var clear: Button
    private lateinit var undo: Button
    private lateinit var apply: Button
    private lateinit var done: Button

    override fun init() {
        super.init()

        val list: WaypointsList = this.addRenderableWidget(WaypointsList(Y0, this.height - Y0, this.width, computers, state))

        val bottom = this.height - Y0 + 5

        resetTakeoffLanding = this.addRenderableWidget(Button.builder(Component.translatable("menu.flightassistant.fms.reset_takeoff_landing")) {
            state.waypoints.forEach { it.phaseMarker = Waypoint.PhaseMarker.NONE }
            list.rebuildEntries()
        }.bounds(max(this.centerX + 50, this.width * 3 / 4 - 150), 5, 150, 20).build())

        this.addRenderableWidget(Button.builder(Component.literal("+")) {
            val blockPos = computers.data.player.blockPosition()
            state.waypoints.add(WaypointsScreenState.Waypoint(blockPos.x, blockPos.z, blockPos.y))
            if (state.waypoints.size == 1) {
                state.tracking = ActiveSegment.Direct(0)
                state.syncedWithComputer = false
            }
            list.rebuildEntries()
        }.bounds(this.centerX - 50, bottom, 20, 20)
            .tooltip(Tooltip.create(Component.translatable("menu.flightassistant.fms.add_waypoint")))
            .build())

        clear = this.addRenderableWidget(Button.builder(Component.literal("\uD83D\uDDD1")) {
            state.waypoints.clear()
            state.tracking = null
            list.rebuildEntries()
        }.bounds(this.centerX - 25, bottom, 20, 20)
            .tooltip(Tooltip.create(Component.translatable("menu.flightassistant.fms.delete_all")))
            .build())

        apply = this.addRenderableWidget(Button.builder(Component.literal("✔")) { _: Button? ->
            state.save(computers.plan)
            state.syncedWithComputer = true
            list.rebuildEntries()
        }.bounds(this.centerX + 5, bottom, 20, 20)
            .tooltip(applyTooltip)
            .build())

        undo = this.addRenderableWidget(Button.builder(Component.literal("❌")) { _: Button? ->
            state = WaypointsScreenState.load(computers.plan)
            this.rebuildWidgets()
        }.bounds(this.centerX + 30, bottom, 20, 20)
            .tooltip(Tooltip.create(Component.translatable("menu.flightassistant.fms.undo")))
            .build())

        done = this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE) { _: Button? ->
            this.onClose()
        }.pos(this.width - 90, bottom).width(80).build())

        val string = this.addRenderableWidget(SmartStringWidget(10, bottom + 5, Component.translatable("menu.flightassistant.fms.distance_time_mode")))
        this.addRenderableWidget(CycleTextOnlyButton(string.x + string.width, string.y, WaypointsList.DistanceTimeMode.entries, WaypointsList.distanceTimeMode, true) { WaypointsList.distanceTimeMode = it })
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        clear.active = state.waypoints.isNotEmpty()

        if (state.syncedWithComputer && state.tracking != computers.plan.tracking) {
            state.tracking = computers.plan.tracking
        }

        when (val tracking = state.tracking) {
            is ActiveSegment.Direct -> {
                if (tracking.index >= state.waypoints.size) {
                    state.tracking = null
                    state.syncedWithComputer = false
                }
            }

            is ActiveSegment.Leg -> {
                if (tracking.targetIndex >= state.waypoints.size) {
                    state.tracking = null
                    state.syncedWithComputer = false
                }
            }

            null -> {}
        }

        for (waypoint in state.waypoints) {
            if (waypoint.phaseMarker == Waypoint.PhaseMarker.APPROACH
                && !state.waypoints.any { it.phaseMarker == Waypoint.PhaseMarker.LANDING }
            ) {
                waypoint.phaseMarker = Waypoint.PhaseMarker.NONE
                rebuildWidgets()
            }
        }

        state.refreshProblems()

        @Suppress("UsePropertyAccessSyntax")
        apply.setTooltip(if (state.problems.isEmpty()) applyTooltip else Tooltip.create(state.problems.distinctBy { it.text }
            .map { it.text }.reduce { acc, component ->
                acc.copy().append("\n").append(component)
            }))

        resetTakeoffLanding.visible = state.waypoints.any { it.phaseMarker != Waypoint.PhaseMarker.NONE }

        val hasUnsavedChanges: Boolean = !state.equals(WaypointsScreenState.load(computers.plan))
        apply.active = hasUnsavedChanges && !state.problems.any { it.severe }
        undo.active = hasUnsavedChanges
        done.active = !hasUnsavedChanges

        super.render(guiGraphics, mouseX, mouseY, delta)

        if (hasUnsavedChanges) {
            val (text, color) = if (state.problems.isNotEmpty()) Component.translatable("menu.flightassistant.fms.problems") to ChatFormatting.RED.color!!
            else Component.translatable("menu.flightassistant.fms.unsaved_changes") to ChatFormatting.YELLOW.color!!
            guiGraphics.drawMiddleAlignedString(text, this.width / 4, 7, color, true)

            if (done.isHovered) {
                guiGraphics.renderOutline(apply.x - 5, apply.y - 5, 55, 30, warningColor)
            }
        }
    }

    companion object {
        private const val Y0: Int = 30
        private val applyTooltip = Tooltip.create(Component.translatable("menu.flightassistant.fms.apply"))

        private var state: WaypointsScreenState = WaypointsScreenState()
        val problems: List<WaypointsScreenState.Problem>
            get() = state.problems

        fun reload(flightPlan: FlightPlanComputer) {
            state = WaypointsScreenState.load(flightPlan)
            state.refreshProblems()
        }
    }
}
