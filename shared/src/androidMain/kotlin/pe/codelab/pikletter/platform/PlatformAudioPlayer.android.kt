package pe.codelab.pikletter.platform

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Base64

actual object PlatformAudioPlayer {
    private var musicTrack: AudioTrack? = null
    private val lock = Any()

    actual fun playEffect(wavBase64: String) {
        val bytes = Base64.decode(wavBase64, Base64.DEFAULT)
        val track = createTrack(bytes) ?: return
        track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
            override fun onMarkerReached(audioTrack: AudioTrack) {
                try { audioTrack.stop() } catch (_: Exception) { }
                audioTrack.release()
            }
            override fun onPeriodicNotification(audioTrack: AudioTrack) = Unit
        })
        track.write(bytes, WAV_HEADER_SIZE, bytes.size - WAV_HEADER_SIZE, AudioTrack.WRITE_BLOCKING)
        track.setNotificationMarkerPosition((bytes.size - WAV_HEADER_SIZE) / 2)
        track.play()
    }

    actual fun startMusic(wavBase64: String) {
        stopMusic()
        val bytes = Base64.decode(wavBase64, Base64.DEFAULT)
        val track = createTrack(bytes) ?: return
        val frames = (bytes.size - WAV_HEADER_SIZE) / 2
        track.write(bytes, WAV_HEADER_SIZE, bytes.size - WAV_HEADER_SIZE, AudioTrack.WRITE_BLOCKING)
        if (track.setLoopPoints(0, frames, -1) == AudioTrack.SUCCESS) {
            synchronized(lock) { musicTrack = track }
            track.play()
        } else {
            track.release()
        }
    }

    actual fun stopMusic() {
        synchronized(lock) {
            musicTrack?.let { track ->
                try { track.pause(); track.flush(); track.stop() } catch (_: Exception) { }
                track.release()
            }
            musicTrack = null
        }
    }

    private fun createTrack(bytes: ByteArray): AudioTrack? {
        if (bytes.size <= WAV_HEADER_SIZE || bytes[0] != 'R'.code.toByte()) return null
        val sampleRate = readInt(bytes, 24)
        val channelMask = if (readShort(bytes, 22) == 2) AudioFormat.CHANNEL_OUT_STEREO else AudioFormat.CHANNEL_OUT_MONO
        val dataSize = bytes.size - WAV_HEADER_SIZE
        return try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(channelMask)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(dataSize)
                .build()
        } catch (_: Exception) {
            null
        }
    }

    private fun readInt(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 3].toInt() and 0xFF) shl 24)

    private fun readShort(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xFF) or ((bytes[offset + 1].toInt() and 0xFF) shl 8)

    private const val WAV_HEADER_SIZE = 44
}
