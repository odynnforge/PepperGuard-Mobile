package com.pepperguard.ai

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONArray
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

class MainActivity : Activity() {

    private val bg = Color.rgb(12, 20, 17)
    private val green = Color.rgb(111, 220, 139)
    private val white = Color.rgb(240, 245, 241)

    private lateinit var preview: ImageView
    private lateinit var status: TextView
    private lateinit var interpreter: Interpreter
    private lateinit var classNames: List<String>

    private val imageSize = 224
    private val classCount = 6

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            val modelBytes = assets.open("pepperguard_model.tflite").use {
                it.readBytes()
            }

            val modelBuffer = ByteBuffer.allocateDirect(modelBytes.size)
                .order(ByteOrder.nativeOrder())
            modelBuffer.put(modelBytes)
            modelBuffer.rewind()

            interpreter = Interpreter(modelBuffer)

            val json = assets.open("class_names.json").bufferedReader().use {
                it.readText()
            }
            val labels = JSONArray(json)
            classNames = (0 until labels.length()).map {
                labels.getString(it)
            }

        } catch (e: Exception) {
            showError("Model could not be loaded: ${e.message}")
            return
        }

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

        val brand = text("🌱 PEPPERGUARD AI", 17f, green)
        brand.typeface = android.graphics.Typeface.DEFAULT_BOLD

        val title = text("Protect your pepper plants.", 28f, white)
        title.typeface = android.graphics.Typeface.DEFAULT_BOLD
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

        status = text("Select a pepper leaf photo to begin.", 14f, Color.LTGRAY)
        status.setPadding(0, 16, 0, 0)

        root.addView(brand)
        root.addView(title)
        root.addView(subtitle)

        root.addView(
            preview,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                260
            ).apply {
                topMargin = 35
            }
        )

        root.addView(
            chooseButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 22
            }
        )

        root.addView(status)

        setContentView(root)
    }

    private fun classify(bitmap: Bitmap) {
        try {
            val resized = Bitmap.createScaledBitmap(
                bitmap,
                imageSize,
                imageSize,
                true
            )

            val input = ByteBuffer.allocateDirect(
                1 * imageSize * imageSize * 3 * 4
            ).order(ByteOrder.nativeOrder())

            val pixels = IntArray(imageSize * imageSize)
            resized.getPixels(
                pixels, 0, imageSize, 0, 0,
                imageSize, imageSize
            )

            for (pixel in pixels) {
                val r = Color.red(pixel)
                val g = Color.green(pixel)
                val b = Color.blue(pixel)

                input.putFloat(r / 127.5f - 1f)
                input.putFloat(g / 127.5f - 1f)
                input.putFloat(b / 127.5f - 1f)
            }

            val output = Array(1) {
                FloatArray(classCount)
            }

            interpreter.run(input, output)

            val scores = output[0]
            val bestIndex = scores.indices.maxByOrNull {
                scores[it]
            } ?: 0

            val confidence = scores[bestIndex] * 100f

            val result = StringBuilder()
            result.append("Prediction: ${classNames[bestIndex]}\n")
            result.append("Confidence: %.2f%%\n\n".format(confidence))

            if (confidence < 60f) {
                result.append(
                    "⚠️ Low confidence. Try a clearer leaf photo.\n\n"
                )
            }

            result.append("All class scores:\n")

            for (i in scores.indices) {
                result.append(
                    "${classNames[i]}: %.2f%%\n".format(scores[i] * 100f)
                )
            }

            status.text = result.toString()
            status.gravity = Gravity.START

        } catch (e: Exception) {
            status.text = "Prediction error: ${e.message}"
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val imageUri = data?.data

            if (imageUri != null) {
                try {
                    val bitmap = contentResolver.openInputStream(imageUri)?.use {
                        BitmapFactory.decodeStream(it)
                    }

                    if (bitmap != null) {
                        preview.setImageBitmap(bitmap)
                        status.text = "Analyzing leaf image..."
                        classify(bitmap)
                    } else {
                        status.text = "Could not read the selected image."
                    }

                } catch (e: Exception) {
                    status.text = "Image error: ${e.message}"
                }
            }
        }
    }

    private fun showError(message: String) {
        val error = TextView(this).apply {
            text = message
            textSize = 16f
            setTextColor(Color.RED)
            setPadding(24, 40, 24, 24)
        }
        setContentView(error)
    }

    override fun onDestroy() {
        if (::interpreter.isInitialized) {
            interpreter.close()
        }
        super.onDestroy()
    }
}
