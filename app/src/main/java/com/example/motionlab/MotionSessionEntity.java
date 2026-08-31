package com.example.motionlab;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "motion_sessions")
public class MotionSessionEntity
{
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long startedAtMillis;
    public Long endedAtMillis;
    public int sampleCount;
}
