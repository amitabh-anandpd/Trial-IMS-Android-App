package com.trialims;

import android.content.Intent;
import android.os.Bundle;

import android.os.Handler;
import android.os.Looper;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        enableEdgeToEdge(R.id.mainRoot);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }, 1400);
    }
}
