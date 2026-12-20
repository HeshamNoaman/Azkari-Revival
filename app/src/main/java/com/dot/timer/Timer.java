package com.dot.timer;

import android.os.SystemClock;
import android.widget.Chronometer;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class Timer {
    private final Chronometer chrone;
    private long accumulatedMs = 0L;
    private long startRealtimeMs = 0L;
    private boolean isRunning = false;
    private String currentTime = "00:00";

    public Timer(Chronometer chrone) {
        this.chrone = chrone;
        if (this.chrone != null) {
            setChronometerListener();
            updateDisplay();
        }
    }

    private void setChronometerListener() {
        if (this.chrone == null) {
            return;
        }
        this.chrone.setOnChronometerTickListener(new Chronometer.OnChronometerTickListener() { // from class: com.dot.timer.Timer.1
            @Override // android.widget.Chronometer.OnChronometerTickListener
            public void onChronometerTick(Chronometer chronometer) {
                Timer.this.updateDisplay();
            }
        });
    }

    public static String formatSeconds(long totalSeconds) {
        long safeSeconds = Math.max(0L, totalSeconds);
        long hours = safeSeconds / 3600L;
        long minutes = (safeSeconds % 3600L) / 60L;
        long seconds = safeSeconds % 60L;
        if (hours > 0L) {
            return String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.US, "%02d:%02d", minutes, seconds);
    }

    public long getElapsedMillis() {
        if (!this.isRunning) {
            return this.accumulatedMs;
        }
        return this.accumulatedMs + Math.max(0L, SystemClock.elapsedRealtime() - this.startRealtimeMs);
    }

    public long getElapsedSeconds() {
        return getElapsedMillis() / 1000L;
    }

    public String getFormattedTime() {
        return formatSeconds(getElapsedSeconds());
    }

    private void updateDisplay() {
        this.currentTime = getFormattedTime();
        if (this.chrone != null) {
            this.chrone.setText(this.currentTime);
        }
    }

    public void start() {
        if (this.isRunning) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        this.startRealtimeMs = now;
        this.isRunning = true;
        if (this.chrone != null) {
            this.chrone.setBase(now - this.accumulatedMs);
        }
        updateDisplay();
        if (this.chrone != null) {
            this.chrone.start();
        }
    }

    public void stop() {
        if (this.isRunning) {
            this.accumulatedMs += Math.max(0L, SystemClock.elapsedRealtime() - this.startRealtimeMs);
            this.isRunning = false;
        }
        if (this.chrone != null) {
            this.chrone.stop();
        }
        updateDisplay();
    }

    public void reset() {
        this.isRunning = false;
        this.accumulatedMs = 0L;
        this.startRealtimeMs = 0L;
        if (this.chrone != null) {
            this.chrone.stop();
            this.chrone.setBase(SystemClock.elapsedRealtime());
        }
        updateDisplay();
    }

    public void setTime(Long miles) {
        long value = miles != null ? Math.max(0L, miles.longValue()) : 0L;
        this.accumulatedMs = value;
        if (this.isRunning) {
            long now = SystemClock.elapsedRealtime();
            this.startRealtimeMs = now;
            if (this.chrone != null) {
                this.chrone.setBase(now - this.accumulatedMs);
            }
        }
        updateDisplay();
    }

    public String getSeconds() {
        return String.valueOf(getElapsedSeconds());
    }
}
