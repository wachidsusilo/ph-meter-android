package com.titon.phmeter.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.titon.phmeter.R
import com.titon.phmeter.databinding.ItemAlarmBinding
import com.titon.phmeter.model.Alarm
import com.titon.phmeter.model.Sensor
import com.titon.phmeter.utility.formatDecimal
import com.titon.phmeter.utility.makeTimer
import com.titon.phmeter.utility.scaleOnClick
import java.util.*

class AlarmAdapter(
    getSensor: (id: String) -> Sensor?,
    onItemSelected: (alarm: Alarm) -> Unit
) : RecyclerView.Adapter<AlarmAdapter.ViewHolder>() {

    private val mGetSensor = getSensor
    private val mOnItemSelected = onItemSelected

    private var mItems: List<Alarm> = listOf()

    fun setAlarms(alarms: List<Alarm>) {
        val diffResult = DiffUtil.calculateDiff(
            object : DiffUtil.Callback() {
                override fun getOldListSize(): Int {
                    return mItems.size
                }

                override fun getNewListSize(): Int {
                    return alarms.size
                }

                override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                    return mItems[oldItemPosition].id == alarms[newItemPosition].id
                }

                override fun areContentsTheSame(
                    oldItemPosition: Int,
                    newItemPosition: Int
                ): Boolean {
                    return mItems[oldItemPosition] == alarms[newItemPosition]
                }
            }
        )

        mItems = alarms.map { it.copy() }
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemAlarmBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.alarm = mItems[position]
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    inner class ViewHolder(
        private val mBinding: ItemAlarmBinding
    ) : RecyclerView.ViewHolder(mBinding.root) {

        private val context get() = mBinding.root.context

        init {
            mBinding.root.scaleOnClick {
                mOnItemSelected(alarm)
            }
        }

        var alarm: Alarm = Alarm()
            set(value) {
                field = value
                val sensor = mGetSensor(value.sensorId)

                mBinding.tvTitle.text = value.name

                mBinding.tvMin.text =
                    String.format(
                        Locale.US,
                        "%s %s",
                        value.min.formatDecimal(),
                        sensor?.getUnit() ?: ""
                    )

                mBinding.tvMax.text =
                    String.format(
                        Locale.US,
                        "%s %s",
                        value.max.formatDecimal(),
                        sensor?.getUnit() ?: ""
                    )

                mBinding.tvSensorName.text =
                    String.format(
                        Locale.US,
                        "%s",
                        if (sensor == null) "N/A" else " ${sensor.getName()}"
                    )

                if (value.isWithinRange) {
                    mBinding.tvMinSign.text = context.getString(R.string.more_than_equal_symbol)
                    mBinding.tvMaxSign.text = context.getString(R.string.less_than_equal_symbol)
                } else {
                    mBinding.tvMinSign.text = context.getString(R.string.less_than_symbol)
                    mBinding.tvMaxSign.text = context.getString(R.string.more_than_symbol)
                }

                mBinding.ivBell.setImageResource(
                    if (value.isActive) R.drawable.round_notifications
                    else R.drawable.round_notifications_off
                )

                mBinding.ivBell.imageTintList = ColorStateList.valueOf(
                    context.getColor(
                        if (value.isActive) R.color.blue
                        else R.color.disabled
                    )
                )

                if (sensor == null || !value.check(sensor.value) || !value.isActive) {
                    mBinding.ivWarning.visibility = View.GONE
                    mWarningBlinkTimer.start()
                } else {
                    mBinding.ivWarning.visibility = View.VISIBLE
                    mWarningBlinkTimer.cancel()
                }
            }

        private var mIsEven = false
        private val mWarningBlinkTimer = makeTimer(500, true) {
            mBinding.ivWarning.imageTintList = ColorStateList.valueOf(
                context.getColor(
                    if (mIsEven) R.color.yellow
                    else R.color.disabled
                )
            )
            mIsEven = !mIsEven
        }

    }

}