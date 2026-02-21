package com.example.mymeteo

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("UmbrellaPrefs", Context.MODE_PRIVATE)

        val editLat = findViewById<EditText>(R.id.edit_lat)
        val editLon = findViewById<EditText>(R.id.edit_lon)
        val editStart = findViewById<EditText>(R.id.edit_start)
        val editEnd = findViewById<EditText>(R.id.edit_end)
        val textSlots = findViewById<TextView>(R.id.text_slots_list)

        // Charger les valeurs existantes
        editLat.setText(prefs.getString("lat", "47.24"))
        editLon.setText(prefs.getString("lon", "6.02"))
        updateSlotsDisplay(textSlots, prefs.getString("slots_json", "[]")!!)

        // SAUVEGARDER COORDONNÉES
        findViewById<Button>(R.id.btn_save_coords).setOnClickListener {
            prefs.edit().apply {
                putString("lat", editLat.text.toString())
                putString("lon", editLon.text.toString())
                apply()
            }
            Toast.makeText(this, "Localisation sauvée", Toast.LENGTH_SHORT).show()
        }

        // AJOUTER UN CRÉNEAU
        findViewById<Button>(R.id.btn_add_slot).setOnClickListener {
            val start = editStart.text.toString().toIntOrNull()
            val end = editEnd.text.toString().toIntOrNull()

            if (start != null && end != null) {
                val array = JSONArray(prefs.getString("slots_json", "[]"))
                val newSlot = JSONObject().apply {
                    put("start", start)
                    put("end", end)
                }
                array.put(newSlot)
                prefs.edit().putString("slots_json", array.toString()).apply()
                updateSlotsDisplay(textSlots, array.toString())
            }
        }

        // TOUT EFFACER
        findViewById<Button>(R.id.btn_clear_slots).setOnClickListener {
            prefs.edit().putString("slots_json", "[]").apply()
            updateSlotsDisplay(textSlots, "[]")
        }
    }

    private fun updateSlotsDisplay(textView: TextView, jsonString: String) {
        val array = JSONArray(jsonString)
        val sb = StringBuilder("Créneaux configurés :\n")
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            sb.append("- ${obj.getInt("start")}h à ${obj.getInt("end")}h\n")
        }
        textView.text = if (array.length() == 0) "Aucun créneau" else sb.toString()
    }
}