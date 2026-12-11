package ru.claudevpnguard

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var detail: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refreshStatus()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(250, 248, 245))
        }
        val title = TextView(this).apply {
            text = "CLAUDE VPN GUARD"
            textSize = 23f
            setTextColor(Color.rgb(35, 35, 35))
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(0, 36, 0, 12)
        }
        detail = TextView(this).apply {
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
            setPadding(0, 0, 0, 28)
        }
        val launch = Button(this).apply {
            text = "ПРОВЕРИТЬ И ОТКРЫТЬ CLAUDE"
            setOnClickListener { launchClaudeIfProtected() }
        }
        val settings = Button(this).apply {
            text = "Настройки VPN Android"
            setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_VPN_SETTINGS))
                } catch (e: Exception) {
                    detail.text = "Не удалось открыть настройки VPN: ${e.javaClass.simpleName}"
                }
            }
        }
        root.addView(title)
        root.addView(status)
        root.addView(detail)
        root.addView(launch)
        root.addView(settings)
        setContentView(root)
    }

    private fun hasActiveVpn(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
    }

    private fun refreshStatus() {
        try {
            if (hasActiveVpn()) {
                status.text = "VPN АКТИВЕН"
                status.setTextColor(Color.rgb(30, 130, 70))
                detail.text = "Проверка пройдена. Claude можно открыть."
            } else {
                status.text = "VPN НЕ ОБНАРУЖЕН"
                status.setTextColor(Color.rgb(190, 45, 45))
                detail.text = "Запуск Claude заблокирован. Сначала подключите VPN."
            }
        } catch (e: Exception) {
            status.text = "НЕ УДАЛОСЬ ПРОВЕРИТЬ VPN"
            status.setTextColor(Color.rgb(190, 45, 45))
            detail.text = "Ошибка проверки: ${e.javaClass.simpleName}"
        }
    }

    private fun launchClaudeIfProtected() {
        try {
            if (!hasActiveVpn()) {
                refreshStatus()
                return
            }
            val intent = packageManager.getLaunchIntentForPackage("com.anthropic.claude")
            if (intent == null) {
                detail.text = "Claude не найден. Установите официальное приложение."
                return
            }
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            detail.text = "Android не смог открыть Claude: приложение не найдено."
        } catch (e: Exception) {
            detail.text = "Ошибка запуска Claude: ${e.javaClass.simpleName}"
        }
    }
}
