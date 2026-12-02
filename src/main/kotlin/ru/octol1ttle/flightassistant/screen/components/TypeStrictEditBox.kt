package ru.octol1ttle.flightassistant.screen.components

import com.google.common.base.Predicates
import net.minecraft.client.gui.components.EditBox
import net.minecraft.core.Direction
import net.minecraft.network.chat.Component
import net.minecraft.world.level.Level
import ru.octol1ttle.flightassistant.api.computer.ComputerBus
import ru.octol1ttle.flightassistant.api.util.extensions.font
import ru.octol1ttle.flightassistant.api.util.extensions.toIntOrNullWithFallback
import java.util.function.Predicate
import kotlin.reflect.KMutableProperty0

class TypeStrictEditBox<T>(x: Int, y: Int, width: Int, height: Int, val property: KMutableProperty0<T>, convertFunction: (String) -> T?, filter: Predicate<T> = Predicates.alwaysTrue<T>()) : EditBox(font, x, y, width, height, Component.empty()) {
    init {
        this.value = property.get().toString()
        this.setFilter {
            val value: T? = convertFunction.invoke(it)
            value != null && filter.test(value)
        }
        this.setResponder {
            property.set(convertFunction.invoke(it)!!)
        }
        this.moveCursorToStart(/*? if >=1.21.1 {*//*false*//*?}*/)
    }

    override fun setFocused(focused: Boolean) {
        super.setFocused(focused)
        this.value = property.get().toString()
    }

    companion object {
        val XZ_FILTER = { xz: Int -> xz >= -Level.MAX_LEVEL_SIZE && xz < Level.MAX_LEVEL_SIZE }
        val Y_FILTER = { y: Int -> y >= Level.MIN_ENTITY_SPAWN_Y && y < Level.MAX_ENTITY_SPAWN_Y }

        fun convertAsCoordinates(computers: ComputerBus, axis: Direction.Axis, input: String): Int? {
            if (input.startsWith('~')) {
                val value = input.substring(1).toIntOrNullWithFallback() ?: return null
                val relative = computers.data.player.blockPosition().relative(axis, value)
                return axis.choose(relative.x, relative.y, relative.z)
            }

            return input.toIntOrNullWithFallback()
        }
    }
}
