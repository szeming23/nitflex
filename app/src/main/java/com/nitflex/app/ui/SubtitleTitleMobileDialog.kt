package com.nitflex.app.ui

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.nitflex.app.R
import com.nitflex.app.databinding.DialogSubtitleTitleMobileBinding
import com.nitflex.app.utils.SubtitleTitleStore

/**
 * Bottom sheet to set a custom title used when searching subtitle sources for a movie or show.
 *
 * Useful when the real title (special characters, localized/anime names) doesn't match
 * OpenSubtitles / SubDL. The value is persisted per title via [SubtitleTitleStore]. "Reset"
 * clears the override and restores the original title so the user can see what was searched.
 */
class SubtitleTitleMobileDialog(
    context: Context,
    private val storeKey: String,
    private val originalTitle: String,
) : BottomSheetDialog(context) {

    private val binding = DialogSubtitleTitleMobileBinding.inflate(LayoutInflater.from(context))

    init {
        setContentView(binding.root)

        findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            ?.setBackgroundColor(Color.TRANSPARENT)

        binding.tvSubtitleTitleShow.text = originalTitle
        binding.tvSubtitleTitleOriginal.text =
            context.getString(R.string.subtitle_title_original, originalTitle)

        // Prefill with the saved override, or the original title when none is set.
        val existing = SubtitleTitleStore.get(storeKey)
        binding.etSubtitleTitle.setText(existing ?: originalTitle)
        binding.etSubtitleTitle.setSelection(binding.etSubtitleTitle.text?.length ?: 0)

        binding.btnSubtitleTitleSave.setOnClickListener {
            val text = binding.etSubtitleTitle.text?.toString()?.trim().orEmpty()
            // Saving the original title (or nothing) is the same as having no override.
            if (text.isBlank() || text.equals(originalTitle, ignoreCase = true)) {
                SubtitleTitleStore.clear(storeKey)
            } else {
                SubtitleTitleStore.set(storeKey, text)
            }
            Toast.makeText(context, R.string.subtitle_title_saved, Toast.LENGTH_SHORT).show()
            dismiss()
        }

        binding.btnSubtitleTitleReset.setOnClickListener {
            SubtitleTitleStore.clear(storeKey)
            binding.etSubtitleTitle.setText(originalTitle)
            binding.etSubtitleTitle.setSelection(binding.etSubtitleTitle.text?.length ?: 0)
            Toast.makeText(context, R.string.subtitle_title_reset_done, Toast.LENGTH_SHORT).show()
        }
    }
}
