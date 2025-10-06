package com.titon.phmeter.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.titon.phmeter.fragment.AlarmFragment
import com.titon.phmeter.fragment.SensorFragment
import com.titon.phmeter.fragment.SettingFragment

class MainPagerAdapter(fragmentActivity: FragmentActivity) :
    FragmentStateAdapter(fragmentActivity) {

        private val mFragments = listOf(
            SensorFragment(),
            AlarmFragment(),
            SettingFragment(),
        )

    override fun getItemCount(): Int {
        return mFragments.size
    }

    override fun createFragment(position: Int): Fragment {
        return mFragments[position]
    }
}