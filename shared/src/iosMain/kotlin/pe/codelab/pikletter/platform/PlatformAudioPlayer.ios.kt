package pe.codelab.pikletter.platform

import platform.AVFAudio.AVAudioPlayer
import platform.Foundation.NSData

actual object PlatformAudioPlayer {
    private var musicPlayer: AVAudioPlayer? = null
    private var effectPlayer: AVAudioPlayer? = null

    actual fun playEffect(wavBase64: String) {
        effectPlayer = makePlayer(wavBase64)?.also { player ->
            player.volume = 0.22f
            player.prepareToPlay()
            player.play()
        }
    }

    actual fun startMusic(wavBase64: String) {
        stopMusic()
        musicPlayer = makePlayer(wavBase64)?.also { player ->
            player.numberOfLoops = -1
            player.volume = 0.16f
            player.prepareToPlay()
            player.play()
        }
    }

    actual fun stopMusic() {
        musicPlayer?.stop()
        musicPlayer = null
    }

    private fun makePlayer(encoded: String): AVAudioPlayer? {
        val data = NSData.create(base64EncodedString = encoded, options = 0uL) ?: return null
        return AVAudioPlayer(data = data, error = null)
    }
}
