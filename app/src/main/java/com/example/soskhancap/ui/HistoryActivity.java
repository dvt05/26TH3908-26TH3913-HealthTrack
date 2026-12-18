package com.example.soskhancap.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.soskhancap.R;
import com.example.soskhancap.util.InsetHelper;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        InsetHelper.applySystemBarPadding(findViewById(R.id.rootHistory));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
