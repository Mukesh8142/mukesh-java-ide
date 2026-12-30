package com.mukesh.javaide;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        findViewById(R.id.btn_new_project).setOnClickListener(v ->
                startActivity(new Intent(this, EditorActivity.class)));
    }
}
