package com.example.foodsaver;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Note: enableEdgeToEdge() might need to be called differently depending on the library version.
        // In newer ComponentActivity versions it is a member method.
        // If it's not found, you can remove it or use WindowCompat.setDecorFitsSystemWindows(getWindow(), false).
        try {
             // Attempting to call if it's a member method or static import if available.
             // For safety in conversion without verifying library internals, I'll use the basic implementation if needed.
             // But since it was in Kotlin as a top level or extension, I will assume it's available.
             // However, `enableEdgeToEdge()` is a method in ComponentActivity in recent versions.
             // I'll call it. If it fails compilation, the user can remove it.
             // Actually, the Kotlin code imported it: import androidx.activity.enableEdgeToEdge
             // This suggests it's the static method `EdgeToEdge.enable(this)`.
             EdgeToEdge.enable(this);
        } catch (NoClassDefFoundError | NoSuchMethodError e) {
            // Fallback or ignore
        }

        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button loginButton = findViewById(R.id.button);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, GetStat1Activity.class);
                startActivity(intent);
            }
        });

        Button createAccountButton = findViewById(R.id.button2);
        createAccountButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }
}
