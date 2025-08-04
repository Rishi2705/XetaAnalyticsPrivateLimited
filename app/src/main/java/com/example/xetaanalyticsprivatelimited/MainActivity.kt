package com.example.xetaanalyticsprivatelimited

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var drillSpinner: Spinner
    private lateinit var startARButton: Button
    private lateinit var drillDetailButton: Button

    private val drills = listOf("Heavy Duty Drill Pro", "Precision Drill X1", "Multi-Purpose Drill 2000")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupSpinner()
        setupButtons()
    }

    private fun initViews() {
        drillSpinner = findViewById(R.id.drillSpinner)
        startARButton = findViewById(R.id.startARButton)
        drillDetailButton = findViewById(R.id.drillDetailButton)
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, drills)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        drillSpinner.adapter = adapter
    }

    private fun setupButtons() {
        drillDetailButton.setOnClickListener {
            val selectedDrill = drillSpinner.selectedItem.toString()
            val intent = Intent(this, DrillDetailActivity::class.java)
            intent.putExtra("DRILL_NAME", selectedDrill)
            startActivity(intent)
        }

        startARButton.setOnClickListener {
            val selectedDrill = drillSpinner.selectedItem.toString()
            if (selectedDrill.isNotEmpty()) {
                val intent = Intent(this, ARActivity::class.java)
                intent.putExtra("DRILL_NAME", selectedDrill)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Please select a drill first", Toast.LENGTH_SHORT).show()
            }
        }
    }
}