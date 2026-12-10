/*
 * SPDX-FileCopyrightText: 2015 - 2026 Rime community
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.osfans.trime.ui.setup

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.osfans.trime.data.prefs.AppPrefs
import com.osfans.trime.databinding.ActivitySetupBinding
import com.osfans.trime.ui.main.MainActivity
import com.osfans.trime.util.InputMethodUtils
import com.osfans.trime.util.startActivity

class SetupActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySetupBinding
    private var displayedPage: SetupPage? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySetupBinding.inflate(layoutInflater)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val safeArea = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(safeArea.left, safeArea.top, safeArea.right, safeArea.bottom)
            insets
        }
        setContentView(binding.root)
        binding.actionButton.setOnClickListener {
            val currentPage = SetupPage.current()
            if (currentPage != displayedPage) {
                updatePage()
                return@setOnClickListener
            }
            when (currentPage) {
                SetupPage.Enable -> InputMethodUtils.showImeEnablerActivity(this)
                SetupPage.Select -> InputMethodUtils.showImePicker()
                SetupPage.Ready -> openSettings(tryInput = true)
            }
        }
        binding.secondaryButton.setOnClickListener { openSettings(tryInput = false) }
    }

    override fun onResume() {
        super.onResume()
        updatePage()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) updatePage()
    }

    private fun updatePage() {
        val page = SetupPage.current()
        if (page == displayedPage) return
        displayedPage = page
        binding.stepText.setText(page.progress)
        binding.titleText.setText(page.title)
        binding.hintText.setText(page.hint)
        binding.actionButton.setText(page.action)
        binding.secondaryButton.setText(page.secondaryAction)
    }

    private fun openSettings(tryInput: Boolean) {
        AppPrefs.defaultInstance().internal.setupAcknowledged.setValue(true)
        startActivity<MainActivity> {
            if (tryInput) action = MainActivity.ACTION_TRY_INPUT
        }
        finish()
    }

    companion object {
        fun needsKeyboardSetup() = SetupPage.current() != SetupPage.Ready

        fun shouldShowUp() = !AppPrefs.defaultInstance().internal.setupAcknowledged.getValue() && needsKeyboardSetup()
    }
}
