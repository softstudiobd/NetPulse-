package com.razibul.NetPulse;

import android.app.job.JobParameters;
import android.app.job.JobService;

/**
 * Periodic safety net: a persisted 15-minute JobScheduler job (batched by the system, nearly free).
 * It runs whether or not a network exists (NETWORK_TYPE_NONE) — it is the backstop for the
 * 1-minute heartbeat alarm, which Doze may delay. Never holds a wake lock.
 */
public class Watchdog extends JobService {
    @Override
    public boolean onStartJob(JobParameters p) {
        if (!Prefs.enabled(this)) {
            // meter switched off: stop waking the phone for it
            Keeper.cancelWatchdog(this);
            return false;
        }
        Keeper.arm(this);      // re-arm beat + job + network callback (self-healing if any of them died)
        Keeper.start(this);
        return false;
    }

    @Override
    public boolean onStopJob(JobParameters p) {
        return true;
    }
}
