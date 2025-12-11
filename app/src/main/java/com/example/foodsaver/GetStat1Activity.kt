package com.example.foodsaver

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class GetStat1Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_getstat1)

        val nextButton = findViewById<Button>(R.id.button3)
        nextButton.setOnClickListener {
            val intent = Intent(this, GetStat2Activity::class.java)
            startActivity(intent)
        }
    }
}