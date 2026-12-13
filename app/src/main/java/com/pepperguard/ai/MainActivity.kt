package com.pepperguard.ai

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private val bg = Color.rgb(12, 20, 17)
    private val green = Color.rgb(111, 220, 139)
    private val white = Color.rgb(240, 245, 241)
    private lateinit var preview: ImageView
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 35, 28, 28)
            setBackgroundColor(bg)
        }

        fun text(value: String, size: Float, color: Int): TextView {
            return TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                gravity = Gravity.CENTER
            }
        }

        val brand = text("🌿  PEPPERGUARD AI", 17f, green)
        brand.typeface = Typeface.DEFAULT_BOLD

        val title = text("Protect your\npepper plants.", 32f, white)
        title.typeface = Typeface.DEFAULT_BOLD
        title.setPadding(0, 35, 0, 12)

        val subtitle = text(
            "AI-powered leaf disease detection",
            15f,
            Color.LTGRAY
        )

        preview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(Color.rgb(25, 38, 31))
            contentDescription = "Selected pepper leaf image"
        }

        val chooseButton = Button(this).apply {
            text = "CHOOSE LEAF PHOTO"
            setTextColor(bg)
            setBackgroundColor(green)
            setOnClickListener {
                val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = "image/*"
                }
                startActivityForResult(intent, 100)
            }
        }

        status = text("No image selected yet.", 14f, Color.LTGRAY)
        status.setPadding(0, 16, 0, 0)

        root.addView(brand)
        root.addView(title)
        root.addView(subtitle)

        root.addView(preview, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 260
        ).apply {
            topMargin = 35
        })

        root.addView(chooseButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 22
        })

        root.addView(status)

        setContentView(root)
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val imageUri: Uri? = data?.data
            if (imageUri != null) {
                preview.setImageURI(imageUri)
                status.text = "Photo selected successfully."
            }
        }
    }
}
