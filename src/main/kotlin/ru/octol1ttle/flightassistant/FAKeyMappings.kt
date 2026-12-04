package ru.octol1ttle.flightassistant

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.KeyMapping
import org.lwjgl.glfw.GLFW
import ru.octol1ttle.flightassistant.FlightAssistant.mc
import ru.octol1ttle.flightassistant.api.computer.ComputerBus
import ru.octol1ttle.flightassistant.config.FAConfig
import ru.octol1ttle.flightassistant.screen.FlightAssistantSetupScreen

internal object FAKeyMappings {
//? if >=1.21.9 {
    /*private val DEFAULT_CATEGORY = KeyMapping.Category.register(FlightAssistant.id("main"))
    private val THRUST_CATEGORY = KeyMapping.Category.register(FlightAssistant.id("thrust"))
*///?} else {
    private const val DEFAULT_CATEGORY = "key.category.flightassistant.main"
    private const val THRUST_CATEGORY = "key.category.flightassistant.thrust"
//?}

    internal val keyMappings: MutableList<KeyMapping> = ArrayList()

    val toggleEnabled: KeyMapping = addKeyMapping("toggle_enabled", -1)

    val openFlightAssistantSetup: KeyMapping = addKeyMapping("open_flightassistant_setup", GLFW.GLFW_KEY_KP_ENTER)

    val toggleFlightDirectors: KeyMapping = addKeyMapping("toggle_flight_directors", GLFW.GLFW_KEY_KP_1)
    val toggleAutoThrust: KeyMapping = addKeyMapping("toggle_auto_thrust", GLFW.GLFW_KEY_KP_2)
    val toggleAutopilot: KeyMapping = addKeyMapping("toggle_autopilot", GLFW.GLFW_KEY_KP_3)

    val globalAutomationOverride: KeyMapping = addKeyMapping("global_automation_override", GLFW.GLFW_KEY_LEFT_ALT)

    val hideCurrentAlert: KeyMapping = addKeyMapping("hide_current_alert", GLFW.GLFW_KEY_KP_0)
    val showHiddenAlert: KeyMapping = addKeyMapping("show_hidden_alert", GLFW.GLFW_KEY_KP_DECIMAL)

    val setIdleThrust: KeyMapping = addKeyMapping("set_idle", GLFW.GLFW_KEY_LEFT, THRUST_CATEGORY)
    val decreaseThrust: KeyMapping = addKeyMapping("decrease_thrust", GLFW.GLFW_KEY_DOWN, THRUST_CATEGORY)
    val increaseThrust: KeyMapping = addKeyMapping("increase_thrust", GLFW.GLFW_KEY_UP, THRUST_CATEGORY)
    val setMaxThrust: KeyMapping = addKeyMapping("set_max", GLFW.GLFW_KEY_RIGHT, THRUST_CATEGORY)

//? if >=1.21.9 {
    /*private fun addKeyMapping(translationKey: String, code: Int, category: KeyMapping.Category = DEFAULT_CATEGORY): KeyMapping {
        val keyBinding = KeyMapping("key.category.flightassistant.${category.id.path}.${translationKey}", InputConstants.Type.KEYSYM, code, category)
*///?} else {
    private fun addKeyMapping(translationKey: String, code: Int, category: String = DEFAULT_CATEGORY): KeyMapping {
        val keyBinding = KeyMapping("${category}.${translationKey}", InputConstants.Type.KEYSYM, code, category)
//?}
        keyMappings.add(keyBinding)
        return keyBinding
    }

    fun checkPressed(computers: ComputerBus) {
        while (toggleEnabled.consumeClick()) {
            FAConfig.global.modEnabled = !FAConfig.global.modEnabled
        }

        while (openFlightAssistantSetup.consumeClick()) {
            mc.execute {
                mc.setScreen(FlightAssistantSetupScreen())
            }
        }

        while (toggleFlightDirectors.consumeClick()) {
            computers.autoflight.setFlightDirectors(!computers.autoflight.flightDirectors)
        }
        while (toggleAutoThrust.consumeClick()) {
            computers.autoflight.setAutoThrust(!computers.autoflight.autoThrust, false)
        }
        while (toggleAutopilot.consumeClick()) {
            computers.autoflight.setAutopilot(!computers.autoflight.autopilot, false)
        }

        while (hideCurrentAlert.consumeClick()) {
            computers.alert.dismiss(false)
        }
        while (showHiddenAlert.consumeClick()) {
            computers.alert.recall(false)
        }

        while (setIdleThrust.consumeClick()) {
            computers.thrust.setManualThrust(0.0f)
        }
        while (setMaxThrust.consumeClick()) {
            computers.thrust.setManualThrust(1.0f)
        }
        while (decreaseThrust.consumeClick()) {
            computers.thrust.tickManualThrust(-1.0f)
        }
        while (increaseThrust.consumeClick()) {
            computers.thrust.tickManualThrust(1.0f)
        }
    }

    fun overrideThrust(): Boolean {
        return setIdleThrust.isDown || setMaxThrust.isDown
    }
}
