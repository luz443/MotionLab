package com.example.motionlab;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MotionSessionDao
{
    @Insert
    long insert(MotionSessionEntity session);

    @Update
    int update(MotionSessionEntity session);

    @Query("SELECT * FROM motion_sessions ORDER BY startedAtMillis DESC")
    List<MotionSessionEntity> getAll();

    @Query("SELECT * FROM motion_sessions WHERE id = :sessionId LIMIT 1")
    MotionSessionEntity findById(long sessionId);
}
