package com.example.codcalc

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryActivity : AppCompatActivity() {

    private lateinit var tvEmpty: TextView
    private lateinit var cardSaved: View
    private lateinit var tvSavedDate: TextView
    private lateinit var tvSavedFee: TextView
    private lateinit var tvSavedTotal: TextView
    private lateinit var tvSavedDetails: TextView
    private lateinit var tvSavedZone: TextView
    private lateinit var btnShareSaved: Button
    private lateinit var btnClear: Button

    private var quote: SavedQuote? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        tvEmpty = findViewById(R.id.tvEmpty)
        cardSaved = findViewById(R.id.cardSaved)
        tvSavedDate = findViewById(R.id.tvSavedDate)
        tvSavedFee = findViewById(R.id.tvSavedFee)
        tvSavedTotal = findViewById(R.id.tvSavedTotal)
        tvSavedDetails = findViewById(R.id.tvSavedDetails)
        tvSavedZone = findViewById(R.id.tvSavedZone)
        btnShareSaved = findViewById(R.id.btnShareSaved)
        btnClear = findViewById(R.id.btnClear)

        btnShareSaved.setOnClickListener { shareSaved() }
        btnClear.setOnClickListener {
            QuoteStorage.clear(this)
            Toast.makeText(this, "Saved quote cleared", Toast.LENGTH_SHORT).show()
            showQuote()
        }
        findViewById<Button>(R.id.btnBackHistory).setOnClickListener { finish() }

        showQuote()
    }

    private fun showQuote() {
        val q = QuoteStorage.load(this)
        quote = q

        if (q == null) {
            tvEmpty.visibility = View.VISIBLE
            cardSaved.visibility = View.GONE
            btnShareSaved.isEnabled = false
            btnClear.isEnabled = false
            return
        }

        tvEmpty.visibility = View.GONE
        cardSaved.visibility = View.VISIBLE
        btnShareSaved.isEnabled = true
        btnClear.isEnabled = true

        val date = SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault())
            .format(Date(q.timestamp))
        tvSavedDate.text = "Saved on $date"
        tvSavedFee.text = if (q.freeDelivery)
            "Delivery fee: RM0.00 — Free Delivery Applied"
        else
            String.format(Locale.US, "Delivery fee: RM%.2f", q.deliveryFee)
        tvSavedTotal.text = String.format(Locale.US, "Total payable: RM%.2f", q.grandTotal)
        tvSavedDetails.text = String.format(
            Locale.US, "Order: RM%.2f  |  %.1f km  |  %s",
            q.subtotal, q.distanceKm, q.vehicle
        )
        tvSavedZone.text = "Zone: ${q.zone}"
    }

    private fun shareSaved() {
        val q = quote ?: return
        val feeText = if (q.freeDelivery) "FREE"
        else String.format(Locale.US, "RM%.2f", q.deliveryFee)

        val message = String.format(
            Locale.US,
            "CODCalc Quote | Order: RM%.2f | Delivery (%.1f km, %s): %s | Total Payable: RM%.2f (%s)",
            q.subtotal, q.distanceKm, q.vehicle, feeText, q.grandTotal, q.zone
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "CODCalc Quote")
            putExtra(Intent.EXTRA_TEXT, message)
        }
        startActivity(Intent.createChooser(intent, "Share quote via"))
    }
}