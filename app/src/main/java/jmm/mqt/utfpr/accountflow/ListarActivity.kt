package jmm.mqt.utfpr.accountflow

import android.graphics.Color
import android.os.Bundle
import java.util.Locale
import android.widget.SimpleCursorAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import jmm.mqt.utfpr.accountflow.Database.DatabaseHandler
import jmm.mqt.utfpr.accountflow.databinding.ActivityListarBinding
import android.widget.TextView

class ListarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListarBinding
    private lateinit var dbHandler: DatabaseHandler


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListarBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.main)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // CONTROLLER: Initialize the database handler
        dbHandler = DatabaseHandler(this)

        val registers = dbHandler.listCursor()

        val adapter = SimpleCursorAdapter (
            this,
            android.R.layout.simple_list_item_1,
            registers,
            arrayOf("type"),
            intArrayOf(android.R.id.text1),
            0
        )
        // Defines how text is displayed (concatenation)
        adapter.viewBinder = SimpleCursorAdapter.ViewBinder { view, cursor, _ ->
            if (view.id == android.R.id.text1) {
                val type = cursor.getString(cursor.getColumnIndexOrThrow("type"))
                val value = cursor.getDouble(cursor.getColumnIndexOrThrow("value"))
                val description = cursor.getString(cursor.getColumnIndexOrThrow("description"))
                val date = cursor.getString(cursor.getColumnIndexOrThrow("date"))

                val textView = view as TextView
                textView.text = "$type | $value\n$description | $date"

                // Sets color based on the value
                if (value < 0) {
                    textView.setTextColor(Color.RED)
                } else {
                    textView.setTextColor(Color.parseColor("#388E3C")) // (Green 700)
                }
                return@ViewBinder true
            }
            false
        }

        binding.lvRegistration.adapter = adapter

        // Value totals in the header

        updateTotalBalance()
    }

    private fun updateTotalBalance() {
        val total = dbHandler.getTotalValue()
        binding.tvTotalBalance.text = String.format(Locale.getDefault(),
            getString(R.string.saldo_total_r_2f), total)

        if (total < 0) {
            binding.tvTotalBalance.setTextColor(Color.RED)
        } else {
            binding.tvTotalBalance.setTextColor(Color.parseColor("#388E3C")) // Verde
        }
    }
}