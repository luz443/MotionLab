package com.example.motionlab;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(
        entities = {
                MotionSampleEntity.class,
                MotionSessionEntity.class
        },
        version = 1,
        exportSchema = false
)
public abstract class MotionDatabase extends RoomDatabase
{
    public abstract MotionSampleDao motionSampleDao();

    public abstract MotionSessionDao motionSessionDao();
}
