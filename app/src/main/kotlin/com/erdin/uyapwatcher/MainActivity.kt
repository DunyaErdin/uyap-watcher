package com.erdin.uyapwatcher

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val padding = dp(24)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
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
                text = "UYAP SMS bildirimlerini takip etmek için bildirim erişimini etkinleştir."
                textSize = 16f
                gravity = Gravity.CENTER
                setPadding(0, dp(20), 0, dp(20))
            }
        )

        root.addView(
            Button(this).apply {
                text = "Bildirim erişimini aç"

                setOnClickListener {
                    startActivity(
                        Intent(
                            Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                        )
                    )
                }
            }
        )

        setContentView(root)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
