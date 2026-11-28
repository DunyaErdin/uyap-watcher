package com.erdin.uyapwatcher

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.erdin.uyapwatcher.alerts.UyapAlertCoordinator

class MainActivity : Activity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        requestNotificationPermissionIfNeeded()

        val padding = dp(24)

        val root =
            LinearLayout(this).apply {
                orientation =
                    LinearLayout.VERTICAL

                gravity =
                    Gravity.CENTER

                setPadding(
                    padding,
                    padding,
                    padding,
                    padding
                )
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
                text =
                    "UYAP SMS bildirimlerini takip eder.\n\n" +
                    "Test modunda görülmeyen bildirim " +
                    "20, 40 ve 60 saniyede tekrar hatırlatılır."

                textSize = 16f
                gravity = Gravity.CENTER

                setPadding(
                    0,
                    dp(20),
                    0,
                    dp(20)
                )
            }
        )

        root.addView(
            Button(this).apply {
                text =
                    "Bildirim erişimini aç"

                setOnClickListener {
                    startActivity(
                        Intent(
                            Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                        )
                    )
                }
            }
        )

        root.addView(
            Button(this).apply {
                text =
                    "TEST UYAP BİLDİRİMİ"

                setOnClickListener {
                    UyapAlertCoordinator.capture(
                        applicationContext,
                        sender = "4060",
                        text =
                            "TEST - İstanbul 8. Asliye Ticaret " +
                            "Mahkemesi 2026/123 nolu dosyasında " +
                            "yeni bir UYAP bildirimi bulunmaktadır.",
                        receivedAt =
                            System.currentTimeMillis(),
                        fastTest = true
                    )

                    Toast.makeText(
                        this@MainActivity,
                        "Test UYAP olayı oluşturuldu",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )

        setContentView(root)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (
            Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.POST_NOTIFICATIONS
                ),
                1001
            )
        }
    }

    private fun dp(
        value: Int
    ): Int =
        (
            value *
                resources.displayMetrics.density
            ).toInt()
}
