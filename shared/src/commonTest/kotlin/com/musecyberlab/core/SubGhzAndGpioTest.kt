package com.musecyberlab.core

import com.musecyberlab.core.gpio.GpioBoardState
import com.musecyberlab.core.gpio.PinLevel
import com.musecyberlab.core.gpio.PinMode
import com.musecyberlab.core.gpio.ledLit
import com.musecyberlab.core.gpio.readLevel
import com.musecyberlab.core.subghz.SUBGHZ_BANDS
import com.musecyberlab.core.subghz.quarterWaveCm
import com.musecyberlab.core.subghz.wavelengthMeters
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SubGhzAndGpioTest {

    @Test
    fun wavelengthPhysicsIsReal() {
        // c / 433.92 MHz = 0.6909 m; quarter wave = 17.27 cm
        assertTrue(abs(wavelengthMeters(433.92) - 0.6909) < 0.001)
        assertTrue(abs(quarterWaveCm(433.92) - 17.27) < 0.05)
        // Higher frequency = shorter wave
        assertTrue(wavelengthMeters(915.0) < wavelengthMeters(315.0))
        assertEquals(4, SUBGHZ_BANDS.size)
    }

    @Test
    fun outputPinsDriveAndLightTheLed() {
        var board = GpioBoardState.create(8)
        assertEquals(8, board.pins.size)
        board = board.withMode(2, PinMode.OUTPUT)
        assertFalse(ledLit(board.pin(2)))
        assertEquals(PinLevel.LOW, readLevel(board.pin(2)))
        board = board.withOutput(2, PinLevel.HIGH)
        assertTrue(ledLit(board.pin(2)))
        assertEquals(PinLevel.HIGH, readLevel(board.pin(2)))
        // Other pins untouched
        assertEquals(PinMode.INPUT, board.pin(3).mode)
    }

    @Test
    fun inputSemanticsPullupFloatingAndWired() {
        var board = GpioBoardState.create(4)
        // Plain input, nothing wired: floating
        assertNull(readLevel(board.pin(0)))
        // Pull-up, nothing wired: HIGH
        board = board.withMode(1, PinMode.INPUT_PULLUP)
        assertEquals(PinLevel.HIGH, readLevel(board.pin(1)))
        // Wired LOW wins over the pull-up
        board = board.withInputSignal(1, PinLevel.LOW)
        assertEquals(PinLevel.LOW, readLevel(board.pin(1)))
        // Plain input wired HIGH reads HIGH; LED never lights on inputs
        board = board.withInputSignal(0, PinLevel.HIGH)
        assertEquals(PinLevel.HIGH, readLevel(board.pin(0)))
        assertFalse(ledLit(board.pin(0)))
        // Disconnect returns the plain input to floating
        board = board.withInputSignal(0, null)
        assertNull(readLevel(board.pin(0)))
    }

    @Test
    fun modeChangesPreserveDrivenLevels() {
        var board = GpioBoardState.create(2)
        board = board.withMode(0, PinMode.OUTPUT).withOutput(0, PinLevel.HIGH)
        board = board.withMode(0, PinMode.INPUT)
        board = board.withMode(0, PinMode.OUTPUT)
        assertEquals(PinLevel.HIGH, readLevel(board.pin(0)))
    }
}
