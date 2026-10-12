package com.notiftest

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.app.Activity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

/**
 * Dead-simple notification simulator for stress-testing LoadLift's smart
 * layer. Each button posts a real system notification; LoadLift's listener
 * picks it up exactly like a production one.
 */
class MainActivity : Activity() {

    data class Scenario(val label: String, val title: String, val text: String)

    private val scenarios = listOf(
        Scenario("Bill: Meralco (PH)", "Meralco",
            "Your Meralco bill of ₱2,480 is due on Oct 15."),
        Scenario("Bill: US electric", "Electric Company",
            "Your electric bill of \$89.99 is due November 1."),
        Scenario("Bill: internet (EU)", "NetProvider",
            "Your NetProvider bill of €45.50 is due on 20/11."),
        Scenario("Bill: water, no due date", "Water District",
            "Your Water District bill of ₱612 is now available."),
        Scenario("Promo blast", "SuperStore",
            "SALE! Up to 50% off everything this weekend only!"),
        Scenario("OTP code", "GCash",
            "Your OTP is 483920. Do not share it with anyone."),
        Scenario("Reminder", "Calendar",
            "Reminder: Doctor's appointment tomorrow at 2pm."),
        Scenario("Tricky: bill, no amount", "Meralco",
            "Your Meralco bill is now available. Tap to view."),
        Scenario("Tricky: payment confirm", "Meralco",
            "Payment of ₱2,480 to Meralco was successful."),
        Scenario("Tricky: vague due soon", "Cable Co",
            "Your Cable Co bill is due soon. Please pay on time."),
        Scenario("Tricky: promo disguised", "PowerPlus",
            "Your PowerPlus bill could be 20% lower — switch plans today!"),
        Scenario("Other: shipped", "ShopApp",
            "Your order #48291 has been shipped and arrives Friday."),
        // --- Email styles (title = sender, text = subject/snippet) ---
        Scenario("Email bill: Meralco", "Meralco",
            "Your electricity bill of ₱2,450 is due on Oct 20."),
        Scenario("Email bill: Netflix sub", "Netflix",
            "Your monthly subscription of \$15.49 renews on Nov 1."),
        Scenario("Email bill: ConEd (US)", "Con Edison",
            "Your bill of \$89.99 is now due."),
        Scenario("Email promo: Lazada", "Lazada",
            "11.11 Big Sale: up to 90% off selected items!"),
        Scenario("Email tricky: receipt", "Netflix",
            "Your receipt: payment of \$15.49 was successful."),
        Scenario("Email reminder: calendar", "Google Calendar",
            "Reminder: Dentist appointment tomorrow at 3pm."),
        Scenario("Email other: payslip", "HR Team",
            "Your payslip for October is available."),
        // --- SMS styles ---
        Scenario("SMS bill: PLDT", "PLDT",
            "Your bill amounting to ₱1,299 is due on Nov 5."),
        Scenario("SMS bill: Meralco warn", "MERALCO",
            "Bill ₱2,480 due Oct 15. Avoid disconnection, pay now."),
        Scenario("SMS OTP: GCash", "GCash",
            "Your OTP is 112233. Valid for 5 minutes."),
        Scenario("SMS promo (tricky)", "2222",
            "Get 20% off your next order. Use code SAVE20. T&Cs apply."),
        Scenario("SMS reminder", "Clinic",
            "Reminder: Your doctor's appointment is tomorrow at 9am."),
        // --- Missed calls ---
        Scenario("Missed call", "Phone",
            "Missed call from +639171234567."),
        Scenario("Missed calls x2", "Phone",
            "2 missed calls from Mama."),
        // --- Hard cases ---
        Scenario("Tricky: truncated bill", "Meralco",
            "Your Meralco bill of ₱2..."),
        Scenario("Tricky: vague due soon", "Power Co",
            "Reminder: your bill is due soon."),
    )

    private var nextId = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel("sim", "Simulated", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1
            )
        }

        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }
        val header = TextView(this).apply {
            text = "Notif Tester\nTap a scenario to post it as a real notification. LoadLift will process it like production."
            textSize = 14f
            val pad = (0 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, (16 * resources.displayMetrics.density).toInt())
        }
        list.addView(header)

        scenarios.forEach { s ->
            val btn = Button(this).apply {
                text = s.label
                setOnClickListener {
                    val n = NotificationCompat.Builder(this@MainActivity, "sim")
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle(s.title)
                        .setContentText(s.text)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(s.text))
                        .setAutoCancel(true)
                        .build()
                    nm.notify(nextId++, n)
                    Toast.makeText(
                        this@MainActivity,
                        "Posted — check shade, then LoadLift Bills",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            list.addView(btn)
        }

        val scroll = ScrollView(this).apply { addView(list) }
        setContentView(scroll)
    }
}
