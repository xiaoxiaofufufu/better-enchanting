package com.xiaofu.be.client.render;

public class RealDamageNumber {

    public static final long HOLD_MILLIS = 300L;
    public static final long KILL_SPLIT_MILLIS = 350L;
    public static final long NORMAL_DRIFT_MILLIS = 550L;
    public static final long KILL_DRIFT_MILLIS = 900L;
    public static final long NORMAL_LIFETIME_MILLIS = HOLD_MILLIS + NORMAL_DRIFT_MILLIS;
    public static final long KILL_LIFETIME_MILLIS = HOLD_MILLIS + KILL_SPLIT_MILLIS + KILL_DRIFT_MILLIS;

    public final double x;
    public final double y;
    public final double z;
    public final double directionX;
    public final double directionZ;
    public final String text;
    public final boolean killed;
    public final long startTime;

    public RealDamageNumber(double x, double y, double z, double directionX, double directionZ, String text, boolean killed, long startTime) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.directionX = directionX;
        this.directionZ = directionZ;
        this.text = text;
        this.killed = killed;
        this.startTime = startTime;
    }

}
