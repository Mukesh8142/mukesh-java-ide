package com.mukesh.javaide;

import android.app.Activity;
import android.os.Bundle;

import io.github.rosemoe.sora.langs.java.JavaLanguage;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.schemes.SchemeDarcula;

public class EditorActivity extends Activity {

    private static final String DEFAULT_CODE =
            "public class Main {\n"
            + "    public static void main(String[] args) {\n"
            + "        System.out.println(\"Hello World\");\n"
            + "    }\n"
            + "}\n";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);

        CodeEditor editor = findViewById(R.id.code_editor);
        editor.setColorScheme(new SchemeDarcula());
        editor.setEditorLanguage(new JavaLanguage());
        editor.setLineNumberEnabled(true);
        editor.setTextSize(14);
        editor.setText(DEFAULT_CODE);
    }
}
