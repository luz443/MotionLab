package com.example.motionlab;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface MotionSampleDao
{
    @Insert
    void insert(MotionSampleEntity sample);

    @Insert
    void insertAll(List<MotionSampleEntity> samples);

    @Query("SELECT * FROM motion_samples ORDER BY timestampMillis ASC")
    List<MotionSampleEntity> getAll();

    @Delete
    void delete(MotionSampleEntity sample);
}
