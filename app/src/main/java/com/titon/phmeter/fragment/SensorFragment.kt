package com.titon.phmeter.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.MarginLayoutParams
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.titon.phmeter.chart.LineChart
import com.titon.phmeter.database.MainViewModel
import com.titon.phmeter.databinding.FragmentSensorBinding
import com.titon.phmeter.dialog.DeviceDialog
import com.titon.phmeter.model.PhControl
import com.titon.phmeter.utility.dip
import com.titon.phmeter.utility.formatDecimal
import com.titon.phmeter.utility.scaleOnClick
import java.util.Locale

class SensorFragment : Fragment() {

    private lateinit var mBinding: FragmentSensorBinding

    private var mIsOpenDialog = false

    private val mMainViewModel by activityViewModels<MainViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = FragmentSensorBinding.inflate(inflater, container, false)

        ViewCompat.setOnApplyWindowInsetsListener(mBinding.clHeader) { _, insets ->
            val topBar = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            mBinding.clHeader.apply {
                val params = layoutParams as MarginLayoutParams
                params.height = topBar + 96.dip
                layoutParams = params
                setPadding(0, topBar + 16.dip, 0, 0)
            }

            return@setOnApplyWindowInsetsListener insets
        }

        mMainViewModel.device.observe(viewLifecycleOwner) {
            mBinding.clMain.visibility = if (it == null) View.GONE else View.VISIBLE
            mBinding.llDeviceNotConnected.visibility = if (it == null) View.VISIBLE else View.GONE
        }

        mMainViewModel.phSensor.observe(viewLifecycleOwner) {
            mBinding.tvListTitle.text = it.getName()
            mBinding.tvListValue.text =
                String.format(Locale.US, "%s %s", it.value.formatDecimal(), it.getUnit())
            mBinding.tvListHighest.text =
                String.format(Locale.US, "%s %s", it.highest.formatDecimal(), it.getUnit())
            mBinding.tvListLowest.text =
                String.format(Locale.US, "%s %s", it.lowest.formatDecimal(), it.getUnit())
        }

        val chart = LineChart(
            gv = mBinding.graphView,
            isTooltipEnabled = false,
            isScrollable = false,
            isScalable = false
        )

        mMainViewModel.phSensorData.observe(viewLifecycleOwner) { dataPoints ->
            chart.setData(dataPoints)
        }

        mBinding.cvFindDevice.scaleOnClick {
            if (!mIsOpenDialog) {
                mIsOpenDialog = true
                DeviceDialog {
                    mIsOpenDialog = false
                }.show(requireActivity().supportFragmentManager, "dialog_device")
            }
        }

        mBinding.cvScanDevice.scaleOnClick {
            if (!mIsOpenDialog) {
                mIsOpenDialog = true

                DeviceDialog(
                    onDismiss = {
                        mIsOpenDialog = false
                    }
                ).show(requireActivity().supportFragmentManager, "dialog_device")
            }
        }

        mBinding.cvPumpUp.scaleOnClick {
            mMainViewModel.controlPh(PhControl(PhControl.Mode.Up))
        }

        mBinding.cvPumpDown.scaleOnClick {
            mMainViewModel.controlPh(PhControl(PhControl.Mode.Down))
        }

        return mBinding.root
    }
}