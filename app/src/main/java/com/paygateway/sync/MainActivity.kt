package com.paygateway.sync

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {

    private lateinit var statusBadge: TextView
    private lateinit var apiUrlInput: EditText
    private lateinit var appKeyInput: EditText
    private lateinit var logView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "PaySync — MFS Auto Forwarder"

        val prefs = getSharedPreferences(SmsNotificationService.PREFS_NAME, Context.MODE_PRIVATE)

        val scrollView = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#F3F4F6"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18.dp(), 18.dp(), 18.dp(), 28.dp())
        }

        statusBadge = TextView(this).apply {
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setPadding(16.dp(), 14.dp(), 16.dp(), 14.dp())
        }
        root.addView(statusBadge, marginParams(0, 0, 0, 14))

        val configCard = createCard()
        configCard.addView(createLabel("API Sync Endpoint URL"))
        apiUrlInput = createInput("https://your-domain.com/api/v1/app/sync-sms").apply {
            setText(prefs.getString(SmsNotificationService.KEY_API_URL, ""))
        }
        configCard.addView(apiUrlInput, marginParams(0, 4, 0, 12))

        configCard.addView(createLabel("Merchant App Sync Key (sk_app_...)"))
        appKeyInput = createInput("sk_app_xxxxxxxx").apply {
            setText(prefs.getString(SmsNotificationService.KEY_APP_KEY, ""))
        }
        configCard.addView(appKeyInput, marginParams(0, 4, 0, 14))

        val saveBtn = createButton("Save Configuration", "#10B981") {
            val url = apiUrlInput.text.toString().trim()
            val key = appKeyInput.text.toString().trim()
            if (!url.startsWith("https://")) {
                Toast.makeText(this, "সঠিক https:// URL দিন", Toast.LENGTH_SHORT).show()
                return@createButton
            }
            prefs.edit()
                .putString(SmsNotificationService.KEY_API_URL, url)
                .putString(SmsNotificationService.KEY_APP_KEY, key)
                .apply()
            SmsNotificationService.appendLog(this, "Settings saved")
            refreshUI()
            Toast.makeText(this, "সেভ হয়েছে!", Toast.LENGTH_SHORT).show()
        }
        configCard.addView(saveBtn)
        root.addView(configCard, marginParams(0, 0, 0, 14))

        val permCard = createCard()
        permCard.addView(createLabel("Setup Permissions (১ বার করলেই হবে)"))

        permCard.addView(createButton("1. Enable Notification Access", "#2563EB") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }, marginParams(0, 8, 0, 8))

        permCard.addView(createButton("2. Android 13+ Restricted Settings Fix", "#4B5563") {
            Toast.makeText(this, "ওপরে ডানদিকে 3-dot মেনু থেকে Allow restricted settings দিন", Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
            }
            startActivity(intent)
        }, marginParams(0, 0, 0, 8))

        permCard.addView(createButton("3. Disable Battery Restriction", "#D97706") {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "Battery Optimization আগেই বন্ধ করা আছে", Toast.LENGTH_SHORT).show()
            }
        }, marginParams(0, 0, 0, 8))

        permCard.addView(createButton("Send Test bKash Sync", "#059669") {
            val fakeTrx = "TEST" + (100000..999999).random()
            val sampleMsg = "You have received Tk 10.00 from 01700000000. Ref Test. Fee Tk 0.00. Balance Tk 100.00. TrxID $fakeTrx"
            Toast.makeText(this, "টেস্ট ডাটা পাঠানো হচ্ছে...", Toast.LENGTH_SHORT).show()
            SmsNotificationService.sendToServer(this, "bKash", sampleMsg) { ok, msg ->
                runOnUiThread {
                    refreshUI()
                    Toast.makeText(this, if (ok) "সফল! $msg" else "ব্যর্থ: $msg", Toast.LENGTH_LONG).show()
                }
            }
        })
        root.addView(permCard, marginParams(0, 0, 0, 14))

        val logCard = createCard()
        logCard.addView(createLabel("Recent Sync Logs"))
        logView = TextView(this).apply {
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#374151"))
            setPadding(0, 8.dp(), 0, 0)
        }
        logCard.addView(logView)
        root.addView(logCard)

        scrollView.addView(root)
        setContentView(scrollView)
    }

    override fun onResume() {
        super.onResume()
        refreshUI()
    }

    private fun refreshUI() {
        val enabledListeners = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: ""
        val isGranted = enabledListeners.contains(packageName)

        statusBadge.text = if (isGranted) {
            "ACTIVE — বিকাশ/নগদ/রকেট/উপায় অটো-সিঙ্ক চালু আছে"
        } else {
            "INACTIVE — নিচের বাটন থেকে Notification Access চালু করুন"
        }
        statusBadge.setTextColor(Color.WHITE)
        statusBadge.background = GradientDrawable().apply {
            cornerRadius = 12.dp().toFloat()
            setColor(Color.parseColor(if (isGranted) "#059669" else "#DC2626"))
        }

        val prefs = getSharedPreferences(SmsNotificationService.PREFS_NAME, Context.MODE_PRIVATE)
        val logs = prefs.getString(SmsNotificationService.KEY_LOGS, "") ?: ""
        logView.text = if (logs.isEmpty()) "এখনো কোনো SMS সিঙ্ক হয়নি।" else logs
    }

    private fun createCard(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16.dp(), 16.dp(), 16.dp(), 16.dp())
            background = GradientDrawable().apply {
                cornerRadius = 12.dp().toFloat()
                setColor(Color.WHITE)
                setStroke(1.dp(), Color.parseColor("#E5E7EB"))
            }
        }
    }

    private fun createLabel(textStr: String): TextView {
        return TextView(this).apply {
            text = textStr
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#111827"))
        }
    }

    private fun createInput(hintText: String): EditText {
        return EditText(this).apply {
            hint = hintText
            textSize = 14f
            setSingleLine(true)
            setPadding(12.dp(), 10.dp(), 12.dp(), 10.dp())
            background = GradientDrawable().apply {
                cornerRadius = 8.dp().toFloat()
                setColor(Color.parseColor("#F9FAFB"))
                setStroke(1.dp(), Color.parseColor("#D1D5DB"))
            }
        }
    }

    private fun createButton(label: String, hexColor: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(12.dp(), 12.dp(), 12.dp(), 12.dp())
            background = GradientDrawable().apply {
                cornerRadius = 8.dp().toFloat()
                setColor(Color.parseColor(hexColor))
            }
            setOnClickListener { onClick() }
        }
    }

    private fun marginParams(l: Int, t: Int, r: Int, b: Int): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(l.dp(), t.dp(), r.dp(), b.dp())
        }
    }

    private fun Int.dp(): Int = (this * resources.displayMetrics.density).toInt()
}
