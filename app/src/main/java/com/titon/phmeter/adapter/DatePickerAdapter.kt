package com.titon.phmeter.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.titon.phmeter.databinding.ItemDatePickerBinding
import com.titon.phmeter.utility.scaleOnClick

class DatePickerAdapter(
    onItemSelected: (date: String) -> Unit
) : RecyclerView.Adapter<DatePickerAdapter.ViewHolder>() {

    private var mOnItemSelected = onItemSelected

    private var mItems: List<String> = listOf()

    fun setDates(dates: List<String>) {
        val diffResult = DiffUtil.calculateDiff(
            object : DiffUtil.Callback() {
                override fun getOldListSize(): Int {
                    return mItems.size
                }

                override fun getNewListSize(): Int {
                    return dates.size
                }

                override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                    return mItems[oldItemPosition] == dates[newItemPosition]
                }

                override fun areContentsTheSame(
                    oldItemPosition: Int,
                    newItemPosition: Int
                ): Boolean {
                    return mItems[oldItemPosition] == dates[newItemPosition]
                }
            }
        )

        mItems = dates
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemDatePickerBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.date = mItems[position]
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    inner class ViewHolder(
        private val mBinding: ItemDatePickerBinding
    ) : RecyclerView.ViewHolder(mBinding.root) {

        init {
            mBinding.root.scaleOnClick {
                mOnItemSelected(date.toString())
            }
        }

        var date: CharSequence
            set(value) {
                mBinding.tvName.text = value
            }
            get() = mBinding.tvName.text

    }

}