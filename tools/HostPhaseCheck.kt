/**
 * Host check — compile cung NavIndicatorGeometry.
 * Khong Android SDK. Chay: tools/host-check-miuix-phase.sh
 */
package io.chaldeaprjkt.gamespace.tools

import io.chaldeaprjkt.gamespace.ui.nav.NavIndicatorGeometry
import kotlin.math.abs
import kotlin.system.exitProcess

object HostPhaseCheck {
    private val fails = ArrayList<String>()

    private fun check(cond: Boolean, msg: String) {
        if (!cond) fails.add(msg)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // --- Nav geometry (source that) ---
        val colN = NavIndicatorGeometry.equalColumnWidthPx(floatArrayOf(72f, 80f), 48f)
        check(colN == 80f, "narrow equal col")
        val colL = NavIndicatorGeometry.equalColumnWidthPx(floatArrayOf(72f, 160f), 48f, 400f)
        check(colL == 160f, "large equal col")
        val colB = NavIndicatorGeometry.equalColumnWidthPx(floatArrayOf(72f, 160f), 48f, 200f)
        check(abs(colB - 100f) < 1e-3f, "bounded equal col")

        if (fails.isNotEmpty()) {
            println("FAIL")
            fails.forEach { println(" - $it") }
            exitProcess(1)
        }
        println("PASS HostPhaseCheck (NavIndicatorGeometry source)")
    }
}
