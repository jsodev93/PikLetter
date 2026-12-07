package pe.codelab.pikletter.platform

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

actual object PlatformAudioPlayer {
    actual fun playEffect(wavBase64: String) = playEffectInBrowser(wavBase64)
    actual fun startMusic(wavBase64: String) = startMusicInBrowser(wavBase64)
    actual fun stopMusic() = stopMusicInBrowser()
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun playEffectInBrowser(base64: String): Unit = js("""{
    const audio = new Audio("data:audio/wav;base64," + base64);
    audio.volume = 0.22;
    const result = audio.play();
    if (result && result.catch) result.catch(() => {});
}""")

@OptIn(ExperimentalWasmJsInterop::class)
private fun startMusicInBrowser(base64: String): Unit = js("""{
    if (globalThis.__pixelRushMusic) {
        globalThis.__pixelRushMusic.pause();
        globalThis.__pixelRushMusic.currentTime = 0;
    }

    const audio = new Audio("data:audio/wav;base64," + base64);

    audio.loop = true;
    audio.volume = 0.16;

    globalThis.__pixelRushMusic = audio;

    const start = audio.play();

    if (start && start.catch) {
        start.catch(() => {
            // Browsers may block autoplay with sound.
            // Retry muted, then unmute on first interaction.
            audio.muted = true;

            const mutedStart = audio.play();

            if (mutedStart && mutedStart.catch) {
                mutedStart.catch(() => {});
            }

            const enableSound = () => {
                if (globalThis.__pixelRushMusic === audio && !audio.paused) {
                    audio.muted = false;
                }

                document.removeEventListener(
                    "pointerdown",
                    enableSound,
                    true
                );

                document.removeEventListener(
                    "keydown",
                    enableSound,
                    true
                );
            };

            document.addEventListener("pointerdown", enableSound, true);
            document.addEventListener("keydown", enableSound, true);
        });
    }
}""")

@OptIn(ExperimentalWasmJsInterop::class)
private fun stopMusicInBrowser(): Unit = js("""{
    const audio = globalThis.__pixelRushMusic;
    if (audio) {
        audio.pause();
        audio.currentTime = 0;
        globalThis.__pixelRushMusic = null;
    }
}""")
