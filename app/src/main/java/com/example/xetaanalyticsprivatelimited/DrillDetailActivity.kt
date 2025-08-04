package com.example.xetaanalyticsprivatelimited

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DrillDetailActivity : AppCompatActivity() {

    private lateinit var drillImage: ImageView
    private lateinit var drillName: TextView
    private lateinit var drillDescription: TextView
    private lateinit var drillTips: TextView
    private lateinit var startARFromDetailButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_drill_detail)

        initViews()
        loadDrillData()
        setupButton()
    }

    private fun initViews() {
        drillImage = findViewById(R.id.drillImage)
        drillName = findViewById(R.id.drillName)
        drillDescription = findViewById(R.id.drillDescription)
        drillTips = findViewById(R.id.drillTips)
        startARFromDetailButton = findViewById(R.id.startARFromDetailButton)
    }

    private fun loadDrillData() {
        val selectedDrill = intent.getStringExtra("DRILL_NAME") ?: "Unknown Drill"
        drillName.text = selectedDrill

        when (selectedDrill) {
            "Heavy Duty Drill Pro" -> {
                drillImage.setImageResource(R.drawable.ic_drill_heavy)
                drillDescription.text = "Professional grade heavy-duty drill designed for tough construction projects. Features high torque motor and durable construction."
                drillTips.text = "Tips:\n• Use proper safety gear\n• Start with pilot holes for better accuracy\n• Maintain steady pressure\n• Check battery level before use"
            }
            "Precision Drill X1" -> {
                drillImage.setImageResource(R.drawable.ic_drill_precision)
                drillDescription.text = "Ultra-precise drilling tool perfect for delicate work and fine craftsmanship. Ideal for detailed woodworking and electronics."
                drillTips.text = "Tips:\n• Use lower speeds for precision\n• Mark drilling points clearly\n• Support workpiece properly\n• Clean drill bits regularly"
            }
            "Multi-Purpose Drill 2000" -> {
                drillImage.setImageResource(R.drawable.ic_drill_multi)
                drillDescription.text = "Versatile drill suitable for various materials including wood, metal, and masonry. Perfect for home improvement projects."
                drillTips.text = "Tips:\n• Select appropriate drill bit for material\n• Adjust speed based on task\n• Use drilling guide for straight holes\n• Keep workspace clean and organized"
            }
        }
    }

    private fun setupButton() {
        startARFromDetailButton.setOnClickListener {
            val selectedDrill = intent.getStringExtra("DRILL_NAME") ?: "Unknown Drill"
            val intent = Intent(this, ARActivity::class.java)
            intent.putExtra("DRILL_NAME", selectedDrill)
            startActivity(intent)
        }
    }
}