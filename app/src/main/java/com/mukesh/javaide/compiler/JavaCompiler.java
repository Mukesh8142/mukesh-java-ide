package com.mukesh.javaide.compiler;

import com.android.tools.r8.D8;
import com.android.tools.r8.D8Command;
import com.android.tools.r8.OutputMode;

import org.eclipse.jdt.internal.compiler.batch.Main;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JavaCompiler {

    public static class Result {
        public final boolean success;
        public final String message;

        Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    /**
     * Compiles one Java source file offline.
     * Step 1: ECJ turns the source into .class files.
     * Step 2: D8 turns the .class files into Android bytecode (.dex).
     * Any failure, including serious JVM errors, is returned as text
     * so the app shows it instead of closing.
     */
    public static Result compile(File workDir, String fileName, String source) {
        try {
            File srcDir = new File(workDir, "src");
            File classDir = new File(workDir, "classes");
            File dexDir = new File(workDir, "dex");
            srcDir.mkdirs();
            classDir.mkdirs();
            dexDir.mkdirs();
            clearDir(classDir);
            clearDir(dexDir);

            File sourceFile = new File(srcDir, fileName);
            Files.write(sourceFile.toPath(), source.getBytes(StandardCharsets.UTF_8));

            StringWriter outText = new StringWriter();
            StringWriter errText = new StringWriter();
            PrintWriter out = new PrintWriter(outText);
            PrintWriter err = new PrintWriter(errText);

            String[] args = {
                    "-source", "11",
                    "-target", "11",
                    "-encoding", "UTF-8",
                    "-proc:none",
                    "-nowarn",
                    "-d", classDir.getAbsolutePath(),
                    sourceFile.getAbsolutePath()
            };

            boolean ok = new Main(out, err, false, null, null).compile(args);
            out.flush();
            err.flush();

            if (!ok) {
                String problems = errText.toString().trim();
                if (problems.isEmpty()) {
                    problems = "Compilation failed. No details were given.";
                }
                return new Result(false, "Compile error in " + fileName + ":\n\n" + problems);
            }

            List<Path> classFiles = new ArrayList<>();
            collectClassFiles(classDir, classFiles);

            if (classFiles.isEmpty()) {
                return new Result(false, "Nothing was compiled. Check that the file has a class.");
            }

            D8Command command = D8Command.builder()
                    .addProgramFiles(classFiles)
                    .setMinApiLevel(26)
                    .setOutput(dexDir.toPath(), OutputMode.DexIndexed)
                    .build();
            D8.run(command);

            return new Result(true, "Compiled successfully.\n"
                    + "Class files: " + classFiles.size() + "\n"
                    + "Converted for Android: yes");

        } catch (Throwable t) {
            return new Result(false, describe(t));
        }
    }

    private static String describe(Throwable t) {
        StringBuilder sb = new StringBuilder();
        sb.append("Compiler stopped with an error:\n\n");
        sb.append(t.getClass().getName()).append("\n");
        sb.append(t.getMessage()).append("\n\n");
        StackTraceElement[] trace = t.getStackTrace();
        int shown = Math.min(8, trace.length);
        for (int i = 0; i < shown; i++) {
            sb.append("at ").append(trace[i]).append("\n");
        }
        if (t.getCause() != null) {
            sb.append("\nCaused by: ").append(t.getCause().getClass().getName())
              .append(": ").append(t.getCause().getMessage());
        }
        return sb.toString();
    }

    private static void collectClassFiles(File dir, List<Path> result) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                collectClassFiles(f, result);
            } else if (f.getName().endsWith(".class")) {
                result.add(f.toPath());
            }
        }
    }

    private static void clearDir(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                clearDir(f);
            }
            f.delete();
        }
    }
}
