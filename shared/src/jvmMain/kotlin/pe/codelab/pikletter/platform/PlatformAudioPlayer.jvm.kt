package pe.codelab.pikletter.platform

import java.io.ByteArrayInputStream
import java.util.Base64
import javax.sound.sampled.AudioInputStream
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.LineEvent

actual object PlatformAudioPlayer {
    private var musicClip: Clip? = null

    actual fun playEffect(wavBase64: String) {
        val clip = createClip(wavBase64) ?: return
        clip.addLineListener { event ->
            if (event.type == LineEvent.Type.STOP) {
                clip.close()
            }
        }
        clip.start()
    }

    actual fun startMusic(wavBase64: String) {
        stopMusic()
        musicClip = createClip(wavBase64)?.also { clip ->
            clip.loop(Clip.LOOP_CONTINUOUSLY)
            clip.start()
        }
    }

    actual fun stopMusic() {
        musicClip?.let { clip ->
            try { clip.stop(); clip.flush() } catch (_: Exception) { }
            clip.close()
        }
        musicClip = null
    }

    private fun createClip(encoded: String): Clip? = try {
        val bytes = Base64.getDecoder().decode(encoded)
        val stream: AudioInputStream = AudioSystem.getAudioInputStream(ByteArrayInputStream(bytes))
        AudioSystem.getClip().also { it.open(stream); stream.close() }
    } catch (_: Exception) {
        null
    }
}
