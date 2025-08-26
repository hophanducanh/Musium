package com.android.musium.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.android.musium.component.fragment.FavoriteMusicFragment
import com.android.musium.component.fragment.FavoriteWallpaperFragment

class ViewPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment){
    override fun createFragment(position: Int): Fragment {
        return if (position == 0) FavoriteMusicFragment()
        else FavoriteWallpaperFragment()
    }

    override fun getItemCount(): Int {
        return 2
    }
}