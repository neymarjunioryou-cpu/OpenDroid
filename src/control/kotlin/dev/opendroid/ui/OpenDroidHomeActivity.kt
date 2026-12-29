package dev.opendroid.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import dev.opendroid.chat.OpenDroidChatActivity
import dev.opendroid.providers.OpenDroidProvidersActivity

/**
 * OpenDroid-owned entry screen.
 *
 * The automation engine behind the assistant is still a separately attributed
 * upstream foundation. This screen is the first OpenDroid-authored product layer.
 */
class OpenDroidHomeActivity : Activity() {
    private val page = Color.rgb(12, 16, 27)
    private val panel = Color.rgb(23, 29, 44)
    private val accent = Color.rgb(119, 228, 196)
    private val primary = Color.rgb(244, 247, 252)
    private val muted = Color.rgb(164, 176, 195)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = page
        window.navigationBarColor = page

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(28))
            background = solid(page)
        }

        content.addView(label("OPENDROID", 13, accent, true).apply {
            letterSpacing = 0.18f
        })
        content.addView(label("Your Android assistant.", 29, primary, true).apply {
            setPadding(0, dp(12), 0, dp(6))
        })
        content.addView(label(
            "A single workspace for AI models, screen-aware help, and actions you approve.",
            15, muted
        ))

        val statusCard = card().apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        statusCard.addView(label("DEVELOPMENT BUILD", 11, accent, true))
        statusCard.addView(label(
            "OpenDroid now has its own provider registry, encrypted API-key vault, and provider-backed chat. Screen-aware automation and the independent task engine are still under development.",
            14, primary
        ).apply { setPadding(0, dp(8), 0, 0) })
        content.addView(statusCard, margin(top = 22, bottom = 20))

        content.addView(label("Start with a task", 19, primary, true))
        val prompt = EditText(this).apply {
            hint = "What do you want the assistant to do?"
            setHintTextColor(muted)
            setTextColor(primary)
            textSize = 16f
            minLines = 2
            maxLines = 4
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(panel, 16, Color.rgb(58, 69, 89))
        }
        content.addView(prompt, margin(top = 12, bottom = 10))

        content.addView(actionButton("Open assistant", accent, Color.rgb(12, 25, 28)) {
            val text = prompt.text?.toString()?.trim().orEmpty()
            startActivity(Intent(this, OpenDroidChatActivity::class.java).apply {
                putExtra(OpenDroidChatActivity.EXTRA_INITIAL_PROMPT, text)
            })
        }, margin(bottom = 10))

        content.addView(actionButton("Configure AI model", panel, primary) {
            startActivity(Intent(this, OpenDroidProvidersActivity::class.java))
        }, margin(bottom = 22))

        content.addView(label("OpenDroid is being built in stages", 19, primary, true))
        val milestones = listOf(
            "Provider and chat layer" to "Implemented: saved OpenAI-compatible providers, encrypted API-key storage, GET /models tests, and direct chat completions.",
            "Task engine" to "Next: OpenDroid-owned action planning, previews, progress, cancellation, and result verification.",
            "Android integration" to "Screen understanding and Accessibility actions behind explicit permission and confirmation; still in development."
        )
        milestones.forEach { (title, description) ->
            val block = card().apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(13), dp(14), dp(13))
                addView(label(title, 15, accent, true))
                addView(label(description, 13, muted).apply {
                    setPadding(0, dp(6), 0, 0)
                })
            }
            content.addView(block, margin(top = 10))
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setBackgroundColor(page)
            addView(content, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        setContentView(scroll)
    }

    private fun label(value: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setLineSpacing(dp(3).toFloat(), 1f)
        }

    private fun card() = LinearLayout(this).apply {
        background = rounded(panel, 18, Color.rgb(41, 51, 68))
    }

    private fun actionButton(
        title: String,
        backgroundColor: Int,
        textColor: Int,
        action: () -> Unit
    ) = Button(this).apply {
        text = title
        textSize = 15f
        isAllCaps = false
        setTextColor(textColor)
        background = rounded(backgroundColor, 15, backgroundColor)
        minHeight = dp(52)
        setPadding(dp(14), dp(8), dp(14), dp(8))
        stateListAnimator = null
        setOnClickListener { action() }
    }

    private fun solid(color: Int) = GradientDrawable().apply {
        setColor(color)
    }

    private fun rounded(color: Int, radius: Int, stroke: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), stroke)
    }

    private fun margin(top: Int = 0, bottom: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(top)
            bottomMargin = dp(bottom)
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    companion object {
    }
}
