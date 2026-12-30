package com.gute.gastrovote;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.util.concurrent.TimeUnit;

public class ReminderWorker extends Worker {


    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() { // given up
        Constraints constraints = new Constraints.Builder().setRequiresBatteryNotLow(true).build();
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(ReminderWorker.class, 24, TimeUnit.HOURS).setConstraints(constraints).build();

        WorkManager.getInstance(this.getApplicationContext()).enqueueUniquePeriodicWork(
                "reminder", ExistingPeriodicWorkPolicy.KEEP, request);
        // TODO launch reminder notification
        return Result.success();
    }


}
