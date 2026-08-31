package com.example.motionlab;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.util.Log;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import java.util.List;
import java.util.ArrayList;
import androidx.room.Room;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.content.Intent;


public class MainActivity extends AppCompatActivity implements SensorEventListener{

    private boolean isCollecting;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private TextView xValue;
    private TextView yValue;
    private TextView zValue;
    private List<MotionSample> samples = new ArrayList<>();
    private TextView sampleCount;
    private MotionDatabase database;
    private ExecutorService databaseExecutor;
    private long currentSessionId = -1;
    private boolean isStartingSession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Log.d("MotionLab", "onCreate");

        database = Room.databaseBuilder(
                getApplicationContext(),
                MotionDatabase.class,
                "motion_lab.db"
        ).build();
        databaseExecutor = Executors.newSingleThreadExecutor();

        TextView statusText = findViewById(R.id.statusText);
        xValue = findViewById(R.id.xValue);
        yValue = findViewById(R.id.yValue);
        zValue = findViewById(R.id.zValue);
        Button startButton = findViewById(R.id.startButton);
        Button stopButton = findViewById(R.id.stopButton);
        Button historyButton = findViewById(R.id.historyButton);

        historyButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                startActivity(intent);
            };
        });

        sampleCount = findViewById(R.id.sampleCount);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        if (sensorManager == null)
        {
            Log.d("Sensor", "sensor manager unavailable");
            return;
        }

        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        if (accelerometer == null)
        {
            Log.d("Sensor", "accelerometer unavailable");
        } else {
            Log.d("Sensor","accelerometer found");
        }

        isCollecting = false;

        startButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                if (isCollecting || isStartingSession) {
                    return;
                }

                if (sensorManager == null || accelerometer == null) return;
                isStartingSession = true;
                samples.clear();
                long startedAtMillis = System.currentTimeMillis();
                statusText.setText("状态：正在准备采集");

                databaseExecutor.execute(() -> {
                    MotionSessionEntity session = new MotionSessionEntity();
                    session.startedAtMillis = startedAtMillis;

                    long sessionId = database.motionSessionDao().insert(session);

                    runOnUiThread(() -> {
                        currentSessionId = sessionId;
                        isStartingSession = false;
                        isCollecting = true;

                        sensorManager.registerListener(
                                MainActivity.this,
                                accelerometer,
                                SensorManager.SENSOR_DELAY_NORMAL
                        );

                        statusText.setText("状态：正在采集");
                    });
                });
            }
        });

        stopButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                if (sensorManager == null || currentSessionId < 0) return;
                sensorManager.unregisterListener(MainActivity.this);
                statusText.setText("状态： 已停止，本次共采集" + samples.size() + "条数据");
                isCollecting = false;

                long sessionId = currentSessionId;
                long endAtMillis = System.currentTimeMillis();

                List<MotionSample> samplesToSave = new ArrayList<>(samples);

                saveSamplesToDatabase(sessionId, endAtMillis, samplesToSave);
                currentSessionId = -1;
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loadSavedSessions();
    }

    @Override
    protected void onStart()
    {
        super.onStart();
        Log.d("MotionLab", "onStart");
    }

    @Override
    protected void onStop()
    {
        super.onStop();
        isCollecting = false;
        if (sensorManager == null) return;
        sensorManager.unregisterListener(MainActivity.this);
        Log.d("MotionLab", "onStop");
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        //
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (!isCollecting) return;
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String timeText = now.format(formatter);
        Log.d("MotionSensor", "time: "+timeText+" x="+x+" y="+y+" z="+z);
        xValue.setText("x:"+x);
        yValue.setText("y:"+y);
        zValue.setText("z:"+z);
        MotionSample sample = new MotionSample(x, y, z, now);
        samples.add(sample);
        sampleCount.setText("已采样：" +  samples.size() + "条");
    }

    public void saveSamplesToDatabase(long sessionId, long endAtMillis, List<MotionSample> samplesToSave)
    {
        databaseExecutor.execute(() -> {
            List<MotionSampleEntity> entities = new ArrayList<>();

            for (MotionSample sample : samplesToSave)
            {
                MotionSampleEntity entity = new MotionSampleEntity();
                entity.x = sample.getX();
                entity.y = sample.getY();
                entity.z = sample.getZ();
                entity.timestampMillis =
                        sample.getTime()
                                .atZone(ZoneId.systemDefault())
                                .toInstant()
                                .toEpochMilli();
                entity.sessionId = sessionId;
                entities.add(entity);
            }

            database.motionSampleDao().insertAll(entities);

            MotionSessionEntity session = database.motionSessionDao().findById(sessionId);

            if (session != null)
            {
                session.endedAtMillis = endAtMillis;
                session.sampleCount = entities.size();
                database.motionSessionDao().update(session);
            }
        });
    }

    private void loadSavedSessions() {
        databaseExecutor.execute(() -> {
            List<MotionSessionEntity> sessions =
                    database.motionSessionDao().getAll();

            Log.d("MotionLab", "session count = " + sessions.size());

            for (MotionSessionEntity session : sessions) {
                Log.d(
                        "MotionLab",
                        "session id = " + session.id
                                + ", samples = " + session.sampleCount
                );
            }
        });
    }
}