/*
 * SPDX-FileCopyrightText: 2015 - 2026 Rime community
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.osfans.trime.ui.setup

import androidx.annotation.StringRes
import com.osfans.trime.R
import com.osfans.trime.util.InputMethodUtils

internal enum class SetupPage(
    @StringRes val progress: Int,
    @StringRes val title: Int,
    @StringRes val hint: Int,
    @StringRes val action: Int,
    @StringRes val secondaryAction: Int = R.string.setup__skip,
) {
    Enable(
        R.string.setup__step_one,
        R.string.setup__enable_ime,
        R.string.setup__enable_ime_hint,
        R.string.setup__open_system_settings,
    ),
    Select(
        R.string.setup__step_two,
        R.string.setup__select_ime,
        R.string.setup__select_ime_hint,
        R.string.setup__open_keyboard_picker,
    ),
    Ready(
        R.string.setup__complete,
        R.string.setup__ready_title,
        R.string.setup__ready_hint,
        R.string.setup__try_input,
        R.string.setup__open_app_settings,
    ),
    ;

    companion object {
        fun current() = when {
            !InputMethodUtils.checkIsTrimeEnabled() -> Enable
            !InputMethodUtils.checkIsTrimeSelected() -> Select
            else -> Ready
        }
    }
}
