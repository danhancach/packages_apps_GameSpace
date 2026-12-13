package io.chaldeaprjkt.gamespace.data

import android.content.Context
import android.database.ContentObserver
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.provider.Settings
import android.util.Log

// Day danh sach app GameSpace xuong AudioFlinger de skip Dolby/DSEE/360 theo package
object GameAudioPolicy {
    private const val TAG = "GameAudioPolicy"
    private const val GAME_LIST_KEY = "gamespace_game_list"
    private const val AUDIO_PARAM_KEY = "somc-gamespace-apps"

    private var registered = false

    fun init(context: Context) {
        val appContext = context.applicationContext ?: context
        if (!registered) {
            registered = true
            val uri = Settings.System.getUriFor(GAME_LIST_KEY)
            if (uri != null) {
                try {
                    val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                        override fun onChange(selfChange: Boolean) {
                            push(appContext)
                        }
                    }
                    appContext.contentResolver.registerContentObserver(
                        uri, false, observer, UserHandle.USER_CURRENT
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "khong dang ky duoc observer $GAME_LIST_KEY: ${e.message}")
                }
            }
        }
        push(appContext)
    }

    fun push(context: Context) {
        val appContext = context.applicationContext ?: context
        try {
            val raw = Settings.System.getStringForUser(
                appContext.contentResolver,
                GAME_LIST_KEY,
                UserHandle.USER_CURRENT
            ) ?: ""
            val csv = raw.split(";")
                .map { it.substringBefore("=").trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .joinToString(",")
            val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (audioManager == null) {
                Log.w(TAG, "khong lay duoc AudioManager")
                return
            }
            audioManager.setParameters("$AUDIO_PARAM_KEY=$csv")
            Log.i(TAG, "da day $AUDIO_PARAM_KEY=$csv")
        } catch (e: Exception) {
            Log.w(TAG, "khong day duoc $AUDIO_PARAM_KEY: ${e.message}")
        }
    }
}
