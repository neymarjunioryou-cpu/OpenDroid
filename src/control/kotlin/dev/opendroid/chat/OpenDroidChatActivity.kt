package dev.opendroid.chat

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import dev.opendroid.providers.OpenDroidProvider
import dev.opendroid.providers.OpenDroidProviderVault
import dev.opendroid.providers.OpenDroidProvidersActivity
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

private data class OpenDroidTurn(val role: String, val content: String)

/**
 * OpenDroid-owned chat client. It talks directly to the selected OpenAI-compatible
 * provider rather than routing requests through the inherited upstream UI.
 */
class OpenDroidChatActivity : Activity() {
    private val pageColor = Color.rgb(12, 16, 27)
    private val panelColor = Color.rgb(23, 29, 44)
    private val userBubble = Color.rgb(32, 67, 70)
    private val assistantBubble = Color.rgb(23, 29, 44)
    private val accent = Color.rgb(119, 228, 196)
    private val primary = Color.rgb(244, 247, 252)
    private val muted = Color.rgb(164, 176, 195)

    private val worker = Executors.newSingleThreadExecutor()
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .callTimeout(100, TimeUnit.SECONDS)
        .build()
    private val turns = mutableListOf<OpenDroidTurn>()

    private lateinit var transcript: LinearLayout
    private lateinit var transcriptScroll: ScrollView
    private lateinit var composer: EditText
    private lateinit var sendButton: Button
    private lateinit var stopButton: Button
    private lateinit var providerLabel: TextView
    private lateinit var statusLabel: TextView
    @Volatile private var activeCall: Call? = null
    @Volatile private var requestCancelled = false
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = pageColor
        window.navigationBarColor = pageColor

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(10))
            setBackgroundColor(pageColor)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val heading = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        heading.addView(label("OPENDROID", 11, accent, true))
        heading.addView(label("Assistant", 23, primary, true))
        header.addView(heading, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(button("Provider", panelColor, primary) {
            startActivity(Intent(this, OpenDroidProvidersActivity::class.java))
        })
        root.addView(header)

        providerLabel = label("Checking active provider…", 12, muted)
        root.addView(providerLabel, margin(top = 5, bottom = 5))
        statusLabel = label("Your messages are sent to the active provider.", 12, muted)
        root.addView(statusLabel, margin(bottom = 8))

        transcript = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(2), dp(10), dp(2), dp(12))
        }
        transcriptScroll = ScrollView(this).apply {
            isFillViewport = true
            addView(transcript, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        root.addView(transcriptScroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val inputPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panelColor, 18, Color.rgb(48, 59, 78))
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        composer = EditText(this).apply {
            hint = "Message OpenDroid…"
            setHintTextColor(muted)
            setTextColor(primary)
            textSize = 16f
            minLines = 1
            maxLines = 5
            setPadding(dp(7), dp(7), dp(7), dp(7))
            background = null
            gravity = Gravity.TOP or Gravity.START
        }
        inputPanel.addView(composer)
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        stopButton = button("Stop", Color.rgb(62, 40, 46), Color.rgb(255, 170, 170)) {
            stopRequest()
        }.apply { isEnabled = false }
        sendButton = button("Send", accent, Color.rgb(12, 25, 28)) {
            sendMessage()
        }
        controls.addView(stopButton, LinearLayout.LayoutParams(0, dp(44), 1f).apply {
            marginEnd = dp(6)
        })
        controls.addView(sendButton, LinearLayout.LayoutParams(0, dp(44), 1f).apply {
            marginStart = dp(6)
        })
        inputPanel.addView(controls)
        root.addView(inputPanel, margin(top = 8))

        setContentView(root)
        refreshProviderLabel()
        showWelcome()

        intent.getStringExtra(EXTRA_INITIAL_PROMPT)
            ?.takeIf { it.isNotBlank() }
            ?.let { composer.setText(it) }
    }

    override fun onResume() {
        super.onResume()
        refreshProviderLabel()
    }

    private fun refreshProviderLabel() {
        val profile = try { OpenDroidProviderVault.activeProfile(this) } catch (_: Exception) { null }
        providerLabel.text = profile?.let { "Active: ${it.name} · ${it.model}" }
            ?: "No active provider. Configure a connection to start chatting."
        providerLabel.setTextColor(if (profile == null) Color.rgb(255, 190, 130) else accent)
    }

    private fun showWelcome() {
        if (turns.isNotEmpty()) return
        addBubble("assistant", "OpenDroid is ready. Configure an OpenAI-compatible provider, then send a message.")
    }

    private fun sendMessage() {
        if (busy) return
        val prompt = composer.text?.toString()?.trim().orEmpty()
        if (prompt.isBlank()) return

        val profile = try { OpenDroidProviderVault.activeProfile(this) } catch (error: Exception) {
            Toast.makeText(this, error.message ?: "Provider vault could not be read.", Toast.LENGTH_LONG).show()
            return
        }
        if (profile == null) {
            startActivity(Intent(this, OpenDroidProvidersActivity::class.java))
            Toast.makeText(this, "Add and activate a provider first.", Toast.LENGTH_LONG).show()
            return
        }

        try {
            validateEndpoint(profile)
        } catch (error: Exception) {
            Toast.makeText(this, error.message ?: "Provider URL is invalid.", Toast.LENGTH_LONG).show()
            return
        }

        composer.text.clear()
        hideKeyboard()
        turns.add(OpenDroidTurn("user", prompt))
        addBubble("user", prompt)
        setBusy(true)
        statusLabel.text = "Sending to ${profile.name}…"
        requestCancelled = false

        val payload = JSONObject()
            .put("model", profile.model)
            .put("messages", JSONArray().apply {
                turns.forEach { turn ->
                    put(JSONObject().put("role", turn.role).put("content", turn.content))
                }
            })
        worker.execute {
            var reply: String? = null
            var failure: String? = null
            try {
                val url = profile.baseUrl.trim().trimEnd('/') + "/chat/completions"
                val body = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                val builder = Request.Builder()
                    .url(url)
                    .post(body)
                    .header("Accept", "application/json")
                if (profile.apiKey.isNotBlank()) {
                    builder.header("Authorization", "Bearer ${profile.apiKey}")
                }
                val call = client.newCall(builder.build())
                activeCall = call
                if (requestCancelled) call.cancel()
                call.execute().use { response ->
                    val text = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        failure = when (response.code) {
                            401, 403 -> "Provider rejected the API key (HTTP ${response.code})."
                            404 -> "Chat endpoint not found (HTTP 404). Check the provider base URL."
                            429 -> "Provider rate limit or quota reached (HTTP 429)."
                            else -> "Provider request failed (HTTP ${response.code})."
                        }
                    } else {
                        reply = extractAssistantText(text)
                        if (reply.isNullOrBlank()) failure = "Provider returned an empty assistant response."
                    }
                }
            } catch (error: Exception) {
                failure = if (requestCancelled) "Request stopped." else
                    "Network request failed: ${error.message ?: error.javaClass.simpleName}"
            } finally {
                activeCall = null
            }

            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    setBusy(false)
                    if (!reply.isNullOrBlank()) {
                        turns.add(OpenDroidTurn("assistant", reply!!))
                        addBubble("assistant", reply!!)
                        statusLabel.text = "Response received from ${profile.name}."
                    } else {
                        val message = failure ?: "No response received."
                        statusLabel.text = message
                        addBubble("assistant", message)
                    }
                }
            }
        }
    }

    private fun extractAssistantText(raw: String): String? {
        val json = JSONObject(raw)
        val message = json.optJSONArray("choices")
            ?.optJSONObject(0)
            ?.optJSONObject("message") ?: return null
        val content = message.opt("content")
        return when (content) {
            is String -> content
            is JSONArray -> buildString {
                for (index in 0 until content.length()) {
                    val part = content.optJSONObject(index) ?: continue
                    append(part.optString("text"))
                }
            }
            else -> null
        }?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun validateEndpoint(profile: OpenDroidProvider) {
        val parsed = URL(profile.baseUrl.trim())
        require(parsed.userInfo == null && parsed.query == null && parsed.ref == null) {
            "Provider URL must not include credentials, query parameters, or fragments."
        }
        val secure = parsed.protocol.equals("https", true)
        val localHttp = parsed.protocol.equals("http", true) &&
            (parsed.host.equals("localhost", true) || parsed.host == "127.0.0.1" || parsed.host == "[::1]")
        require(secure || localHttp) {
            "Use HTTPS. Plain HTTP is allowed only for localhost testing."
        }
    }

    private fun stopRequest() {
        requestCancelled = true
        activeCall?.cancel()
        statusLabel.text = "Stopping request…"
        stopButton.isEnabled = false
    }

    private fun setBusy(value: Boolean) {
        busy = value
        sendButton.isEnabled = !value
        composer.isEnabled = !value
        stopButton.isEnabled = value
        sendButton.text = if (value) "Sending…" else "Send"
    }

    private fun addBubble(role: String, content: String) {
        val isUser = role == "user"
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = if (isUser) Gravity.END else Gravity.START
            setPadding(dp(2), dp(4), dp(2), dp(4))
        }
        val bubble = TextView(this).apply {
            text = content
            textSize = 15f
            setTextColor(primary)
            setLineSpacing(dp(4).toFloat(), 1f)
            setPadding(dp(13), dp(10), dp(13), dp(10))
            background = rounded(if (isUser) userBubble else assistantBubble, 16,
                if (isUser) userBubble else Color.rgb(48, 59, 78))
        }
        outer.addView(bubble, LinearLayout.LayoutParams(
            (resources.displayMetrics.widthPixels * 0.84f).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        transcript.addView(outer)
        transcriptScroll.post { transcriptScroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun button(title: String, bg: Int, fg: Int, action: () -> Unit) =
        Button(this).apply {
            text = title
            textSize = 14f
            isAllCaps = false
            setTextColor(fg)
            background = rounded(bg, 13, bg)
            minHeight = dp(42)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            stateListAnimator = null
            setOnClickListener { action() }
        }

    private fun label(value: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setLineSpacing(dp(3).toFloat(), 1f)
        }

    private fun rounded(color: Int, radius: Int, stroke: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), stroke)
    }

    private fun margin(top: Int = 0, bottom: Int = 0) =
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(top)
            bottomMargin = dp(bottom)
        }

    private fun hideKeyboard() {
        (getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
            ?.hideSoftInputFromWindow(composer.windowToken, 0)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        activeCall?.cancel()
        worker.shutdownNow()
        client.dispatcher.cancelAll()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_INITIAL_PROMPT = "dev.opendroid.chat.INITIAL_PROMPT"
    }
}
