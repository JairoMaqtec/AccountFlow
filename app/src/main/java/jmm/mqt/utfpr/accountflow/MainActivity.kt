package jmm.mqt.utfpr.accountflow

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import jmm.mqt.utfpr.accountflow.Database.DatabaseHandler
import jmm.mqt.utfpr.accountflow.Entity.Registration
import jmm.mqt.utfpr.accountflow.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // CONTROLLER: Instance of the Model layer
    private lateinit var dbHandler: DatabaseHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.main)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // CONTROLLER: Initialize the database handler
        dbHandler = DatabaseHandler(this)

        //   Button handling

        binding.btRecord.setOnClickListener {
            record()
        }
        binding.btList.setOnClickListener {
            list()
        }
        binding.btClear.setOnClickListener {
            clearData()
        }


        // Field configuration Date and Descripition
        val etDate = binding.etDate
        val etDescription = binding.etDescription

        etDate.setOnClickListener {
            showDatePicker(etDate)
        }
        // Cursor adjustment in the description field
               etDescription.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                v?.clearFocus()
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(v?.windowToken, 0)
                true
            } else {
                false
            }
        }

        /*
        Choose Language    (On Create)
         */
         binding.ivBr.setOnClickListener {
            updateLocale("pt")
        }

        binding.ivEn.setOnClickListener {
            updateLocale("en")
        }
    // Check for records in the database (onCreate)
        updateLanguageVisibility()
    }

    /*
     CONTROLLER: Handles the record logic.
     Gather data from VIEW (binding), validates, creates MODEL (Registration),
     and calls DatabaseHandler to persist.
     */
    private fun record() {
        val description = binding.etDescription.text.toString()
        val valueString = binding.etValue.text.toString()
        val date = binding.etDate.text.toString()

        // Validation (UI/Controller logic)
        if (description.isEmpty() || valueString.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, getString(R.string.Fill_in_all_fields), Toast.LENGTH_SHORT).show()
            return
        }

        // Processing data (Controller logic)
        var value = Math.abs(valueString.toDoubleOrNull() ?: 0.0)
        val selectedId = binding.rgSelectType.checkedRadioButtonId
        val type = if (selectedId == R.id.rb_income) {
            getString(R.string.revenue_amount)
        } else {
            value = -value
            getString(R.string.expense_amount)
        }

        // Create Model object
        val registration = Registration(0, type, value, description, date)

        // Call Model layer to persist  (SUGESTÃO IA -1l!!)
        val result = dbHandler.record(registration)

        if (result != -1L) {
            Toast.makeText(
                this,
                getString(R.string.entry_successfully_added),
                Toast.LENGTH_SHORT
            ).show()

            // Update View
            binding.etDescription.text?.clear()
            binding.etValue.text?.clear()
            binding.etDate.text?.clear()
        // Return FOCUS first field
            binding.etValue.requestFocus()

            // Check for records in the database
            updateLanguageVisibility()
        } else {
            Toast.makeText(this, getString(R.string.error_saving_record), Toast.LENGTH_SHORT).show()
        }
    }

    private fun list() {

        val intent = Intent(this, ListarActivity::class.java)
        startActivity(intent)

    }
    /*
     CONTROLLER: Handles clear data logic.
     */
    private fun clearData() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.clear_data))
            .setMessage(getString(R.string.confirm_clear))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                dbHandler.clearData()
                // Check for records in the database
                updateLanguageVisibility()
                Toast.makeText(this, getString(R.string.Data_deleted), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }

    //Date picker function handling
    private fun showDatePicker(etDate: TextInputEditText) {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select Date")
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            val timeZone = TimeZone.getDefault()
            val offset = timeZone.getOffset(selection)
            val date = Date(selection - offset)
            val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            etDate.setText(format.format(date))
        }
        datePicker.show(supportFragmentManager, "DATE_PICKER")
    }
    // Language handling
    private fun updateLocale(languageCode: String) {
        val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(languageCode)
        AppCompatDelegate.setApplicationLocales(appLocale)

    // Opcional: Toast para feedback
        val msg = if (languageCode == "pt") "Idioma alterado para Português" else "Language changed to English"
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun updateLanguageVisibility() {
        val hasRecords = dbHandler.hasRecords()
        val visibility = if (hasRecords) View.GONE else View.VISIBLE
        
        binding.ivLanguage.visibility = visibility
        binding.tvChooseLanguage.visibility = visibility
        binding.ivBr.visibility = visibility
        binding.ivEn.visibility = visibility
    }


}