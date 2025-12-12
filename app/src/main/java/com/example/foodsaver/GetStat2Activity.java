package com.example.foodsaver;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class GetStat2Activity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_getstat2);

        Button nextButton = findViewById(R.id.button4);
        nextButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, GetStat3Activity.class);
            startActivity(intent);
        });
    }
}
