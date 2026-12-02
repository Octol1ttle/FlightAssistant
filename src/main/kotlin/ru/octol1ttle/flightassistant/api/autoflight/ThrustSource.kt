package ru.octol1ttle.flightassistant.api.autoflight

/**
 * Defines a source of thrust to be used by the [ru.octol1ttle.flightassistant.impl.computer.autoflight.base.ThrustComputer]
 */
interface ThrustSource {
    /**
     * Defines the priority of this thrust source.
     *
     * @see [ThrustSource.Priority]
     */
    val priority: Priority

    /**
     * Defines whether this thrust source supports reverse thrust.
     */
    val supportsReverse: Boolean

    /**
     * Called every computer tick for a single thrust source with the highest priority.
     *
     * @param currentThrust The current requested thrust. Ranges are `[0.0, 1.0]` or `[-1.0, 1.0]` depending on whether this source [supportsReverse]
     */
    fun tickThrust(currentThrust: Float) {}

    /**
     * Calculates the thrust required to meet the target [speed].
     * If null is returned, the required thrust is calculated reactively based on speed and acceleration.
     *
     * @param speed the speed that needs to be held.
     * @return the calculated thrust, in the range `[-1.0, 1.0]`
     */
    fun getThrustForTargetSpeed(speed: Int): Float? {
        return null
    }

    /**
     * Defines the priority, which determines which thrust source to choose in the case there are multiple sources active.
     * In the case there are multiple thrust sources with the same priority, a single thrust source will be ticked. Which one exactly is determined by mod loading order
     */
    enum class Priority(val value: Int) {
        /** Use for thrust sources which can work almost unconditionally (e.g. don't require any fuel and/or are locked behind a config option) */
        HIGH(0),
        /** Use for thrust sources whose availability depends on in-game actions (e.g. some type of fuel is needed) */
        NORMAL(1),
        /** Reserved for built-in thrust sources, like fireworks */
        LOW(2)
    }
}
