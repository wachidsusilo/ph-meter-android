package com.titon.phmeter.view

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.Guideline
import com.titon.phmeter.R

class Switch(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs) {

    private val mContainer = ConstraintLayout(context)
    private val mThumb = AppCompatImageView(context)
    private val mGuideTop = Guideline(context)
    private val mGuideBottom = Guideline(context)

    private var mOnCheckedChange: (isChecked: Boolean) -> Unit = {}

    var isChecked: Boolean = false
        set(value) {
            field = value
            mThumb.post {
                if (value) {
                    mThumb.animate()
                        .setDuration(100)
                        .translationX(mContainer.measuredWidth - mContainer.measuredWidth * 0.03125f - mThumb.measuredWidth)
                        .withEndAction {
                            if (!disabled) {
                                mContainer.setBackgroundResource(R.drawable.ic_switch_bg_on)
                            }
                        }
                } else {
                    mThumb.animate()
                        .setDuration(100)
                        .translationX(mContainer.measuredWidth * 0.03125f)
                        .withEndAction {
                            if (!disabled) {
                                mContainer.setBackgroundResource(R.drawable.ic_switch_bg_disabled)
                            }
                        }
                }
            }
        }

    var disabled: Boolean = false
        set(value) {
            field = value
            if (value) {
                mContainer.setBackgroundResource(R.drawable.ic_switch_bg_disabled)
            } else {
                isChecked = isChecked
            }
        }

    var isUserInputEnabled = true

    init {
        mGuideTop.apply {
            id = generateViewId()
            layoutParams =
                LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    orientation = LayoutParams.HORIZONTAL
                    guidePercent = 0.0625f
                }
        }

        mGuideBottom.apply {
            id = generateViewId()
            layoutParams =
                LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    orientation = LayoutParams.HORIZONTAL
                    guidePercent = 0.9375f
                }
        }

        mThumb.apply {
            id = generateViewId()
            layoutParams = LayoutParams(0, 0).apply {
                dimensionRatio = "W,1:1"
                topToBottom = mGuideTop.id
                bottomToTop = mGuideBottom.id
                startToStart = LayoutParams.PARENT_ID
            }
            setImageResource(R.drawable.ic_switch_thumb)
        }

        mContainer.apply {
            id = generateViewId()
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 0).apply {
                dimensionRatio = "H,2:1"
                topToTop = LayoutParams.PARENT_ID
            }

            setOnClickListener {
                if (!disabled && isUserInputEnabled) {
                    isChecked = !isChecked
                    mOnCheckedChange(isChecked)
                }
            }

            addView(mGuideTop)
            addView(mGuideBottom)
            addView(mThumb)
        }

        addView(mContainer)

        context.obtainStyledAttributes(attrs, R.styleable.Switch).apply {
            try {
                isChecked = getBoolean(R.styleable.Switch_checked, false)
                disabled = getBoolean(R.styleable.Switch_disabled, false)
            } finally {
                recycle()
            }
        }
    }

    fun setOnCheckedChangeListener(listener: (isChecked: Boolean) -> Unit) {
        mOnCheckedChange = listener
    }

}