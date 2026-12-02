package com.musecyberlab.core.data

/** "02 Dec, 14:35" in the device's local time — implemented per platform. */
expect fun formatTimestamp(timestampMillis: Long): String
