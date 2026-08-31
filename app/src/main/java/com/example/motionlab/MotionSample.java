package com.example.motionlab;


import java.time.LocalDateTime;

public class MotionSample
{
    private final float x;
    private final float y;
    private final float z;
    private final LocalDateTime time;

    public MotionSample(float x, float y, float z, LocalDateTime time)
    {
        this.x = x;
        this.y = y;
        this.z = z;
        this.time = time;
    }

    public float getX()
    {
        return x;
    }
    public float getY()
    {
        return y;
    }
    public float getZ()
    {
        return z;
    }
    public LocalDateTime getTime()
    {
        return time;
    }
}
