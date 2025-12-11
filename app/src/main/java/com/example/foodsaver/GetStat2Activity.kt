package com.example.foodsaver

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class GetStat2Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_getstat2)

        val nextButton = findViewById<Button>(R.id.button4)
        nextButton.setOnClickListener {
            val intent = Intent(this, GetStat3Activity::class.java)
            startActivity(intent)
        }
    }
}