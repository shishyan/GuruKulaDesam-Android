package org.gurukuladesam.app

import android.app.Application
import org.gurukuladesam.app.data.prefs.AppPrefs
import org.gurukuladesam.app.data.repo.GkdRepository
import org.gurukuladesam.app.player.AudioPlayerController
import org.gurukuladesam.app.util.GkdSpeechHelper

class GkdApplication : Application() {
    lateinit var repository: GkdRepository
        private set
    lateinit var prefs: AppPrefs
        private set
    lateinit var audioPlayer: AudioPlayerController
        private set
    lateinit var speechHelper: GkdSpeechHelper
        private set

    override fun onCreate() {
        super.onCreate()
        repository = GkdRepository(this)
        prefs = AppPrefs(this)
        audioPlayer = AudioPlayerController(this)
        speechHelper = GkdSpeechHelper(this)
    }

    override fun onTerminate() {
        speechHelper.shutdown()
        super.onTerminate()
    }
}
