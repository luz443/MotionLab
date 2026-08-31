package com.example.motionlab;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.TextView;
import androidx.room.Room;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import android.widget.Button;

public class HistoryActivity extends AppCompatActivity {

    private MotionDatabase database;
    private ExecutorService databaseExecutor;
    private TextView sessionText;

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    .withZone(ZoneId.of("Asia/Shanghai"));



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);

        sessionText = findViewById(R.id.sessionText);

        Button backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(view ->
        {
            finish();
        });

        database = Room.databaseBuilder(getApplicationContext(), MotionDatabase.class, "motion_lab.db").build();

        databaseExecutor = Executors.newSingleThreadExecutor();

        loadSessions();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadSessions() {
        databaseExecutor.execute(() -> {
            List<MotionSessionEntity> sessions =
                    database.motionSessionDao().getAll();

            StringBuilder result = new StringBuilder();

            for (MotionSessionEntity session : sessions) {
                result.append("会话编号：")
                        .append(session.id)
                        .append("\n开始时间：")
                        .append(formatTime(session.startedAtMillis))
                        .append("\n结束时间：")
                        .append(formatEndTime(session.endedAtMillis))
                        .append("\n持续时间：")
                        .append(formatDuration(session.startedAtMillis, session.endedAtMillis))
                        .append("\n样本数量：")
                        .append(session.sampleCount)
                        .append("\n\n");
            }

            if (sessions.isEmpty()) {
                result.append("暂无历史记录");
            }

            runOnUiThread(() -> {
                sessionText.setText(result.toString());
            });
        });
    }

    private String formatTime(long timestampMillis) {
        return TIME_FORMATTER.format(
                Instant.ofEpochMilli(timestampMillis)
        );
    }

    private String formatEndTime(Long timestampMillis) {
        if (timestampMillis == null) {
            return "未结束";
        }

        return formatTime(timestampMillis);
    }

    private String formatDuration(long startedAtMillis, Long endedAtMillis) {
        if (endedAtMillis == null) {
            return "进行中";
        }

        long durationMillis = endedAtMillis - startedAtMillis;
        long totalSeconds = durationMillis / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        return minutes + "分" + seconds + "秒";
    }

    @Override
    protected void onDestroy() {
        if (databaseExecutor != null) {
            databaseExecutor.shutdown();
        }
        super.onDestroy();
    }
}
