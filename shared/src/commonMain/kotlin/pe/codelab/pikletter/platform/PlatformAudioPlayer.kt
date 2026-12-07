package pe.codelab.pikletter.platform

/** Small platform adapter. Audio is synthesized locally; no network or extra assets are required. */
expect object PlatformAudioPlayer {
    fun playEffect(wavBase64: String)
    fun startMusic(wavBase64: String)
    fun stopMusic()
}
