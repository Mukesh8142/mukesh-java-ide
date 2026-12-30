package com.mukesh.javaide;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Button clicks are connected in a later step.
        Toast.makeText(this, "Dashboard loaded", Toast.LENGTH_SHORT).show();
    }
}
