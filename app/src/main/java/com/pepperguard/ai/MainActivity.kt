package com.pepperguard.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private val backgroundColor = Color.rgb(12, 20, 17)
    private val accentColor = Color.rgb(111, 220, 139)
    private val textColor = Color.rgb(240, 245, 241)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(backgroundColor)
        }

        val brand = TextView(this).apply {
            text = "🌿  PEPPERGUARD AI"
            textSize = 17f
            setTextColor(accentColor)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val title = TextView(this).apply {
            text = "Protect your\npepper plants."
            textSize = 34f
            setTextColor(textColor)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 60, 0, 16)
        }

        val subtitle = TextView(this).apply {
            text = "AI-powered leaf disease detection"
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(22, 30, 22, 30)
            setBackgroundColor(Color.rgb(25, 38, 31))
        }

        val cardTitle = TextView(this).apply {
            text = "Plant Health Analysis"
            textSize = 21f
            setTextColor(textColor)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val cardDescription = TextView(this).apply {
            text = "Analyze a pepper leaf image and discover potential diseases."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 14, 0, 24)
        }

        val analyzeButton = Button(this).apply {
            text = "GET STARTED"
            textSize = 15f
            setTextColor(Color.rgb(12, 20, 17))
            setBackgroundColor(accentColor)
            isAllCaps = false
        }

        card.addView(cardTitle)
        card.addView(cardDescription)
        card.addView(analyzeButton)

        root.addView(brand)
        root.addView(title)
        root.addView(subtitle)

        root.addView(card, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 55
        })

        setContentView(root)
    }
}
