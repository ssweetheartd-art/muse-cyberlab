package com.musecyberlab.core.subghz

/**
 * Sub-GHz Lab knowledge base — educational, honestly SIMULATED.
 *
 * No phone radio receives or transmits below 1 GHz in these bands, so
 * this lab teaches the landscape and computes real physics, and looks
 * ahead to the CC1101-class adapter the HAL is designed for. Nothing
 * here captures, replays, or transmits anything — by design and by the
 * product brief.
 */

data class SubGhzBand(
    val name: String,
    val frequencyMhz: Double,
    val region: String,
    val typicalUses: String,
    val note: String
)

val SUBGHZ_BANDS: List<SubGhzBand> = listOf(
    SubGhzBand(
        name = "315 MHz",
        frequencyMhz = 315.0,
        region = "North America",
        typicalUses = "Older key fobs, garage remotes, TPMS tyre sensors",
        note = "The classic American remote-control band. Many legacy devices here use fixed codes — the weakest design still in the field."
    ),
    SubGhzBand(
        name = "433.92 MHz",
        frequencyMhz = 433.92,
        region = "Europe / Asia ISM",
        typicalUses = "Weather stations, doorbells, remote sockets, car keys",
        note = "The busiest sub-GHz band in Europe and Asia. Most chatter is simple OOK bursts a few milliseconds long, repeated several times for reliability."
    ),
    SubGhzBand(
        name = "868 MHz",
        frequencyMhz = 868.0,
        region = "Europe ISM",
        typicalUses = "Alarm systems, smart meters, LoRa (EU868)",
        note = "Duty-cycle limited by regulation (often 1%), which forces short, infrequent transmissions — a design constraint LoRa networks plan around."
    ),
    SubGhzBand(
        name = "915 MHz",
        frequencyMhz = 915.0,
        region = "Americas ISM",
        typicalUses = "LoRa (US915), utility metering, industrial telemetry",
        note = "The Americas counterpart to 868 — same ideas, wider channels, different rules. A radio built for one region is often illegal to transmit with in the other."
    )
)

data class Modulation(val name: String, val howItWorks: String, val whereUsed: String)

val MODULATIONS: List<Modulation> = listOf(
    Modulation(
        "OOK / ASK",
        "The carrier is simply switched on and off — the cheapest possible radio, and what almost every simple remote uses.",
        "Key fobs, weather stations, doorbells"
    ),
    Modulation(
        "FSK / GFSK",
        "The carrier hops between two nearby frequencies to mark bits. More robust against noise than OOK for the same power.",
        "Alarms, meters, better remotes"
    ),
    Modulation(
        "LoRa (CSS)",
        "Chirp spread spectrum: symbols are frequency sweeps. Extraordinarily sensitive — decodable far below the noise floor — at very low data rates.",
        "LoRaWAN sensors, rural telemetry, asset tracking"
    )
)

/** Speed of light, m/s — for wavelength maths. */
const val LIGHT_SPEED = 299_792_458.0

/** Full wavelength in metres for a frequency in MHz. Real physics. */
fun wavelengthMeters(frequencyMhz: Double): Double =
    LIGHT_SPEED / (frequencyMhz * 1_000_000.0)

/** Quarter-wave antenna length in centimetres — the practical whip size. */
fun quarterWaveCm(frequencyMhz: Double): Double = wavelengthMeters(frequencyMhz) * 100.0 / 4.0

data class SubGhzLesson(val title: String, val body: String)

val SUBGHZ_LESSONS: List<SubGhzLesson> = listOf(
    SubGhzLesson(
        "Fixed code vs rolling code",
        "A fixed-code remote sends the same bits every press — anyone who records it owns it forever. Rolling-code systems (such as KeeLoq) advance a counter inside an encrypted payload, so a captured transmission is already spent. This is why this toolkit teaches the difference and never replays anything."
    ),
    SubGhzLesson(
        "Why your phone is deaf here",
        "Phone radios cover cellular bands, WiFi at 2.4/5 GHz, Bluetooth at 2.4 GHz, NFC at 13.56 MHz and UWB — nothing between 100 MHz and 1 GHz. Hearing 433 MHz takes a dedicated receiver such as a CC1101 transceiver, which is exactly the adapter class the HAL reserves a slot for."
    ),
    SubGhzLesson(
        "Antennas scale with the wave",
        "An efficient whip is roughly a quarter wavelength: about 17 cm at 433 MHz, but only 3 cm at 2.4 GHz. Sub-GHz signals bend around obstacles and pass walls well, which is why they dominate long-range, low-power sensing despite tiny data rates."
    ),
    SubGhzLesson(
        "The rules are part of the physics",
        "Sub-GHz ISM bands are shared and regulated: transmit power caps and duty-cycle limits differ by region, and transmitting on a band your region reserves for something else is illegal, not clever. Any future transmit capability in this toolkit stays inside licence-free bands and local rules."
    )
)
