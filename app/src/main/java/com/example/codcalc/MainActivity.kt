package com.example.codcalc

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import java.util.Locale
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    private lateinit var etDistance: EditText
    private lateinit var etSubtotal: EditText
    private lateinit var rgVehicle: RadioGroup
    private lateinit var cbPeak: CheckBox
    private lateinit var cbRain: CheckBox
    private lateinit var cardResult: View
    private lateinit var tvFee: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvZone: TextView
    private lateinit var tvNote: TextView

    // Kept for Steps 5 and 6 (save + share)
    private var lastResult: QuoteResult? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        // Keep the app in light mode so the colors look right
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etDistance = findViewById(R.id.etDistance)
        etSubtotal = findViewById(R.id.etSubtotal)
        rgVehicle = findViewById(R.id.rgVehicle)
        cbPeak = findViewById(R.id.cbPeak)
        cbRain = findViewById(R.id.cbRain)
        cardResult = findViewById(R.id.cardResult)
        tvFee = findViewById(R.id.tvFee)
        tvTotal = findViewById(R.id.tvTotal)
        tvZone = findViewById(R.id.tvZone)
        tvNote = findViewById(R.id.tvNote)

        findViewById<Button>(R.id.btnCalculate).setOnClickListener { onCalculate() }
        findViewById<Button>(R.id.btnReset).setOnClickListener { onReset() }

        findViewById<Button>(R.id.btnShare).setOnClickListener {
            findViewById<Button>(R.id.btnShare).setOnClickListener { onShare() }
        }
        findViewById<Button>(R.id.btnHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        findViewById<Button>(R.id.btnAbout).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }
    private fun onCalculate() {

        hideKeyboard()
        etDistance.error = null
        etSubtotal.error = null

        val distance = etDistance.text.toString().trim().toDoubleOrNull()
        val subtotal = etSubtotal.text.toString().trim().toDoubleOrNull()

        val error = FeeCalculator.validate(distance, subtotal)
        if (error != null) {
            // No calculation on invalid input
            cardResult.visibility = View.GONE
            lastResult = null
            if (error.startsWith("Distance")) {
                etDistance.error = error
                etDistance.requestFocus()
            } else {
                etSubtotal.error = error
                etSubtotal.requestFocus()
            }
            return
        }

        val vehicle = if (rgVehicle.checkedRadioButtonId == R.id.rbCar)
            Vehicle.CAR else Vehicle.MOTORCYCLE

        val result = FeeCalculator.calculate(
            distance!!, subtotal!!, vehicle, cbPeak.isChecked, cbRain.isChecked
        )
        lastResult = result

        tvFee.text = if (result.freeDelivery)
            "Delivery fee: RM0.00 — Free Delivery Applied"
        else
            String.format(Locale.US, "Delivery fee: RM%.2f", result.deliveryFee)
        tvTotal.text = String.format(Locale.US, "Total payable: RM%.2f", result.grandTotal)
        tvZone.text = "Zone: ${result.zone}"
        tvNote.text = result.recommendation
        cardResult.visibility = View.VISIBLE

        QuoteStorage.save(
            this,
            SavedQuote(
                distanceKm = distance!!,
                subtotal = subtotal!!,
                vehicle = if (vehicle == Vehicle.CAR) "Car" else "Motorcycle",
                deliveryFee = result.deliveryFee,
                grandTotal = result.grandTotal,
                zone = result.zone,
                freeDelivery = result.freeDelivery,
                timestamp = System.currentTimeMillis()
            )
        )
        Toast.makeText(this, "Quote saved", Toast.LENGTH_SHORT).show()
    }

    private fun onReset() {
        etDistance.text?.clear()
        etSubtotal.text?.clear()
        etDistance.error = null
        etSubtotal.error = null
        rgVehicle.check(R.id.rbMotorcycle)
        cbPeak.isChecked = false
        cbRain.isChecked = false
        cardResult.visibility = View.GONE
        lastResult = null
        etDistance.requestFocus()
    }


    private fun onShare() {
        val r = lastResult
        if (r == null) {
            Toast.makeText(this, "Calculate a quote first", Toast.LENGTH_SHORT).show()
            return
        }

        val distance = etDistance.text.toString().trim().toDoubleOrNull() ?: 0.0
        val subtotal = etSubtotal.text.toString().trim().toDoubleOrNull() ?: 0.0
        val vehicleName =
            if (rgVehicle.checkedRadioButtonId == R.id.rbCar) "Car" else "Motorcycle"

        val feeText = if (r.freeDelivery) "FREE"
        else String.format(Locale.US, "RM%.2f", r.deliveryFee)

        val message = String.format(
            Locale.US,
            "CODCalc Quote | Order: RM%.2f | Delivery (%.1f km, %s): %s | Total Payable: RM%.2f (%s)",
            subtotal, distance, vehicleName, feeText, r.grandTotal, r.zone
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "CODCalc Quote")
            putExtra(Intent.EXTRA_TEXT, message)
        }
        startActivity(Intent.createChooser(intent, "Share quote via"))
    }
    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        currentFocus?.let { imm.hideSoftInputFromWindow(it.windowToken, 0) }
    }
}