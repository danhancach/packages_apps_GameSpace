/*
 * Copyright (C) 2026 danhancach
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.chaldeaprjkt.gamespace.gamebar.brightness

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.SystemClock
import android.view.Display
import io.chaldeaprjkt.gamespace.data.AppSettings
import io.chaldeaprjkt.gamespace.data.GameSession
import io.chaldeaprjkt.gamespace.data.SystemSettings
import kotlin.math.abs

// Lop boc doc lap ghi nho va ap dung lai do sang chinh thu cong giua cac phien game
class ManualBrightnessController(
    private val context: Context,
    private val appSettings: AppSettings,
    private val systemSettings: SystemSettings,
    private val session: GameSession,
) {

    private val displayManager by lazy { context.getSystemService(DisplayManager::class.java) }

    private var sessionActive = false
    private var listenerRegistered = false
    private var lastKnownBrightness: Float? = null
    private var suppressUntilUptimeMs = 0L

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = Unit

        override fun onDisplayRemoved(displayId: Int) = Unit

        override fun onDisplayChanged(displayId: Int) {
            if (displayId != Display.DEFAULT_DISPLAY || !sessionActive || !isEnabled()) return
            // Bo qua su kien vong lai va nhip ALS ton du khi vua chuyen sang che do thu cong
            if (SystemClock.uptimeMillis() < suppressUntilUptimeMs) return
            // Bo qua neu nguoi dung tu bat lai do sang tu dong trong luc choi game
            if (systemSettings.autoBrightness) return
            val defaultDisplay = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
            if (defaultDisplay?.state != Display.STATE_ON) return

            val current = systemSettings.brightness ?: return
            val last = lastKnownBrightness
            if (last == null) {
                lastKnownBrightness = current
                return
            }
            if (abs(current - last) < BRIGHTNESS_EPSILON) return

            lastKnownBrightness = current
            appSettings.savedManualBrightness = current
            session.markBrightnessModified()
        }
    }

    fun isEnabled(): Boolean = appSettings.noAutoBrightness && appSettings.rememberManualBrightness

    fun onSessionStart() {
        stopListening()
        sessionActive = true
        if (!isEnabled()) return

        val saved = appSettings.savedManualBrightness
        if (saved != null) {
            systemSettings.brightness = saved
            armBaseline(systemSettings.brightness ?: saved)
            session.markBrightnessModified()
        } else {
            armBaseline(systemSettings.brightness)
        }

        startListening()
    }

    fun onSessionStop() {
        sessionActive = false
        stopListening()
        lastKnownBrightness = null
        suppressUntilUptimeMs = 0L
    }

    fun onPreferenceChanged() {
        if (!sessionActive) return
        if (isEnabled()) {
            if (!listenerRegistered) {
                armBaseline(systemSettings.brightness)
                startListening()
            }
        } else {
            stopListening()
        }
    }

    private fun armBaseline(value: Float?) {
        lastKnownBrightness = value
        suppressUntilUptimeMs = SystemClock.uptimeMillis() + SELF_APPLY_GRACE_MS
    }

    private fun startListening() {
        if (listenerRegistered) return
        val dm = displayManager ?: return
        dm.registerDisplayListener(
            context.mainExecutor,
            DisplayManager.EVENT_TYPE_DISPLAY_BRIGHTNESS,
            displayListener,
        )
        listenerRegistered = true
    }

    private fun stopListening() {
        if (!listenerRegistered) return
        displayManager?.unregisterDisplayListener(displayListener)
        listenerRegistered = false
    }

    companion object {
        private const val BRIGHTNESS_EPSILON = 0.002f
        private const val SELF_APPLY_GRACE_MS = 300L
    }
}
