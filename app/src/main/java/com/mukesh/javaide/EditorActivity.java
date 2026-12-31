package com.mukesh.javaide;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.mukesh.javaide.compiler.JavaCompiler;

import java.io.File;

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

    private static final float MIN_FONT_SIZE = 8f;
    private static final float MAX_FONT_SIZE = 30f;

    private CodeEditor editor;
    private TextView outputText;
    private float fontSize = 14f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);

        editor = findViewById(R.id.code_editor);
        outputText = findViewById(R.id.output_text);
        editor.setColorScheme(new SchemeDarcula());
        editor.setEditorLanguage(new JavaLanguage());
        editor.setLineNumberEnabled(true);
        editor.setTextSize(fontSize);
        editor.setText(DEFAULT_CODE);

        setupButton(R.id.btn_undo, v -> {
            if (editor.canUndo()) editor.undo();
        });
        setupButton(R.id.btn_redo, v -> {
            if (editor.canRedo()) editor.redo();
        });
        setupButton(R.id.btn_find, v -> editor.beginSearchMode());
        setupButton(R.id.btn_select_all, v -> editor.selectAll());
        setupButton(R.id.btn_copy, v -> editor.copyText());
        setupButton(R.id.btn_paste, v -> editor.pasteText());
        setupButton(R.id.btn_font_minus, v -> changeFontSize(-2f));
        setupButton(R.id.btn_font_plus, v -> changeFontSize(2f));
        setupButton(R.id.btn_compile, v -> compileCode());
    }

    private void compileCode() {
        // Read the editor text on the screen thread, then compile in the background.
        String code = editor.getText().toString();
        outputText.setText("Compiling...");

        new Thread(() -> {
            File workDir = new File(getFilesDir(), "build");
            JavaCompiler.Result result = JavaCompiler.compile(workDir, "Main.java", code);
            runOnUiThread(() -> outputText.setText(result.message));
        }).start();
    }

    private void setupButton(int id, View.OnClickListener listener) {
        Button button = findViewById(id);
        button.setOnClickListener(listener);
    }

    private void changeFontSize(float change) {
        fontSize = Math.max(MIN_FONT_SIZE, Math.min(MAX_FONT_SIZE, fontSize + change));
        editor.setTextSize(fontSize);
    }
}
