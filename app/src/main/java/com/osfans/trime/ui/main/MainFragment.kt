/*
 * SPDX-FileCopyrightText: 2015 - 2025 Rime community
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.osfans.trime.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import com.osfans.trime.R
import com.osfans.trime.ai.AiSettingsActivity
import com.osfans.trime.ui.common.PaddingPreferenceFragment
import com.osfans.trime.ui.setup.SetupActivity
import com.osfans.trime.util.addCategory
import com.osfans.trime.util.addPreference
import com.osfans.trime.util.navigateWithAnim

class MainFragment : PaddingPreferenceFragment() {
    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var setupPreference: Preference

    override fun onResume() {
        super.onResume()
        setupPreference.isVisible = SetupActivity.needsKeyboardSetup()
    }

    override fun onStart() {
        super.onStart()
        viewModel.enableTopOptionsMenu()
    }

    override fun onStop() {
        viewModel.disableTopOptionsMenu()
        super.onStop()
    }

    private fun PreferenceGroup.addDestinationPreference(
        @StringRes title: Int,
        @StringRes summary: Int,
        @DrawableRes icon: Int,
        route: NavigationRoute,
    ) {
        addPreference(title, summary, icon) {
            findNavController().navigateWithAnim(route)
        }
    }

    override fun onCreatePreferences(
        savedInstanceState: Bundle?,
        rootKey: String?,
    ) {
        preferenceScreen = preferenceManager.createPreferenceScreen(requireContext()).apply {
            setupPreference = Preference(context).apply {
                setTitle(R.string.setup__resume)
                setSummary(R.string.setup__resume_hint)
                setIcon(R.drawable.ic_baseline_keyboard_24)
                isVisible = SetupActivity.needsKeyboardSetup()
                setOnPreferenceClickListener {
                    startActivity(Intent(requireContext(), SetupActivity::class.java))
                    true
                }
            }
            addPreference(setupPreference)
            addCategory(R.string.settings_group_input) {
                isIconSpaceReserved = false
                addDestinationPreference(
                    R.string.virtual_keyboard,
                    R.string.settings_summary_keyboard,
                    R.drawable.ic_baseline_keyboard_24,
                    NavigationRoute.VirtualKeyboard,
                )
                addDestinationPreference(
                    R.string.schemata,
                    R.string.settings_summary_schemata,
                    R.drawable.ic_round_view_list_24,
                    NavigationRoute.SchemaList,
                )
                addDestinationPreference(
                    R.string.candidates_window,
                    R.string.settings_summary_candidates,
                    R.drawable.ic_baseline_list_alt_24,
                    NavigationRoute.CandidatesWindow,
                )
                addDestinationPreference(
                    R.string.user_dictionary,
                    R.string.settings_summary_dictionary,
                    R.drawable.ic_baseline_book_24,
                    NavigationRoute.UserDict,
                )
            }
            addCategory(R.string.settings_group_ai) {
                isIconSpaceReserved = false
                addPreference(R.string.ai_settings_entry, R.string.settings_summary_ai, R.drawable.ic_ai_settings) {
                    startActivity(Intent(requireContext(), AiSettingsActivity::class.java))
                }
            }
            addCategory(R.string.settings_group_appearance_tools) {
                isIconSpaceReserved = false
                addDestinationPreference(
                    R.string.theme,
                    R.string.settings_summary_theme,
                    R.drawable.ic_baseline_color_lens_24,
                    NavigationRoute.Theme,
                )
                addDestinationPreference(
                    R.string.clipboard,
                    R.string.settings_summary_clipboard,
                    R.drawable.ic_clipboard_24,
                    NavigationRoute.Clipboard,
                )
            }
            addCategory(R.string.settings_group_app_data) {
                isIconSpaceReserved = false
                addDestinationPreference(
                    R.string.general,
                    R.string.settings_summary_general,
                    R.drawable.ic_baseline_tune_24,
                    NavigationRoute.General,
                )
                addDestinationPreference(
                    R.string.profile,
                    R.string.settings_summary_profile,
                    R.drawable.ic_baseline_snippet_folder_24,
                    NavigationRoute.Profile,
                )
                addDestinationPreference(
                    R.string.advanced,
                    R.string.settings_summary_advanced,
                    R.drawable.ic_baseline_more_horiz_24,
                    NavigationRoute.Advanced,
                )
            }
        }
    }
}
