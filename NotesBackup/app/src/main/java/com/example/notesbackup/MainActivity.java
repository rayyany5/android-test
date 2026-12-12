package com.example.notesbackup;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private EditText etNotes;
    private TextView tvState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNotes = findViewById(R.id.etNotes);
        tvState = findViewById(R.id.tvState);
        Button btnBackup = findViewById(R.id.btnBackup);
        Button btnDaily = findViewById(R.id.btnDaily);

        btnBackup.setOnClickListener(v -> backupNow());
        btnDaily.setOnClickListener(v -> scheduleDaily());
    }

    private Data notesData() {
        return new Data.Builder()
                .putString(BackupWorker.KEY_NOTES, etNotes.getText().toString())
                .build();
    }

    // Bonus: only run while charging
    private Constraints constraints() {
        return new Constraints.Builder()
                .setRequiresCharging(true)
                .build();
    }

    // Task 4 + 5: enqueue from button, observe WorkInfo
    private void backupNow() {
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(BackupWorker.class)
                .setInputData(notesData())
                // To test the charging constraint, uncomment the next line
                // and change the emulator battery state (lesson 7.3):
                // .setConstraints(constraints())
                .build();

        WorkManager.getInstance(this).enqueue(request);
        observe(request.getId());
    }

    // Task 6: daily PeriodicWorkRequest
    private void scheduleDaily() {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                BackupWorker.class, 1, TimeUnit.DAYS)
                .setInputData(notesData())
                .setConstraints(constraints())
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "daily_backup", ExistingPeriodicWorkPolicy.UPDATE, request);
        observe(request.getId());
    }

    private void observe(java.util.UUID id) {
        WorkManager.getInstance(this)
                .getWorkInfoByIdLiveData(id)
                .observe(this, info -> {
                    if (info != null) {
                        WorkInfo.State state = info.getState();
                        tvState.setText("State: " + state.name());
                    }
                });
    }
}
