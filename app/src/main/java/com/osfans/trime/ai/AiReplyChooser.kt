// SPDX-License-Identifier: GPL-3.0-or-later
package com.osfans.trime.ai

import android.app.AlertDialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import com.osfans.trime.R
import com.osfans.trime.databinding.AiReplyChoiceBinding

/** One chooser layout for replies shown by the IME and by the transparent result host. */
internal object AiReplyChooser {
    fun create(context: Context): AlertDialog {
        val builder = AiUiStyle.dialog(context)
        return builder.setCustomTitle(header(builder.context))
            .setItems(emptyArray<String>(), null)
            .setPositiveButton("再次生成", null)
            .setNeutralButton("取消AI回复", null)
            .setNegativeButton("关闭", null)
            .create()
    }

    fun render(dialog: AlertDialog, state: CaptureState) {
        val context = dialog.context
        val sheet = ColorUtils.blendARGB(AiUiStyle.background, AiUiStyle.surface, 0.58f)
        dialog.window?.setBackgroundDrawable(rounded(context, sheet, 20))
        val rows = state.suggestions.ifEmpty { listOf(state.message.ifBlank { "请重新点击会意一下" }) }
        dialog.listView.apply {
            divider = null
            setPaddingRelative(dp(context, 16), 0, dp(context, 16), 0)
            clipToPadding = false
            adapter = RepliesAdapter(context, rows, state.suggestions.isNotEmpty(), state.isInProgress)
        }
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).apply {
            text = if (state.isInProgress) "查看进度" else "再次生成"
            isVisible = state.isInProgress || AiEvents.canRegenerate(state)
            val tone = ColorUtils.blendARGB(sheet, AiUiStyle.accent, 0.10f)
            val labelColor = AiUiStyle.accent.takeIf { ColorUtils.calculateContrast(it, tone) >= 4.5 } ?: AiUiStyle.text
            background = ripple(context, tone, labelColor, 10)
            setPaddingRelative(dp(context, 14), 0, dp(context, 14), 0)
            setTextColor(labelColor)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).isVisible =
            state.isInProgress && AiQuickCapture.isSupported && AiAccessibilityCaptureService.ownsRequest(state.requestId)
    }

    private fun header(context: Context) = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPaddingRelative(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 7))
        val accent = AiUiStyle.accent
        val iconFill = ColorUtils.blendARGB(AiUiStyle.surface, accent, 0.12f)
        val icon = ImageView(context).apply {
            setImageResource(R.drawable.ic_huiyi_reply)
            imageTintList = ColorStateList.valueOf(accent)
            background = rounded(context, iconFill, 10)
            scaleType = ImageView.ScaleType.FIT_CENTER
            val inset = dp(context, 6)
            setPadding(inset, inset, inset, inset)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        addView(icon, LinearLayout.LayoutParams(dp(context, 32), dp(context, 32)))
        val title = TextView(context).apply {
            text = "AI回复"
            textSize = 19f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(AiUiStyle.text)
            ViewCompat.setAccessibilityHeading(this, true)
        }
        addView(
            title,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(context, 9)
            },
        )
    }

    private class RepliesAdapter(
        context: Context,
        replies: List<String>,
        private val selectable: Boolean,
        private val loading: Boolean,
    ) : ArrayAdapter<String>(context, R.layout.ai_reply_choice, replies) {
        override fun areAllItemsEnabled() = selectable

        override fun isEnabled(position: Int) = selectable

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val row = if (convertView == null) {
                AiReplyChoiceBinding.inflate(LayoutInflater.from(context), parent, false)
            } else {
                AiReplyChoiceBinding.bind(convertView)
            }
            row.replyText.text = getItem(position)
            row.replyText.setTextColor(if (selectable) AiUiStyle.text else AiUiStyle.secondary)
            row.insertArrow.isVisible = selectable
            row.insertArrow.imageTintList = ColorStateList.valueOf(AiUiStyle.secondary)
            row.replyProgress.isVisible = loading
            row.replyProgress.indeterminateTintList = ColorStateList.valueOf(AiUiStyle.accent)
            if (selectable) {
                val face = rounded(context, AiUiStyle.surface, 12).apply {
                    setStroke(dp(context, 1), ColorUtils.setAlphaComponent(AiUiStyle.text, 18))
                }
                row.replyCard.background = RippleDrawable(
                    ColorStateList.valueOf(ColorUtils.setAlphaComponent(AiUiStyle.accent, 28)),
                    face,
                    null,
                )
            }
            return row.root
        }
    }

    private fun dp(context: Context, value: Int) = AiUiStyle.dp(context, value)

    private fun rounded(context: Context, fill: Int, radius: Int) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(context, radius).toFloat()
    }

    private fun ripple(context: Context, fill: Int, color: Int, radius: Int) = RippleDrawable(
        ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 28)),
        rounded(context, fill, radius),
        null,
    )
}
