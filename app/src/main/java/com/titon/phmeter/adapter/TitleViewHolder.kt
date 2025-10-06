package com.titon.phmeter.adapter

import androidx.recyclerview.widget.RecyclerView
import com.titon.phmeter.databinding.ItemTitleBinding
import com.titon.phmeter.model.Title

class TitleViewHolder(
    private val mBinding: ItemTitleBinding
) : RecyclerView.ViewHolder(mBinding.root) {

    var title: Title = Title()
        set(value) {
            field = value
            mBinding.tvTitle.text = value.name
        }

}