package pe.codelab.pikletter.platform

import kotlin.js.js

actual object PlatformAudioPlayer {
    private var music: dynamic = null

    actual fun playEffect(wavBase64: String) {
        val dataUri = "data:audio/wav;base64,$wavBase64"
        val audio: dynamic = js("new Audio(dataUri)")
        audio.volume = 0.22
        val promise: dynamic = audio.play()
        if (promise != null) promise.catch { _: dynamic -> Unit }
    }

    actual fun startMusic(wavBase64: String) {
        stopMusic()

        val dataUri = "data:audio/wav;base64,$wavBase64"
        music = js("new Audio(dataUri)")
        music.loop = true
        music.volume = 0.16

        val audio = music

        val promise: dynamic = audio.play()

        if (promise != null) {
            promise.catch {
                    _: dynamic ->

                // Browser autoplay fallback:
                // Start muted, then enable sound on first user interaction.
                audio.muted = true

                val mutedPromise: dynamic = audio.play()

                if (mutedPromise != null) {
                    mutedPromise.catch { _: dynamic -> Unit }
                }

                val enableSound: dynamic = js("""
                (function() {
                    const handler = function() {
                        if (audio && !audio.paused) {
                            audio.muted = false;
                        }

                        document.removeEventListener(
                            'pointerdown',
                            handler,
                            true
                        );

                        document.removeEventListener(
                            'keydown',
                            handler,
                            true
                        );
                    };

                    return handler;
                })()
            """)

                js("document.addEventListener('pointerdown', enableSound, true)")
                js("document.addEventListener('keydown', enableSound, true)")
            }
        }
    }

    actual fun stopMusic() {
        if (music != null) {
            music.pause()
            music.currentTime = 0
            music = null
        }
    }
}
