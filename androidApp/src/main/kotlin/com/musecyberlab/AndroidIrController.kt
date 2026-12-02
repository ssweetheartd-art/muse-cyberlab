package com.musecyberlab

import android.content.Context
import android.hardware.ConsumerIrManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.musecyberlab.core.model.ActivityEntry
import com.musecyberlab.core.ir.IrSendResult
import com.musecyberlab.core.ir.encodeFrame

/**
 * Android infrared controller.
 *
 * Real transmission via [ConsumerIrManager] when the phone has an
 * emitter; otherwise the lab runs in honest simulation — frames are
 * still encoded by the shared encoders, but [transmit] returns
 * [IrSendResult.Simulated] and nothing is sent. Carrier support is
 * checked against the emitter's own reported frequency ranges before
 * every send, and failures are reported, never hidden.
 */
class AndroidIrController(
    context: Context,
    private val onActivity: (ActivityEntry) -> Unit = {}
) {

    private val manager: ConsumerIrManager? =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    var hasEmitter by mutableStateOf(manager?.hasIrEmitter() == true)
        private set

    var carrierNote by mutableStateOf(buildCarrierNote())
        private set

    var lastResult by mutableStateOf<IrSendResult?>(null)
        private set

    private fun buildCarrierNote(): String {
        val ranges = try {
            manager?.carrierFrequencies
        } catch (e: Exception) {
            null
        } ?: return ""
        if (ranges.isEmpty()) return ""
        val text = ranges.joinToString(", ") { "${it.minFrequency}–${it.maxFrequency} Hz" }
        return "Supported carrier range(s): $text."
    }

    private fun carrierSupported(carrierHz: Int): Boolean {
        val ranges = try {
            manager?.carrierFrequencies
        } catch (e: Exception) {
            null
        } ?: return true // No range info published; let transmit() itself decide.
        return ranges.any { carrierHz in it.minFrequency..it.maxFrequency }
    }

    fun transmit(protocol: String, address: Int, command: Int) {
        val frame = encodeFrame(protocol, address, command)
        val ir = manager
        val result: IrSendResult = when {
            ir == null || !hasEmitter -> IrSendResult.Simulated(frame.description)
            !carrierSupported(frame.carrierHz) -> IrSendResult.Failed(
                frame.description,
                "This emitter does not support a ${frame.carrierHz} Hz carrier."
            )
            else -> try {
                ir.transmit(frame.carrierHz, frame.pattern)
                IrSendResult.Transmitted(frame.description)
            } catch (e: Exception) {
                IrSendResult.Failed(frame.description, e.message ?: "the system refused the transmission")
            }
        }
        lastResult = result
        onActivity(result.toActivityEntry(0L, System.currentTimeMillis()))
    }

    fun refresh() {
        hasEmitter = manager?.hasIrEmitter() == true
        carrierNote = buildCarrierNote()
    }
}
