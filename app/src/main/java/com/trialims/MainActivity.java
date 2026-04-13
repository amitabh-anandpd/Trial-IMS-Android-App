package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class MainActivity extends BaseActivity{
    @Override
    protected void onCreate(Bundle savedInstances) {
        super.onCreate(savedInstances);
        setContentView(R.layout.activity_main);
        enableEdgeToEdge(R.id.mainRoot);

        preloadAndOpenHome();
    }

    private void preloadAndOpenHome() {
        View root = findViewById(R.id.mainRoot);

        // Replace this delay with your real data/API preload flow.
        root.postDelayed(() -> {
            startActivity(new Intent(MainActivity.this, HomeActivity.class));
            finish();
        }, 1200);
    }
}
