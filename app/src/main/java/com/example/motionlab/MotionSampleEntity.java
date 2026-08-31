package com.example.motionlab;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "motion_samples")
public class MotionSampleEntity
{
    @PrimaryKey(autoGenerate = true)

    public long id;
    public long sessionId;
    public float x;
    public float y;
    public float z;
    public long timestampMillis;
}
