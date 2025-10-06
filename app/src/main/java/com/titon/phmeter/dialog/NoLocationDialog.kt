package com.titon.phmeter.dialog

import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.core.graphics.drawable.toDrawable
import com.titon.phmeter.databinding.DialogNoLocationBinding
import com.titon.phmeter.utility.dip

class NoLocationDialog(
    private var onPermit: (() -> Unit) = {},
    private var onExit: (() -> Unit) = {}
) : AppCompatDialogFragment() {

    private var isPermitted = false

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
        if (!isPermitted) {
            onExit()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = DialogNoLocationBinding.inflate(inflater, container, false)

        binding.cvPermit.setOnClickListener {
            isPermitted = true
            onPermit()
            dismiss()
        }

        binding.cvExit.setOnClickListener {
            dismiss()
        }

        return binding.root
    }
}
