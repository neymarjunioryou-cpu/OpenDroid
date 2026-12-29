package dev.opendroid.providers

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URL
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** OpenDroid-owned provider registry and OpenAI-compatible GET /models tester. */
class OpenDroidProvidersActivity : Activity() {
    private val pageColor = Color.rgb(12, 16, 27)
    private val panelColor = Color.rgb(23, 29, 44)
    private val borderColor = Color.rgb(48, 59, 78)
    private val accentColor = Color.rgb(119, 228, 196)
    private val textColor = Color.rgb(244, 247, 252)
    private val mutedColor = Color.rgb(164, 176, 195)
    private val worker = Executors.newSingleThreadExecutor()
    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    private lateinit var nameInput: EditText
    private lateinit var endpointInput: EditText
    private lateinit var modelInput: EditText
    private lateinit var keyInput: EditText
    private lateinit var status: TextView
    private lateinit var profilesList: LinearLayout
    private lateinit var testButton: Button
    private lateinit var saveButton: Button
    private var editingId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = pageColor
        window.navigationBarColor = pageColor

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(24))
            setBackgroundColor(pageColor)
        }
        page.addView(label("OPENDROID / PROVIDERS", 12, accentColor, true))
        page.addView(label("AI connections", 28, textColor, true).apply {
            setPadding(0, dp(8), 0, dp(5))
        })
        page.addView(label(
            "Manage OpenAI-compatible endpoints. API keys are encrypted with Android Keystore on this device.",
            14, mutedColor
        ))

        val form = card().apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        form.addView(label("Provider details", 17, textColor, true))
        nameInput = field("Provider name")
        endpointInput = field("Base URL", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI)
        modelInput = field("Model ID")
        keyInput = field("API key (stored encrypted)", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        form.addView(nameInput, margin(top = 12))
        form.addView(endpointInput, margin(top = 9))
        form.addView(modelInput, margin(top = 9))
        form.addView(keyInput, margin(top = 9))

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        testButton = actionButton("Test connection", panelColor, textColor) { testConnection() }
        saveButton = actionButton("Save provider", accentColor, Color.rgb(12, 25, 28)) { saveProvider() }
        actions.addView(testButton, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(6) })
        actions.addView(saveButton, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginStart = dp(6) })
        form.addView(actions, margin(top = 12))

        status = label(
            "Tests use GET /models and do not send a chat prompt or generate model tokens.",
            13, mutedColor
        )
        form.addView(status, margin(top = 12))
        page.addView(form, margin(top = 18))

        page.addView(label("Saved providers", 19, textColor, true).apply {
            setPadding(0, dp(22), 0, dp(8))
        })
        profilesList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(profilesList)
        page.addView(label(
            "The selected profile is stored locally. Connecting this registry to the OpenDroid-owned task engine is the next integration step.",
            12, mutedColor
        ).apply { setPadding(0, dp(18), 0, 0) })

        setContentView(ScrollView(this).apply {
            isFillViewport = true
            addView(page, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        })
        endpointInput.setText("https://api.example.com/v1")
        modelInput.setText("model-name")
        reloadProfiles()
    }

    private fun field(title: String, type: Int = InputType.TYPE_CLASS_TEXT) =
        EditText(this).apply {
            hint = title
            setHintTextColor(mutedColor)
            setTextColor(textColor)
            textSize = 15f
            setSingleLine(true)
            inputType = type
            setPadding(dp(13), dp(11), dp(13), dp(11))
            background = rounded(panelColor, 13, borderColor)
        }

    private fun saveProvider() {
        val profile = readForm() ?: return
        try {
            OpenDroidProviderVault.save(this, profile)
            editingId = profile.id
            saveButton.text = "Update provider"
            showStatus("Saved ${profile.name}. API key encrypted at rest.")
            reloadProfiles()
            hideKeyboard()
        } catch (error: Exception) {
            showStatus(error.message ?: "Could not save provider settings.", true)
        }
    }

    private fun testConnection() {
        val profile = readForm() ?: return
        val modelsUrl = try {
            validateEndpoint(profile.baseUrl)
            profile.baseUrl.trim().trimEnd('/') + "/models"
        } catch (error: Exception) {
            showStatus(error.message ?: "Enter a valid HTTPS base URL.", true)
            return
        }

        setBusy(true)
        showStatus("Testing ${profile.name} at /models…")
        worker.execute {
            val message = try {
                val builder = Request.Builder().url(modelsUrl).get().header("Accept", "application/json")
                if (profile.apiKey.isNotBlank()) {
                    builder.header("Authorization", "Bearer ${profile.apiKey}")
                }
                http.newCall(builder.build()).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        when (response.code) {
                            401, 403 -> "Authentication rejected (HTTP ${response.code}). Check the API key and provider permissions."
                            404 -> "The provider did not expose /models at this base URL (HTTP 404). Check the URL."
                            else -> "Provider returned HTTP ${response.code}."
                        }
                    } else {
                        val models = try {
                            val json = JSONObject(body)
                            json.optJSONArray("data") ?: json.optJSONArray("models")
                        } catch (_: Exception) {
                            null
                        }
                        val ids = models?.let { array ->
                            (0 until array.length()).mapNotNull { index ->
                                val item = array.optJSONObject(index)
                                item?.optString("id")?.takeIf { it.isNotBlank() }
                                    ?: item?.optString("name")?.takeIf { it.isNotBlank() }
                            }
                        }.orEmpty()
                        when {
                            ids.isEmpty() -> "Connected (HTTP ${response.code}), but the model catalogue was not readable."
                            ids.contains(profile.model) ->
                                "Connected. Model '${profile.model}' is listed (${ids.size} models returned)."
                            else ->
                                "Connected, but '${profile.model}' was not listed (${ids.size} models returned). Check the model ID."
                        }
                    }
                }
            } catch (error: Exception) {
                "Connection failed: ${error.message ?: error.javaClass.simpleName}"
            }

            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    setBusy(false)
                    val failed = message.startsWith("Connection failed") ||
                        message.startsWith("Authentication rejected") ||
                        message.startsWith("Provider returned") ||
                        message.startsWith("The provider did not")
                    showStatus(message, failed)
                }
            }
        }
    }

    private fun readForm(): OpenDroidProvider? {
        val name = nameInput.text?.toString()?.trim().orEmpty()
        val base = endpointInput.text?.toString()?.trim().orEmpty()
        val model = modelInput.text?.toString()?.trim().orEmpty()
        if (name.isBlank()) return invalid("Enter a provider name.")
        if (base.isBlank()) return invalid("Enter the provider's base URL.")
        if (model.isBlank()) return invalid("Enter the model ID.")
        return OpenDroidProvider(
            id = editingId ?: UUID.randomUUID().toString(),
            name = name,
            baseUrl = base,
            model = model,
            apiKey = keyInput.text?.toString()?.trim().orEmpty()
        )
    }

    private fun validateEndpoint(value: String) {
        val parsed = URL(value.trim())
        require(parsed.userInfo == null && parsed.query == null && parsed.ref == null) {
            "Do not put credentials, query parameters, or fragments in the base URL."
        }
        val secure = parsed.protocol.equals("https", true)
        val localHttp = parsed.protocol.equals("http", true) &&
            (parsed.host.equals("localhost", true) || parsed.host == "127.0.0.1" || parsed.host == "[::1]")
        require(secure || localHttp) {
            "Use HTTPS. Plain HTTP is allowed only for localhost testing."
        }
    }

    private fun invalid(message: String): OpenDroidProvider? {
        showStatus(message, true)
        return null
    }

    private fun reloadProfiles() {
        profilesList.removeAllViews()
        val profiles = try {
            OpenDroidProviderVault.profiles(this)
        } catch (error: Exception) {
            showStatus(error.message ?: "Could not read saved providers.", true)
            emptyList()
        }
        val active = try { OpenDroidProviderVault.activeId(this) } catch (_: Exception) { null }

        if (profiles.isEmpty()) {
            profilesList.addView(label("No providers saved yet.", 14, mutedColor).apply {
                setPadding(dp(4), dp(8), dp(4), dp(8))
            })
            return
        }

        profiles.forEach { profile ->
            val item = card().apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(13), dp(12), dp(13), dp(12))
                addView(label(profile.name, 16, textColor, true))
                addView(label("${profile.model}\n${profile.baseUrl}", 12, mutedColor).apply {
                    setPadding(0, dp(5), 0, dp(8))
                })
                val row = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                row.addView(actionButton(
                    if (profile.id == active) "Active" else "Use",
                    if (profile.id == active) accentColor else panelColor,
                    if (profile.id == active) Color.rgb(12, 25, 28) else textColor
                ) {
                    try {
                        OpenDroidProviderVault.activate(this@OpenDroidProvidersActivity, profile.id)
                        reloadProfiles()
                        showStatus("Active provider: ${profile.name}.")
                    } catch (error: Exception) {
                        showStatus(error.message ?: "Could not activate provider.", true)
                    }
                }, LinearLayout.LayoutParams(0, dp(42), 1f).apply { marginEnd = dp(5) })
                row.addView(actionButton("Edit", panelColor, textColor) {
                    editingId = profile.id
                    nameInput.setText(profile.name)
                    endpointInput.setText(profile.baseUrl)
                    modelInput.setText(profile.model)
                    keyInput.setText(profile.apiKey)
                    saveButton.text = "Update provider"
                    showStatus("Editing ${profile.name}.")
                }, LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                    marginStart = dp(5)
                    marginEnd = dp(5)
                })
                row.addView(actionButton("Delete", panelColor, mutedColor) {
                    try {
                        OpenDroidProviderVault.delete(this@OpenDroidProvidersActivity, profile.id)
                        if (editingId == profile.id) clearForm()
                        reloadProfiles()
                        showStatus("Deleted ${profile.name}.")
                    } catch (error: Exception) {
                        showStatus(error.message ?: "Could not delete provider.", true)
                    }
                }, LinearLayout.LayoutParams(0, dp(42), 1f).apply { marginStart = dp(5) })
                addView(row)
            }
            profilesList.addView(item, margin(top = 8))
        }
    }

    private fun clearForm() {
        editingId = null
        nameInput.text.clear()
        endpointInput.setText("https://api.example.com/v1")
        modelInput.setText("model-name")
        keyInput.text.clear()
        saveButton.text = "Save provider"
    }

    private fun setBusy(busy: Boolean) {
        testButton.isEnabled = !busy
        saveButton.isEnabled = !busy
        testButton.text = if (busy) "Testing…" else "Test connection"
    }

    private fun showStatus(message: String, error: Boolean = false) {
        status.text = message
        status.setTextColor(if (error) Color.rgb(255, 145, 145) else accentColor)
    }

    private fun hideKeyboard() {
        (getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
            ?.hideSoftInputFromWindow(nameInput.windowToken, 0)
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
        background = rounded(panelColor, 17, borderColor)
    }

    private fun actionButton(title: String, bg: Int, fg: Int, action: () -> Unit) =
        Button(this).apply {
            text = title
            textSize = 13f
            isAllCaps = false
            setTextColor(fg)
            background = rounded(bg, 13, bg)
            minHeight = dp(42)
            setPadding(dp(8), dp(5), dp(8), dp(5))
            stateListAnimator = null
            setOnClickListener { action() }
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

    override fun onDestroy() {
        worker.shutdownNow()
        http.dispatcher.cancelAll()
        super.onDestroy()
    }
}
