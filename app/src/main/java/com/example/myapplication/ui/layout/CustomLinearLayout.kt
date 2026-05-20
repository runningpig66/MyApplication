package com.example.myapplication.ui.layout

import android.content.Context
import android.util.AttributeSet
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * @author runningpig66
 * @date 2026-05-11
 * @time 1:35
 */
class CustomLinearLayout(context: Context?, attrs: AttributeSet?) : LinearLayout(context, attrs) {
    val icon: ImageView by lazy { ImageView(context) }
    val name: TextView by lazy { TextView(context) }

    init {
        orientation = VERTICAL
        addView(icon)
        addView(name)
    }
}
