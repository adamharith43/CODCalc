package com.example.codcalc

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        findViewById<TextView>(R.id.tvGithub).setOnClickListener {
            val url = "https://github.com/adamharith43/CODCalc"
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
        findViewById<Button>(R.id.btnBackAbout).setOnClickListener { finish() }
    }
}