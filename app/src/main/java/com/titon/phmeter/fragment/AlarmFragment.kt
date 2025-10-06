package com.titon.phmeter.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.titon.phmeter.adapter.AlarmAdapter
import com.titon.phmeter.database.MainViewModel
import com.titon.phmeter.databinding.FragmentAlarmBinding
import com.titon.phmeter.dialog.AlarmDialog
import com.titon.phmeter.dialog.DeviceDialog
import com.titon.phmeter.model.Alarm
import com.titon.phmeter.utility.dip
import com.titon.phmeter.utility.scaleOnClick

class AlarmFragment : Fragment() {

    private lateinit var mBinding: FragmentAlarmBinding

    private var mIsOpenDialog = false
    private var mIsWaitingResponse = false

    private val mMainViewModel by activityViewModels<MainViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = FragmentAlarmBinding.inflate(inflater, container, false)

        ViewCompat.setOnApplyWindowInsetsListener(mBinding.clHeader) { _, insets ->
            val topBar = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            mBinding.clHeader.apply {
                val params = layoutParams as ViewGroup.MarginLayoutParams
                params.height = topBar + 96.dip
                layoutParams = params
                setPadding(0, topBar + 16.dip, 0, 0)
            }

            return@setOnApplyWindowInsetsListener insets
        }

        val alarmAdapter = AlarmAdapter(
            getSensor = {
                mMainViewModel.phSensor.value
            },
            onItemSelected = {
                if (!mIsOpenDialog) {
                    mIsOpenDialog = true

                    AlarmDialog(
                        alarm = it,
                        isEditing = true,
                        onDelete = { alarm ->
                            mMainViewModel.deleteAlarm(alarm)
                        },
                        onSave = { alarm ->
                            mMainViewModel.updateAlarm(alarm)
                        },
                        onDismiss = {
                            mIsOpenDialog = false
                        }
                    ).show(requireActivity().supportFragmentManager, "dialog_alarm")
                }
            }
        )

        mBinding.recyclerView.apply {
            setHasFixedSize(true)
            itemAnimator = null
            adapter = alarmAdapter
        }

        mMainViewModel.device.observe(viewLifecycleOwner) {
            mBinding.recyclerView.visibility = if (it == null) View.GONE else View.VISIBLE
            mBinding.cvAdd.visibility = if (it == null) View.GONE else View.VISIBLE
            mBinding.llDeviceNotConnected.visibility = if (it == null) View.VISIBLE else View.GONE
        }

        mMainViewModel.alarms.observe(viewLifecycleOwner) {
            alarmAdapter.setAlarms(it)
        }

        mBinding.cvFindDevice.scaleOnClick {
            if (!mIsOpenDialog) {
                mIsOpenDialog = true
                DeviceDialog {
                    mIsOpenDialog = false
                }.show(requireActivity().supportFragmentManager, "dialog_device")
            }
        }

        mBinding.cvAdd.scaleOnClick {
            if (!mIsOpenDialog) {
                mIsOpenDialog = true

                AlarmDialog(
                    alarm = Alarm(
                        id = mMainViewModel.generateAlarmId(),
                        name = mMainViewModel.generateAlarmName(),
                        sensorId = mMainViewModel.phSensor.value?.id ?: "",
                        isActive = true,
                        isWithinRange = true
                    ),
                    isEditing = false,
                    onDelete = { alarm ->
                        mMainViewModel.deleteAlarm(alarm)
                    },
                    onSave = { alarm ->
                        mMainViewModel.addAlarm(alarm)
                    },
                    onDismiss = {
                        mIsOpenDialog = false
                    }
                ).show(requireActivity().supportFragmentManager, "dialog_alarm")
            }
        }

        return mBinding.root
    }

}