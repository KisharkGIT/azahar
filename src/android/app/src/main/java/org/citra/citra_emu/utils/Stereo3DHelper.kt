// Copyright 2026 Citra Emulator Project / Azahar Emulator Project
// Licensed under GPLv3 or any later version
// Refer to the LICENSE.txt file included.

package org.citra.citra_emu.utils

import android.widget.Toast
import org.citra.citra_emu.CitraApplication
import org.citra.citra_emu.NativeLibrary
import org.citra.citra_emu.R
import org.citra.citra_emu.features.settings.model.CitraSettings
import org.citra.citra_emu.features.settings.model.IntSetting
import org.citra.citra_emu.features.settings.utils.SettingsFile

/**
 * Hotkeys that work like the 3DS's 3D slider while a game is running.
 *
 * Games read the slider continuously and the HID service feeds them the Depth setting on every
 * pad update, so a new depth takes effect immediately after [NativeLibrary.reloadSettings].
 */
object Stereo3DHelper {
    /** Same step as the desktop "Increase/Decrease 3D Factor" hotkeys. */
    private const val STEP = 5
    private const val MAX_DEPTH = 255
    private const val FALLBACK_DEPTH = 100

    /** Depth to restore when 3D is toggled back on. */
    private var lastDepth = 0
    private var toast: Toast? = null

    private fun currentDepth(): Int =
        CitraSettings.activeSettings.get(IntSetting.STEREOSCOPIC_3D_DEPTH)

    /** Like flicking the 3D slider all the way down and back up again. */
    fun toggle() {
        val depth = currentDepth()
        if (depth > 0) {
            lastDepth = depth
            setDepth(0)
        } else {
            setDepth(if (lastDepth > 0) lastDepth else FALLBACK_DEPTH)
        }
    }

    fun increase() = setDepth(step(currentDepth(), up = true))

    fun decrease() = setDepth(step(currentDepth(), up = false))

    /** Moves to the next multiple of [STEP], matching the desktop hotkeys. */
    private fun step(depth: Int, up: Boolean): Int {
        val rem = depth % STEP
        val next = when {
            up -> depth + STEP - rem
            rem != 0 -> depth - rem
            else -> depth - STEP
        }
        return next.coerceIn(0, MAX_DEPTH)
    }

    private fun setDepth(depth: Int) {
        CitraSettings.activeSettings.setByCurrentState(IntSetting.STEREOSCOPIC_3D_DEPTH, depth)
        SettingsFile.saveSetting(IntSetting.STEREOSCOPIC_3D_DEPTH, CitraSettings.activeSettings)
        NativeLibrary.reloadSettings()
        if (depth > 0) lastDepth = depth

        val context = CitraApplication.appContext
        val message = if (depth == 0) {
            context.getString(R.string.stereo_3d_off_toast)
        } else {
            context.getString(R.string.stereo_3d_depth_toast, depth)
        }
        toast?.cancel()
        toast = Toast.makeText(context, message, Toast.LENGTH_SHORT).also { it.show() }
    }
}
