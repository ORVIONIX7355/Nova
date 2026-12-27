package com.nova.app

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class SettingsActivity : Activity() {
    private lateinit var box: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("nova", MODE_PRIVATE)
        box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(40, 40, 40, 40)

        val key = field("Gemini API Key", prefs.getString("key", "")!!)
        key.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        val load = button("Key जाँचें और Model लाएँ")
        val saved = prefs.getString("model", "")!!
        val model = spinner("AI Model", if (saved == "") listOf() else listOf(saved), saved)
        val voice = spinner("आवाज़", listOf("Puck", "Charon", "Kore", "Fenrir",
            "Aoede", "Leda", "Orus", "Zephyr"), prefs.getString("voice", "Aoede")!!)
        val mode = spinner("Personality", listOf("Assistant", "दोस्त", "Teacher"),
            prefs.getString("mode", "Assistant")!!)
        val name = field("आपका नाम", prefs.getString("name", "")!!)

        load.setOnClickListener {
            val k = key.text.toString().trim()
            load.text = "जाँच हो रही है..."
            Thread {
                try {
                    val c = URL("https://generativelanguage.googleapis.com/v1beta/models?pageSize=1000")
                        .openConnection() as HttpURLConnection
                    c.setRequestProperty("x-goog-api-key", k)
                    c.connectTimeout = 15000
                    c.readTimeout = 15000
                    if (c.responseCode != 200) throw Exception("Error ${c.responseCode}")
                    val all = JSONObject(c.inputStream.bufferedReader().readText())
                        .getJSONArray("models")
                    val live = (0 until all.length()).map { all.getJSONObject(it) }
                        .filter { it.optString("supportedGenerationMethods").contains("bidiGenerateContent") }
                        .map { it.getString("name").removePrefix("models/") }
                    runOnUiThread {
                        model.adapter = list(live)
                        load.text = "✅ ${live.size} Live model मिले"
                    }
                } catch (e: Exception) {
                    runOnUiThread { load.text = "❌ ${e.message}. दोबारा दबाएँ" }
                }
            }.start()
        }

        button("Save करें").setOnClickListener {
            prefs.edit()
                .putString("key", key.text.toString().trim())
                .putString("model", model.selectedItem?.toString() ?: "")
                .putString("voice", voice.selectedItem.toString())
                .putString("mode", mode.selectedItem.toString())
                .putString("name", name.text.toString().trim())
                .apply()
            Toast.makeText(this, "Save हो गया", Toast.LENGTH_SHORT).show()
            finish()
        }

        val scroll = ScrollView(this)
        scroll.addView(box)
        setContentView(scroll)
    }

    private fun label(t: String) {
        val v = TextView(this)
        v.text = t
        v.setPadding(0, 30, 0, 0)
        box.addView(v)
    }
    private fun field(t: String, value: String): EditText {
        label(t)
        val v = EditText(this)
        v.setText(value)
        box.addView(v)
        return v
    }
    private fun button(t: String): Button {
        val v = Button(this)
        v.text = t
        box.addView(v)
        return v
    }
    private fun list(items: List<String>) =
        ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)
    private fun spinner(t: String, items: List<String>, value: String): Spinner {
        label(t)
        val v = Spinner(this)
        v.adapter = list(items)
        v.setSelection(maxOf(0, items.indexOf(value)))
        box.addView(v)
        return v
    }
}
