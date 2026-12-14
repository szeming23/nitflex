package com.nitflex.app.ui

import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.nitflex.app.R
import com.nitflex.app.databinding.DialogSubtitleTimingBinding
import com.nitflex.app.utils.SubtitleTimingStore
import java.util.Locale

/**
 * Bottom sheet to adjust subtitle timing (sync offset) for the title being played.
 *
 * A positive offset delays the subtitles, a negative one makes them appear earlier. The value is
 * persisted per title via [SubtitleTimingStore] and nudged in 0.25 s / 1 s steps within
 * [SubtitleTimingStore.MIN_OFFSET_MS]..[SubtitleTimingStore.MAX_OFFSET_MS].
 *
 * Applying an offset re-loads the subtitle track, so taps are debounced: the readout updates
 * instantly, but [onOffsetChanged] only fires once the user stops tapping. "Reset" clears the
 * offset and applies immediately. All buttons are focusable so the sheet is usable on TV too.
 */
class SubtitleTimingMobileDialog(
    context: Context,
    private val storeKey: String,
    private val videoTitle: String,
    private val onOffsetChanged: (offsetMs: Int) -> Unit,
) : BottomSheetDialog(context) {

    private val binding = DialogSubtitleTimingBinding.inflate(LayoutInflater.from(context))

    private val handler = Handler(Looper.getMainLooper())
    private var pendingApply: Runnable? = null

    private var offsetMs: Int = SubtitleTimingStore.get(storeKey)

    init {
        setContentView(binding.root)

        findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            ?.setBackgroundColor(Color.TRANSPARENT)

        binding.tvSubtitleTimingShow.text = videoTitle
        renderValue()

        binding.btnSubtitleTimingMinusLarge.setOnClickListener { nudge(-STEP_LARGE_MS) }
        binding.btnSubtitleTimingMinus.setOnClickListener { nudge(-STEP_SMALL_MS) }
        binding.btnSubtitleTimingPlus.setOnClickListener { nudge(STEP_SMALL_MS) }
        binding.btnSubtitleTimingPlusLarge.setOnClickListener { nudge(STEP_LARGE_MS) }

        binding.btnSubtitleTimingReset.setOnClickListener {
            pendingApply?.let { handler.removeCallbacks(it) }
            offsetMs = 0
            SubtitleTimingStore.set(storeKey, 0)
            renderValue()
            onOffsetChanged(0)
        }
    }

    private fun nudge(deltaMs: Int) {
        val next = (offsetMs + deltaMs)
            .coerceIn(SubtitleTimingStore.MIN_OFFSET_MS, SubtitleTimingStore.MAX_OFFSET_MS)
        if (next == offsetMs) return
        offsetMs = next
        SubtitleTimingStore.set(storeKey, offsetMs)
        renderValue()
        scheduleApply()
    }

    private fun scheduleApply() {
        pendingApply?.let { handler.removeCallbacks(it) }
        val apply = Runnable { onOffsetChanged(offsetMs) }
        pendingApply = apply
        handler.postDelayed(apply, APPLY_DEBOUNCE_MS)
    }

    private fun renderValue() {
        val seconds = offsetMs / 1000.0
        binding.tvSubtitleTimingValue.text = if (offsetMs == 0) {
            context.getString(R.string.subtitle_timing_value_zero)
        } else {
            String.format(Locale.US, "%+.2f s", seconds)
        }
    }

    override fun dismiss() {
        // Make sure a pending nudge is applied before the sheet goes away.
        pendingApply?.let {
            handler.removeCallbacks(it)
            pendingApply = null
            it.run()
        }
        super.dismiss()
    }

    private companion object {
        const val STEP_SMALL_MS = 250
        const val STEP_LARGE_MS = 1000
        const val APPLY_DEBOUNCE_MS = 350L
    }
}
