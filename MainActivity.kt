package com.kingvpn

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val black = Color.rgb(10, 10, 10)
    private val card = Color.rgb(25, 25, 25)
    private val gold = Color.rgb(218, 174, 75)
    private val ivory = Color.rgb(245, 242, 234)
    private val prefs by lazy { getSharedPreferences("kingvpn", MODE_PRIVATE) }
    private lateinit var configText: TextView
    private val pickFile = 1001

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = black
        window.navigationBarColor = black
        buildUi()
    }

    private fun params(top: Int = 0) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { if (top > 0) topMargin = dp(top) }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }

    private fun button(value: String) = Button(this).apply {
        text = value
        textSize = 13f
        isAllCaps = false
        setTextColor(black)
        typeface = Typeface.DEFAULT_BOLD
        setBackgroundColor(gold)
        minHeight = dp(54)
        stateListAnimator = null
    }

    private fun buildUi() {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(black)
            isFillViewport = true
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(28), dp(22), dp(30))
        }

        root.addView(text("KING VPN", 32f, gold, true), params())
        root.addView(text("ROYAL PROTECTION", 11f, ivory, true), params(5))

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(24), dp(16), dp(24))
            setBackgroundColor(card)
        }
        statusCard.addView(text("●  VPN НЕ ПОДКЛЮЧЁН", 15f, gold, true), params())
        statusCard.addView(text("Готов к настройке", 12f, ivory), params(8))
        root.addView(statusCard, params(32))

        val connect = button("ПОДКЛЮЧИТЬСЯ")
        connect.setOnClickListener {
            Toast.makeText(
                this,
                "Движок подключения ещё не интегрирован. Нужен Xray Core и действующий сервер.",
                Toast.LENGTH_LONG
            ).show()
        }
        root.addView(connect, params(16))

        root.addView(text("КОНФИГУРАЦИЯ", 13f, gold, true).apply {
            gravity = Gravity.START
        }, params(30))

        configText = text(
            prefs.getString("config_name", "Конфигурация не импортирована")
                ?: "Конфигурация не импортирована",
            13f, ivory
        ).apply {
            gravity = Gravity.START
            setPadding(dp(16), dp(18), dp(16), dp(18))
            setBackgroundColor(card)
        }
        root.addView(configText, params(10))

        val import = button("＋  ИМПОРТИРОВАТЬ ФАЙЛ")
        import.setOnClickListener { chooseFile() }
        root.addView(import, params(12))

        root.addView(text("ROYAL ULTRA", 16f, gold, true), params(34))
        root.addView(text("Премиальный стиль. Твоя собственная защита.", 12f, ivory), params(7))

        root.addView(text(
            "Это стартовая версия интерфейса. Реальное VPN-подключение, Xray Core, " +
                "VpnService и поддержка подписок будут отдельным следующим этапом. " +
                "Для работы VPN необходим действующий серверный конфиг.",
            11f, Color.LTGRAY
        ).apply { setPadding(0, dp(28), 0, 0) }, params())

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun chooseFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, pickFile)
    }

    @Deprecated("Compatibility callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickFile && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            val name = uri.lastPathSegment?.substringAfterLast('/') ?: "Файл конфигурации"
            prefs.edit().putString("config_name", name).putString("config_uri", uri.toString()).apply()
            configText.text = name
            Toast.makeText(this, "Файл выбран. VPN-подключение пока не реализовано.", Toast.LENGTH_LONG).show()
        }
    }
}
