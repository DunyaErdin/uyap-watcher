package com.erdin.uyapwatcher

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            val padding = dp(24)
            setPadding(padding, padding, padding, padding)
        }

        root.addView(
            TextView(this).apply {
                text = "UYAP Watcher"
                textSize = 28f
                gravity = Gravity.CENTER
            }
        )

        root.addView(
            TextView(this).apply {
                text = "UYAP takip servisi hazır."
                textSize = 16f
                gravity = Gravity.CENTER
                setPadding(0, dp(16), 0, 0)
            }
        )

        setContentView(root)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
