package com.dot.azkari;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import com.dot.constants.ApplicationConstants;

/* JADX INFO: loaded from: classes.dex */
public class StartupActivity extends Activity {
    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent incoming = getIntent();
        if (!isTaskRoot()) {
            if (incoming != null && incoming.hasCategory(Intent.CATEGORY_LAUNCHER) && Intent.ACTION_MAIN.equals(incoming.getAction())) {
                finish();
                return;
            }
        }
        Intent i = new Intent(this, (Class<?>) SplashActivity.class);
        if (incoming != null && incoming.hasExtra(ApplicationConstants.EXTRA_NOTIFICATION_CAT_ID)) {
            i.putExtra(ApplicationConstants.EXTRA_NOTIFICATION_CAT_ID,
                    incoming.getStringExtra(ApplicationConstants.EXTRA_NOTIFICATION_CAT_ID));
        }
        startActivity(i);
        finish();
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }
}
