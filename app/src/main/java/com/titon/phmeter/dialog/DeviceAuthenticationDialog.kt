package com.titon.phmeter.dialog

import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.view.*
import androidx.appcompat.app.AppCompatDialogFragment
import com.titon.phmeter.databinding.DialogDeviceAuthenticationBinding
import com.titon.phmeter.utility.dip
import androidx.core.graphics.drawable.toDrawable
import com.titon.phmeter.R
import com.titon.phmeter.utility.Text
import com.titon.phmeter.utility.scaleOnClick

class DeviceAuthenticationDialog(
    private val password: String? = null,
    private val onConnect: (dialog: DeviceAuthenticationDialog, password: String, storePassword: Boolean) -> Unit = { _, _, _ -> },
    private val onDismiss: () -> Unit = {}
) : AppCompatDialogFragment() {

    private lateinit var mBinding: DialogDeviceAuthenticationBinding

    var isConnecting = false
        set(value) {
            field = value
            mBinding.pbButton.visibility = if (value) View.VISIBLE else View.GONE
            mBinding.tvButton.visibility = if (value) View.GONE else View.VISIBLE
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dialog?.window?.requestFeature(Window.FEATURE_NO_TITLE)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.apply {
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            statusBarColor = Color.TRANSPARENT
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
            setLayout(300.dip, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = DialogDeviceAuthenticationBinding.inflate(inflater, container, false)

        mBinding.cbSavePassword.isChecked = password != null

        mBinding.etValue.apply {
            transformationMethod = Text.passwordTransformationMethod
            setText(password)
        }

        mBinding.cvVisibility.apply {
            scaleOnClick {
                val selectionStart = mBinding.etValue.selectionStart
                val selectionEnd = mBinding.etValue.selectionEnd

                if (mBinding.etValue.transformationMethod == Text.passwordTransformationMethod) {
                    mBinding.etValue.transformationMethod = null
                    mBinding.ivVisibility.setImageResource(R.drawable.round_visibility_off)
                } else {
                    mBinding.etValue.transformationMethod = Text.passwordTransformationMethod
                    mBinding.ivVisibility.setImageResource(R.drawable.round_visibility)
                }

                mBinding.etValue.setSelection(selectionStart, selectionEnd)
            }
        }

        mBinding.cvButton.scaleOnClick {
            if (!isConnecting) {
                mBinding.etValue.text?.toString()?.let {
                    onConnect(this, it, mBinding.cbSavePassword.isChecked)
                }
            }
        }

        return mBinding.root
    }

}