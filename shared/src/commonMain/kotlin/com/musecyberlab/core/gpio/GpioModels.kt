package com.musecyberlab.core.gpio

/**
 * GPIO Lab — a virtual pin board, honestly SIMULATED.
 *
 * The model mirrors how real microcontroller pins behave, so the skills
 * transfer when the HAL drives a physical board (the ESP32 path):
 * outputs drive a level, inputs read an external signal, pull-ups hold
 * an undriven input HIGH, and a plain undriven input floats — the one
 * state real hardware leaves unpredictable, taught rather than hidden.
 */

enum class PinMode { INPUT, INPUT_PULLUP, OUTPUT }
enum class PinLevel { LOW, HIGH }

data class GpioPinState(
    val number: Int,
    val mode: PinMode = PinMode.INPUT,
    val outputLevel: PinLevel = PinLevel.LOW,
    /** The external signal wired to the pin; null = nothing connected. */
    val inputSignal: PinLevel? = null
)

data class GpioBoardState(val pins: List<GpioPinState>) {
    fun pin(number: Int): GpioPinState = pins.first { it.number == number }

    fun withPin(updated: GpioPinState): GpioBoardState =
        copy(pins = pins.map { if (it.number == updated.number) updated else it })

    fun withMode(number: Int, mode: PinMode): GpioBoardState =
        withPin(pin(number).copy(mode = mode))

    fun withOutput(number: Int, level: PinLevel): GpioBoardState =
        withPin(pin(number).copy(outputLevel = level))

    fun withInputSignal(number: Int, signal: PinLevel?): GpioBoardState =
        withPin(pin(number).copy(inputSignal = signal))

    companion object {
        fun create(pinCount: Int = 8): GpioBoardState =
            GpioBoardState((0 until pinCount).map { GpioPinState(number = it) })
    }
}

/**
 * What a read of the pin returns. Null means FLOATING — a plain input
 * with nothing driving it, whose real-world value is unpredictable.
 */
fun readLevel(pin: GpioPinState): PinLevel? = when (pin.mode) {
    PinMode.OUTPUT -> pin.outputLevel
    PinMode.INPUT_PULLUP -> pin.inputSignal ?: PinLevel.HIGH
    PinMode.INPUT -> pin.inputSignal
}

/** The demo LED on each pin lights when an OUTPUT pin drives HIGH. */
fun ledLit(pin: GpioPinState): Boolean =
    pin.mode == PinMode.OUTPUT && pin.outputLevel == PinLevel.HIGH

data class GpioLesson(val title: String, val body: String)

val GPIO_LESSONS: List<GpioLesson> = listOf(
    GpioLesson(
        "Inputs float — pull-ups exist for a reason",
        "An input pin with nothing connected is an antenna: it picks up noise and reads random values. A pull-up resistor (often built into the chip, as INPUT_PULLUP) ties it gently to the supply so an undriven pin reads a steady HIGH, and a button press pulls it firmly LOW. The board above models exactly this."
    ),
    GpioLesson(
        "Outputs push and pull, but only a little",
        "A GPIO output actively drives HIGH or LOW, but it is a signal, not a power supply: typical pins source 10–40 mA. Enough for an LED with a series resistor — never for a motor, which needs a transistor or driver between the pin and the load."
    ),
    GpioLesson(
        "Logic levels are voltages with thresholds",
        "On a 3.3 V system (ESP32), HIGH means near 3.3 V and LOW near 0 V, with guaranteed-recognition thresholds in between. Feeding 5 V logic into a 3.3 V input can damage the pin — level shifters exist because the two worlds meet constantly."
    ),
    GpioLesson(
        "From this board to a real one",
        "Every control here has a hardware twin: mode registers, output latches, input reads. When the ESP32 adapter lands through the HAL, this same screen will drive physical pins — and its SIMULATED badge will turn REAL only for pins the hardware confirms."
    )
)
