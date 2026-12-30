package com.mukesh.javaide;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView text = new TextView(this);
        text.setText("Mukesh Java Offline IDE\nBuild test OK");
        text.setTextSize(22);
        text.setPadding(48, 96, 48, 48);
        setContentView(text);
    }
}
