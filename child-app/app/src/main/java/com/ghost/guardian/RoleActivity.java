package com.ghost.guardian;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.ghost.guardian.parent.ParentDashboardActivity;

public class RoleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role);

        Button btnParent = findViewById(R.id.btnParent);
        Button btnChild = findViewById(R.id.btnChild);

        btnParent.setOnClickListener(v -> {
            // Navigate to Parent Dashboard (Webview or Native)
            startActivity(new Intent(this, ParentDashboardActivity.class));
        });

        btnChild.setOnClickListener(v -> {
            // Navigate to Child Setup
            startActivity(new Intent(this, MainActivity.class));
        });
    }
}
