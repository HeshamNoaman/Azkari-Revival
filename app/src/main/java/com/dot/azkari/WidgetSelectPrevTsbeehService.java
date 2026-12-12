package com.dot.azkari;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

/* JADX INFO: loaded from: classes.dex */
public class WidgetSelectPrevTsbeehService extends Service {
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        WidgetProvider.handlePrev(getApplicationContext());
        stopSelf(startId);
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent arg0) {
        return null;
    }
}
