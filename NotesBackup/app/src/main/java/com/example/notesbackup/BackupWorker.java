package com.example.notesbackup;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class BackupWorker extends Worker {

    public static final String KEY_NOTES = "notes";

    public BackupWorker(@NonNull Context c, @NonNull WorkerParameters p) {
        super(c, p);
    }

    @NonNull
    @Override
    public Result doWork() {
        // 1. read notes
        String notes = getInputData().getString(KEY_NOTES);
        if (notes == null) notes = "";

        // 2. write backup.txt (no UI code here)
        File file = new File(getApplicationContext().getFilesDir(), "backup.txt");
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(notes.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            // 3. failed -> try again later
            return Result.retry();
        }

        // 3. success
        Data output = new Data.Builder()
                .putString("path", file.getAbsolutePath())
                .build();
        return Result.success(output);
    }
}
