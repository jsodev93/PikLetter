
package pe.codelab.pikletter.platform

import kotlin.math.PI
import kotlin.math.sin

/**
 * Original relaxing music for PIXEL RUSH.
 *
 * Five procedurally generated melodies.
 * Change MUSIC_VARIANT from 1 to 5 to test them.
 */
object PixelRushAudio {

    private val click by lazy { PcmWav.createClick() }
    private val music by lazy { PcmWav.createMusic() }

    fun playEffect() =
        PlatformAudioPlayer.playEffect(Base64.encode(click))

    fun startMusic() =
        PlatformAudioPlayer.startMusic(Base64.encode(music))

    fun stopMusic() =
        PlatformAudioPlayer.stopMusic()
}

private object PcmWav {

    private const val SAMPLE_RATE = 16_000

    // ==========================================
    // CLICK SOUND
    // ==========================================

    fun createClick(): ByteArray {
        val durationSeconds = 0.075
        val count = (SAMPLE_RATE * durationSeconds).toInt()

        val samples = ShortArray(count) { index ->
            val time = index.toDouble() / SAMPLE_RATE
            val envelope =
                (1.0 - index.toDouble() / count).coerceAtLeast(0.0)

            val tone = sin(2.0 * PI * 920.0 * time)

            (tone * envelope * 0.42 * Short.MAX_VALUE)
                .toInt()
                .toShort()
        }

        return toWav(samples)
    }

    // ==========================================
    // MUSIC GENERATOR
    // ==========================================


    fun createMusic(): ByteArray {

        // ==========================================
        // CHRISTMAS MUSIC SELECTION
        // Change from 1 to 5
        // ==========================================

        val MUSIC_VARIANT = 1

        // 1. CHRISTMAS DREAMS
        val christmasDreams = doubleArrayOf(
            523.25, 659.25, 783.99, 659.25,
            587.33, 659.25, 698.46, 783.99,
            659.25, 587.33, 523.25, 587.33,
            659.25, 523.25, 493.88, 523.25
        )

        val christmasDreamsBass = doubleArrayOf(
            130.81, 130.81,
            164.81, 164.81,
            174.61, 174.61,
            130.81, 130.81
        )

        // 2. WINTER FIREPLACE
        val winterFireplace = doubleArrayOf(
            392.00, 440.00, 523.25, 493.88,
            440.00, 392.00, 349.23, 392.00,
            440.00, 523.25, 587.33, 523.25,
            493.88, 440.00, 392.00, 349.23
        )

        val winterFireplaceBass = doubleArrayOf(
            98.00, 98.00,
            130.81, 130.81,
            146.83, 146.83,
            98.00, 98.00
        )

        // 3. SILENT SNOW
        val silentSnow = doubleArrayOf(
            659.25, 587.33, 523.25, 587.33,
            659.25, 783.99, 698.46, 659.25,
            587.33, 523.25, 493.88, 523.25,
            587.33, 659.25, 587.33, 523.25
        )

        val silentSnowBass = doubleArrayOf(
            110.00, 110.00,
            146.83, 146.83,
            130.81, 130.81,
            110.00, 110.00
        )

        // 4. CANDY CHRISTMAS
        val candyChristmas = doubleArrayOf(
            523.25, 659.25, 698.46, 659.25,
            587.33, 523.25, 587.33, 659.25,
            783.99, 698.46, 659.25, 587.33,
            523.25, 587.33, 523.25, 493.88
        )

        val candyChristmasBass = doubleArrayOf(
            130.81, 130.81,
            164.81, 164.81,
            146.83, 146.83,
            130.81, 130.81
        )

        // 5. CHRISTMAS STARLIGHT
        val christmasStarlight = doubleArrayOf(
            783.99, 698.46, 659.25, 587.33,
            659.25, 783.99, 880.00, 783.99,
            698.46, 659.25, 587.33, 523.25,
            587.33, 659.25, 698.46, 659.25
        )

        val christmasStarlightBass = doubleArrayOf(
            130.81, 130.81,
            110.00, 110.00,
            146.83, 146.83,
            130.81, 130.81
        )

        val (melody, bass) = when (MUSIC_VARIANT) {
            1 -> christmasDreams to christmasDreamsBass
            2 -> winterFireplace to winterFireplaceBass
            3 -> silentSnow to silentSnowBass
            4 -> candyChristmas to candyChristmasBass
            5 -> christmasStarlight to christmasStarlightBass
            else -> christmasDreams to christmasDreamsBass
        }

        // ==========================================
        // RELAXED CHRISTMAS SETTINGS
        // ==========================================

        val seconds = 16.0

        // Slow tempo: approximately 50 BPM.
        val beatSeconds = 2.0

        // Soft background volume.
        val melodyVolume = 0.040
        val bassVolume = 0.025
        val padVolume = 0.00
        val overtoneVolume = 0.000

        val count = (SAMPLE_RATE * seconds).toInt()

        val samples = ShortArray(count) { index ->

            val time = index.toDouble() / SAMPLE_RATE

            val eighth =
                ((time / (beatSeconds / 2.0)).toInt() % melody.size)

            val beat =
                ((time / beatSeconds).toInt() % bass.size)

            val melodyTime = time % (beatSeconds / 2.0)
            val bassTime = time % beatSeconds

            val melodyEnvelope =
                0.75 + 0.25 * sin(
                    PI * melodyTime / (beatSeconds / 2.0)
                )

            val bassEnvelope =
                0.80 + 0.20 * sin(
                    PI * bassTime / beatSeconds
                )

            // Soft bell-like main melody.
            val lead =
                sin(2.0 * PI * melody[eighth] * time) *
                        melodyVolume * melodyEnvelope

            // Gentle harmonic.
            val overtone =
                sin(2.0 * PI * melody[eighth] * 2.0 * time) *
                        overtoneVolume

            // Warm bass.
            val low =
                sin(2.0 * PI * bass[beat] * time) *
                        bassVolume * bassEnvelope

            // Warm background pad.
            val pad =
                sin(2.0 * PI * 261.63 * time) * padVolume

            // Fade at both ends.
            val edgeFade = minOf(
                1.0,
                time / 0.15,
                (seconds - time) / 0.15
            ).coerceAtLeast(0.0)

            ((lead + overtone + low + pad) *
                    edgeFade * Short.MAX_VALUE)
                .toInt()
                .coerceIn(
                    Short.MIN_VALUE.toInt(),
                    Short.MAX_VALUE.toInt()
                )
                .toShort()
        }

        return toWav(samples)
    }


    // ==========================================
    // WAV CONVERTER
    // ==========================================

    private fun toWav(samples: ShortArray): ByteArray {

        val dataSize = samples.size * 2
        val result = ByteArray(44 + dataSize)

        fun putAscii(offset: Int, value: String) {
            value.encodeToByteArray().forEachIndexed { i, byte ->
                result[offset + i] = byte
            }
        }

        fun putInt(offset: Int, value: Int) {
            repeat(4) { shift ->
                result[offset + shift] =
                    (value ushr (shift * 8)).toByte()
            }
        }

        fun putShort(offset: Int, value: Int) {
            result[offset] = value.toByte()
            result[offset + 1] = (value ushr 8).toByte()
        }

        putAscii(0, "RIFF")
        putInt(4, 36 + dataSize)
        putAscii(8, "WAVE")
        putAscii(12, "fmt ")
        putInt(16, 16)
        putShort(20, 1)
        putShort(22, 1)
        putInt(24, SAMPLE_RATE)
        putInt(28, SAMPLE_RATE * 2)
        putShort(32, 2)
        putShort(34, 16)
        putAscii(36, "data")
        putInt(40, dataSize)

        samples.forEachIndexed { index, sample ->
            val offset = 44 + index * 2

            result[offset] = sample.toInt().toByte()
            result[offset + 1] =
                (sample.toInt() ushr 8).toByte()
        }

        return result
    }
}

// ==========================================
// BASE64 ENCODER
// ==========================================

private object Base64 {

    private const val TABLE =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    fun encode(bytes: ByteArray): String {

        val output = StringBuilder(((bytes.size + 2) / 3) * 4)

        var index = 0

        while (index < bytes.size) {

            val a = bytes[index].toInt() and 0xFF

            val hasB = index + 1 < bytes.size
            val hasC = index + 2 < bytes.size

            val b =
                if (hasB) bytes[index + 1].toInt() and 0xFF else 0

            val c =
                if (hasC) bytes[index + 2].toInt() and 0xFF else 0

            output.append(TABLE[a ushr 2])

            output.append(
                TABLE[((a and 0x03) shl 4) or (b ushr 4)]
            )

            output.append(
                if (hasB) TABLE[((b and 0x0F) shl 2) or (c ushr 6)]
                else '='
            )

            output.append(
                if (hasC) TABLE[c and 0x3F] else '='
            )

            index += 3
        }

        return output.toString()
    }
}
