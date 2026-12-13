package com.pepperguard.ai

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale

class MainActivity : Activity() {

    private val forest = Color.rgb(16, 43, 34)
    private val green = Color.rgb(71, 123, 84)
    private val lightGreen = Color.rgb(181, 221, 176)
    private val cream = Color.rgb(244, 246, 239)
    private val darkText = Color.rgb(25, 58, 43)
    private val muted = Color.rgb(113, 129, 115)
    private val white = Color.WHITE

    private lateinit var interpreter: Interpreter
    private lateinit var classNames: List<String>
    private lateinit var preview: ImageView
    private lateinit var analyzeButton: Button
    private lateinit var status: TextView
    private lateinit var resultContainer: LinearLayout

    private var selectedBitmap: Bitmap? = null

    private val imageSize = 224
    private val classCount = 6

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun label(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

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

        window.statusBarColor = forest
        window.navigationBarColor = forest

        buildInterface()
    }

    private fun buildInterface() {

        val scroll = ScrollView(this).apply {
            setBackgroundColor(cream)
            isFillViewport = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cream)
        }

        // HEADER

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(20))
            setBackgroundColor(forest)
        }

        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val brand = label("🌱 PepperGuard", 21f, lightGreen, true)

        val badge = TextView(this).apply {
            text = "AI POWERED"
            textSize = 11f
            setTextColor(Color.rgb(100, 220, 135))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = rounded(Color.rgb(20, 67, 48), 20)
        }

        brandRow.addView(
            brand,
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        brandRow.addView(badge)

        header.addView(brandRow)

        val title = label(
            "Your plants, protected.",
            27f,
            white,
            true
        ).apply {
            setPadding(0, dp(24), 0, dp(8))
        }

        header.addView(title)

        header.addView(
            label(
                "Smart pepper leaf disease detection.",
                15f,
                Color.rgb(197, 216, 203)
            )
        )

        // HERO AREA

        val hero = FrameLayout(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(40, 91, 55),
                    Color.rgb(17, 59, 40),
                    Color.rgb(86, 125, 64)
                )
            ).apply {
                cornerRadius = dp(16).toFloat()
            }
        }

        val heroText = TextView(this).apply {
            text = "🌿"
            textSize = 76f
            gravity = Gravity.CENTER
        }

        hero.addView(
            heroText,
            FrameLayout.LayoutParams(-1, -1)
        )

        header.addView(
            hero,
            LinearLayout.LayoutParams(-1, dp(205)).apply {
                topMargin = dp(18)
            }
        )

        root.addView(header)

        // CONTENT

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(28))
            setBackgroundColor(cream)
        }

        content.addView(
            label("Analyze your leaf", 21f, darkText, true)
        )

        content.addView(
            label(
                "Upload a photo to identify possible diseases.",
                14f,
                muted
            ).apply {
                setPadding(0, dp(8), 0, dp(16))
            }
        )

        // UPLOAD CARD

        val uploadBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(22), dp(16), dp(22))
            background = rounded(Color.rgb(249, 250, 245), 18)

            setOnClickListener {
                choosePhoto()
            }
        }

        uploadBox.addView(
            label("＋", 36f, green, true)
        )

        uploadBox.addView(
            label("Upload leaf photo", 17f, darkText, true)
                .apply {
                    setPadding(0, dp(8), 0, dp(5))
                }
        )

        uploadBox.addView(
            label(
                "Choose an image from your gallery",
                13f,
                muted
            )
        )

        content.addView(
            uploadBox,
            LinearLayout.LayoutParams(-1, dp(142))
        )

        // IMAGE PREVIEW

        preview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = rounded(Color.LTGRAY, 14)
            visibility = View.GONE
            contentDescription = "Selected pepper leaf image"
        }

        content.addView(
            preview,
            LinearLayout.LayoutParams(-1, dp(190)).apply {
                topMargin = dp(14)
            }
        )

        // ANALYZE BUTTON

        analyzeButton = Button(this).apply {
            text = "ANALYZE LEAF"
            textSize = 15f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(green, 14)
            isEnabled = false
            alpha = 0.5f

            setOnClickListener {
                selectedBitmap?.let {
                    status.text = "Analyzing leaf image..."
                    status.visibility = View.VISIBLE
                    classify(it)
                }
            }
        }

        content.addView(
            analyzeButton,
            LinearLayout.LayoutParams(-1, dp(58)).apply {
                topMargin = dp(14)
            }
        )

        // STATUS

        status = label(
            "Select a leaf photo to begin.",
            14f,
            muted
        ).apply {
            visibility = View.GONE
            setPadding(0, dp(12), 0, dp(8))
        }

        content.addView(status)

        // RESULTS TITLE

        content.addView(
            label("Analysis result", 18f, darkText, true)
                .apply {
                    setPadding(0, dp(20), 0, dp(12))
                }
        )

        // RESULTS CARD

        resultContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(16), dp(15), dp(16))
            background = rounded(white, 16)
            visibility = View.GONE
        }

        content.addView(resultContainer)

        root.addView(content)
        scroll.addView(root)

        setContentView(scroll)
    }

    private fun choosePhoto() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
        }
        startActivityForResult(intent, 100)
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
                imageSize * imageSize * 3 * 4
            ).order(ByteOrder.nativeOrder())

            val pixels = IntArray(imageSize * imageSize)

            resized.getPixels(
                pixels, 0, imageSize,
                0, 0, imageSize, imageSize
            )

            for (pixel in pixels) {
                input.putFloat(Color.red(pixel) / 127.5f - 1f)
                input.putFloat(Color.green(pixel) / 127.5f - 1f)
                input.putFloat(Color.blue(pixel) / 127.5f - 1f)
            }

            input.rewind()

            val output = Array(1) {
                FloatArray(classCount)
            }

            interpreter.run(input, output)

            val scores = output[0]

            val bestIndex = scores.indices.maxByOrNull {
                scores[it]
            } ?: 0

            val confidence = scores[bestIndex] * 100f

            showResults(bestIndex, confidence, scores)

        } catch (e: Exception) {
            status.text = "Prediction error: ${e.message}"
            status.visibility = View.VISIBLE
        }
    }

    private fun showResults(
        bestIndex: Int,
        confidence: Float,
        scores: FloatArray
    ) {
        resultContainer.removeAllViews()
        resultContainer.visibility = View.VISIBLE

        val name = classNames[bestIndex]
            .replace("PepperBell_", "")
            .replace("_", " ")

        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        titleRow.addView(
            label(name, 18f, darkText, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val confidenceBadge = TextView(this).apply {
            text = if (confidence < 60f) {
                "Low confidence"
            } else {
                "Prediction"
            }

            textSize = 11f

            setTextColor(
                if (confidence < 60f)
                    Color.rgb(156, 73, 30)
                else
                    green
            )

            setPadding(dp(9), dp(6), dp(9), dp(6))

            background = rounded(
                if (confidence < 60f)
                    Color.rgb(255, 235, 220)
                else
                    Color.rgb(226, 241, 226),
                20
            )
        }

        titleRow.addView(confidenceBadge)
        resultContainer.addView(titleRow)

        resultContainer.addView(
            label(
                String.format(Locale.US, "%.2f%%", confidence),
                29f,
                green,
                true
            ).apply {
                setPadding(0, dp(12), 0, dp(8))
            }
        )

        addScoreBar(resultContainer, confidence, green)

        resultContainer.addView(
            label(
                if (confidence < 60f)
                    "⚠ Low confidence. Try a clearer leaf photo."
                else
                    "Model confidence score",
                13f,
                muted
            ).apply {
                setPadding(0, dp(9), 0, dp(16))
            }
        )

        resultContainer.addView(
            label("All class scores", 16f, darkText, true)
                .apply {
                    setPadding(0, dp(8), 0, dp(12))
                }
        )

        for (i in scores.indices) {

            val className = classNames[i]
                .replace("PepperBell_", "")
                .replace("_", " ")

            val score = scores[i] * 100f

            resultContainer.addView(
                label(
                    className,
                    13f,
                    darkText,
                    i == bestIndex
                )
            )

            resultContainer.addView(
                label(
                    String.format(Locale.US, "%.2f%%", score),
                    12f,
                    muted
                ).apply {
                    gravity = Gravity.END
                    setPadding(0, dp(3), 0, dp(3))
                }
            )

            addScoreBar(
                resultContainer,
                score,
                if (i == bestIndex) green else lightGreen
            )

            resultContainer.addView(
                View(this),
                LinearLayout.LayoutParams(-1, dp(10))
            )
        }

        status.visibility = View.GONE
    }

    private fun addScoreBar(
        parent: LinearLayout,
        score: Float,
        color: Int
    ) {
        val bar = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 1000
            progress = (score * 10).toInt()

            progressTintList =
                android.content.res.ColorStateList.valueOf(color)

            progressBackgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    Color.rgb(229, 237, 228)
                )
        }

        parent.addView(
            bar,
            LinearLayout.LayoutParams(-1, dp(8))
        )
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {

            val imageUri = data?.data ?: return

            try {
                val bitmap = contentResolver
                    .openInputStream(imageUri)?.use {
                        BitmapFactory.decodeStream(it)
                    }

                if (bitmap != null) {

                    selectedBitmap = bitmap

                    preview.setImageBitmap(bitmap)
                    preview.visibility = View.VISIBLE

                    analyzeButton.isEnabled = true
                    analyzeButton.alpha = 1f

                    status.text = "Photo selected. Ready to analyze."
                    status.visibility = View.VISIBLE

                    resultContainer.visibility = View.GONE

                } else {
                    status.text = "Could not read the selected image."
                    status.visibility = View.VISIBLE
                }

            } catch (e: Exception) {
                status.text = "Image error: ${e.message}"
                status.visibility = View.VISIBLE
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
