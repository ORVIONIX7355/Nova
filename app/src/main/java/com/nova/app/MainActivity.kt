package com.nova.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = TextView(this)
        text.text = "Nova तैयार है"
        text.textSize = 28f
        text.gravity = Gravity.CENTER
        text.setTextColor(Color.CYAN)
        text.setBackgroundColor(Color.BLACK)
        setContentView(text)
    }
}
