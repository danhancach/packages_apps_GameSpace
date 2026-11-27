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
package io.chaldeaprjkt.gamespace.ui.overscroll

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import java.util.WeakHashMap

/** Tracks preference lists so the pager can stop child flings on horizontal takeover. */
object PreferenceScrollCoordinator {
    private val attached = WeakHashMap<RecyclerView, View.OnAttachStateChangeListener>()

    fun attach(list: RecyclerView) {
        if (attached.containsKey(list)) return
        list.isNestedScrollingEnabled = true
        list.clipChildren = true
        val listener = object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = Unit
            override fun onViewDetachedFromWindow(v: View) {
                detach(v as RecyclerView)
            }
        }
        attached[list] = listener
        list.addOnAttachStateChangeListener(listener)
    }

    fun detach(list: RecyclerView) {
        val listener = attached.remove(list) ?: return
        list.removeOnAttachStateChangeListener(listener)
    }

    fun stopChildScrolls() {
        for (list in attached.keys.toList()) {
            list.stopScroll()
        }
    }
}
