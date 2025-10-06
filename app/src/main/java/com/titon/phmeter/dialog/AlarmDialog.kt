package com.titon.phmeter.dialog

import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.Window
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatDialog
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.activityViewModels
import com.titon.phmeter.R
import com.titon.phmeter.database.MainViewModel
import com.titon.phmeter.databinding.DialogAlarmBinding
import com.titon.phmeter.model.Alarm
import com.titon.phmeter.model.Sensor
import com.titon.phmeter.utility.scaleOnClick

class AlarmDialog(
    alarm: Alarm,
    isEditing: Boolean,
    onSave: (value: Alarm) -> Unit = {},
    onDelete: (value: Alarm) -> Unit = {},
    onDismiss: () -> Unit = {}
) : AppCompatDialogFragment() {

    private var mAlarm = alarm.copy()
    private val mIsEditing = isEditing
    private var mSensor: Sensor? = null
    private val mOnDelete = onDelete
    private val mOnSave = onSave
    private val mOnDismiss = onDismiss

    private lateinit var mBinding: DialogAlarmBinding

    private val mMainViewModel by activityViewModels<MainViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dialog?.window?.requestFeature(Window.FEATURE_NO_TITLE)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return object : AppCompatDialog(requireContext(), R.style.Theme_PHMeter_Fullscreen) {
            init {
                onBackPressedDispatcher.addCallback {
                    dialog?.window?.decorView?.let {
                        it.animate()
                            .setDuration(200)
                            .translationX(it.measuredWidth.toFloat())
                            .withEndAction {
                                dismiss()
                            }
                    }
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.apply {
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            statusBarColor = Color.TRANSPARENT
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        mOnDismiss()
    }

    override fun dismiss() {
        dialog?.window?.decorView?.let {
            it.animate()
                .setDuration(200)
                .translationX(it.measuredWidth.toFloat())
                .withEndAction {
                    super.dismiss()
                }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = DialogAlarmBinding.inflate(inflater, container, false)

        dialog?.window?.decorView?.let {
            it.viewTreeObserver.addOnGlobalLayoutListener(object :
                ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    it.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    it.translationX = it.measuredWidth.toFloat()
                    it.post {
                        it.animate()
                            .setDuration(200)
                            .translationX(0f)
                    }
                }
            })
        }

        mBinding.llHeader.apply {
            val insets = WindowInsetsCompat
                .toWindowInsetsCompat(requireActivity().window.decorView.rootWindowInsets)
                .getInsets(WindowInsetsCompat.Type.statusBars())

            val params = (layoutParams as ViewGroup.MarginLayoutParams).apply {
                topMargin = insets.top
            }
            layoutParams = params
        }

        mBinding.tvTitle.text =
            getString(if (mIsEditing) R.string.edit_alarm else R.string.new_alarm)
        mBinding.etName.setText(mAlarm.name)
        mBinding.etMin.setText(mAlarm.min.toString())
        mBinding.etMax.setText(mAlarm.max.toString())
        mBinding.cbRange.isChecked = mAlarm.isWithinRange
        mBinding.cbActive.isChecked = mAlarm.isActive

        fun updateRange() {
            if (mAlarm.isWithinRange) {
                mBinding.tvMinLabel.text = getString(R.string.more_than_equal_symbol)
                mBinding.tvMaxLabel.text = getString(R.string.less_than_equal_symbol)
            } else {
                mBinding.tvMinLabel.text = getString(R.string.less_than_symbol)
                mBinding.tvMaxLabel.text = getString(R.string.more_than_symbol)
            }
        }

        updateRange()
        mSensor = mMainViewModel.phSensor.value

        fun updateSensor() {
            mBinding.tvMinUnit.text = mSensor?.getUnit() ?: ""
            mBinding.tvMaxUnit.text = mSensor?.getUnit() ?: ""
            mBinding.tvSensorName.text = if (mSensor == null) {
                "N/A"
            } else {
                "${mSensor?.getName()}"
            }
        }

        updateSensor()

        mBinding.cbRange.setOnCheckedChangeListener {
            mAlarm.isWithinRange = it
            updateRange()
        }

        mBinding.cbActive.setOnCheckedChangeListener {
            mAlarm.isActive = it
        }

        fun updateButton() {
            val isNotValid = mSensor == null
                    || mBinding.etName.text?.isBlank() == true
                    || mBinding.etMin.text?.isNumber() == false
                    || mBinding.etMax.text?.isNumber() == false

            if (isNotValid) {
                if (mBinding.cvSave.isEnabled) {
                    mBinding.cvSave.isEnabled = false
                    mBinding.llSave.setBackgroundResource(R.color.disabled)
                }
            } else {
                if (!mBinding.cvSave.isEnabled) {
                    mBinding.cvSave.isEnabled = true
                    mBinding.llSave.setBackgroundResource(R.drawable.ic_background)
                }
            }
        }

        updateButton()

        mBinding.etName.apply {
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    mBinding.etName.clearFocus()
                }
                return@setOnEditorActionListener false
            }

            addTextChangedListener {
                it?.toString()?.let { value ->
                    mAlarm.name = value
                    updateButton()
                }
            }
        }

        mBinding.etMin.apply {
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    mBinding.etMin.clearFocus()
                }
                return@setOnEditorActionListener false
            }

            addTextChangedListener {
                it?.toString()?.let { value ->
                    if (value.toDoubleOrNull() != null) {
                        mAlarm.min = value.toFloat()
                    }
                    updateButton()
                }
            }
        }

        mBinding.etMax.apply {
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    mBinding.etMax.clearFocus()
                }
                return@setOnEditorActionListener false
            }

            addTextChangedListener {
                it?.toString()?.let { value ->
                    if (value.toDoubleOrNull() != null) {
                        mAlarm.max = value.toFloat()
                    }
                    updateButton()
                }
            }
        }

        mBinding.root.apply {
            ViewCompat.setOnApplyWindowInsetsListener(this) { _, insets ->
                val navBar = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
                val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
                setPadding(0, 0, 0, navBar.bottom)

                if (ime.bottom == 0) {
                    mBinding.etName.clearFocus()
                    mBinding.etMin.clearFocus()
                    mBinding.etMax.clearFocus()
                }
                return@setOnApplyWindowInsetsListener insets
            }
        }

        mBinding.cvDelete.visibility = if (mIsEditing) View.VISIBLE else View.GONE

        mBinding.cvDelete.scaleOnClick {
            mOnDelete(mAlarm)
            dismiss()
        }

        mBinding.cvSave.scaleOnClick {
            mOnSave(mAlarm)
            dismiss()
        }

        mBinding.cvBack.scaleOnClick {
            dismiss()
        }

        return mBinding.root
    }

    private fun Editable.isNumber(): Boolean {
        return toString().toDoubleOrNull() != null
    }

}