package fr.stopsnap

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        status = TextView(this).apply { textSize = 20f; gravity = Gravity.CENTER }
        val help = TextView(this).apply {
            textSize = 15f
            gravity = Gravity.CENTER
            text = "\nActive « StopSnap » dans Accessibilité.\n" +
                "Spotlight et les Stories d'inconnus seront fermés automatiquement.\n" +
                "Les Stories de tes amis restent visibles.\n"
        }
        val button = Button(this).apply {
            text = "Ouvrir les réglages d'accessibilité"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            addView(status); addView(help); addView(button)
        })
    }

    override fun onResume() {
        super.onResume()
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?.contains("$packageName/") == true
        status.text = if (enabled) "✅ Blocage actif" else "❌ Blocage désactivé"
    }
}
