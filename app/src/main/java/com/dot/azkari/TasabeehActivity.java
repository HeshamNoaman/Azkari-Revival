package com.dot.azkari;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Chronometer;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import com.dot.adapter.database.Azkar_DB_Adapter;
import com.dot.constants.ApplicationConstants;
import com.dot.timer.Timer;
import java.util.Locale;

public class TasabeehActivity extends Activity {
    private static final String TAG = "TasabeehActivity";
    private static final long SHAHED_BANNER_DURATION_MS = 1600L;
    private static final long PRESS_ANIM_DURATION_MS = 55L;
    private static final long RELEASE_ANIM_DURATION_MS = 80L;
    private static final long VIBRATION_DURATION_MS = 45L;

    private static final String STATE_TASBEEH_ID = "state_tasbeeh_id";
    private static final String STATE_COUNT = "state_count";
    private static final String STATE_PERSISTED_COUNT = "state_persisted_count";
    private static final String STATE_PERSISTED_SECONDS = "state_persisted_seconds";
    private static final String STATE_SHAHED_SHOWN = "state_shahed_shown";
    private static final String STATE_TIMER_ELAPSED_MS = "state_timer_elapsed_ms";

    private int tasbeehId;
    private int count = 0;
    private int persistedCount = 0;
    private long persistedSeconds = 0L;
    private boolean isMute = false;
    private boolean isBackFromPause = false;
    private boolean isTimerStarted = false;
    private boolean isShahedShown = false;
    private boolean isPaused = false;

    private int activePointerId = MotionEvent.INVALID_POINTER_ID;
    private String endTimeString = "0";
    private String tasbeehName = "";

    private Timer timer;
    private Vibrator vibrator;
    private Dialog pauseDialog;
    private Dialog tipDialog;
    private AnimationDrawable msbhaAnimation;
    private ImageView imgvMasbaha;
    private TextView tvCounter;
    private View shahedBanner;

    private SoundPool soundPool;
    private int tickSoundId = 0;
    private boolean isTickLoaded = false;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable hideShahedRunnable = new Runnable() {
        @Override
        public void run() {
            if (TasabeehActivity.this.shahedBanner != null) {
                TasabeehActivity.this.shahedBanner.animate().cancel();
                TasabeehActivity.this.shahedBanner.animate()
                        .alpha(0f)
                        .translationY(DialogHelper.dp(TasabeehActivity.this, 12))
                        .setDuration(240L)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                if (TasabeehActivity.this.shahedBanner != null) {
                                    TasabeehActivity.this.shahedBanner.setVisibility(View.GONE);
                                }
                            }
                        })
                        .start();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utils.ensureLocaleAndFont(this);
        setContentView(R.layout.tasabeeh);

        long savedElapsedMs = 0L;
        if (savedInstanceState != null) {
            this.tasbeehId = savedInstanceState.getInt(STATE_TASBEEH_ID, 0);
            this.count = savedInstanceState.getInt(STATE_COUNT, 0);
            this.persistedCount = savedInstanceState.getInt(STATE_PERSISTED_COUNT, 0);
            this.persistedSeconds = savedInstanceState.getLong(STATE_PERSISTED_SECONDS, 0L);
            this.isShahedShown = savedInstanceState.getBoolean(STATE_SHAHED_SHOWN, false);
            savedElapsedMs = Math.max(0L, savedInstanceState.getLong(STATE_TIMER_ELAPSED_MS, 0L));
        } else {
            String idExtra = getIntent() != null ? getIntent().getStringExtra("Tasbeeh_Id") : null;
            if (idExtra != null) {
                try {
                    this.tasbeehId = Integer.parseInt(idExtra);
                } catch (NumberFormatException e) {
                    Log.w(TAG, "Invalid Tasbeeh_Id extra: " + idExtra, e);
                }
            }
            this.count = 0;
            this.persistedCount = 0;
            this.persistedSeconds = 0L;
            this.isShahedShown = false;
        }
        this.isTimerStarted = this.count > 0;
        this.isPaused = false;
        this.isBackFromPause = false;
        this.activePointerId = MotionEvent.INVALID_POINTER_ID;
        this.endTimeString = "0";

        Chronometer chrono = (Chronometer) findViewById(R.id.chronometer_tasbeeh);
        if (chrono != null) {
            Utils.setTypeFace(chrono);
            this.timer = new Timer(chrono);
            if (savedElapsedMs > 0L) {
                this.timer.setTime(Long.valueOf(savedElapsedMs));
            }
        }
        this.tvCounter = (TextView) findViewById(R.id.tvCounter);
        this.imgvMasbaha = (ImageView) findViewById(R.id.imgvMasbaha);
        this.shahedBanner = findViewById(R.id.shahedBanner);
        this.vibrator = resolveVibrator();

        Azkar_DB_Adapter.Init(this);
        Azkar_DB_Adapter.open();

        initializeTvTsabeehName();
        initializeTasbeehCountAndTime();
        initializePauseButton();
        initializeInfoButton();
        initilizeCheckBox();
        initilalizeMuteButton();
        initializeMasbahaAnimation();
        initializeTouchArea();
        initializeSoundPool();

        enableAll();
    }

    @SuppressWarnings("deprecation")
    private Vibrator resolveVibrator() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vm = (VibratorManager) getSystemService(VIBRATOR_MANAGER_SERVICE);
            if (vm != null) {
                return vm.getDefaultVibrator();
            }
        }
        return (Vibrator) getSystemService(VIBRATOR_SERVICE);
    }

    private void initializeSoundPool() {
        releaseSoundPool();
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        this.soundPool = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build();
        this.soundPool.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
            @Override
            public void onLoadComplete(SoundPool sp, int sampleId, int status) {
                if (status == 0 && sampleId == TasabeehActivity.this.tickSoundId) {
                    TasabeehActivity.this.isTickLoaded = true;
                }
            }
        });
        this.tickSoundId = this.soundPool.load(this, R.raw.tick, 1);
    }

    private void releaseSoundPool() {
        this.isTickLoaded = false;
        this.tickSoundId = 0;
        if (this.soundPool != null) {
            this.soundPool.release();
            this.soundPool = null;
        }
    }

    private void initializeMasbahaAnimation() {
        if (this.imgvMasbaha == null) {
            this.imgvMasbaha = (ImageView) findViewById(R.id.imgvMasbaha);
        }
        if (this.imgvMasbaha != null) {
            this.imgvMasbaha.setClickable(false);
            this.imgvMasbaha.setFocusable(false);
            this.imgvMasbaha.setBackgroundResource(R.drawable.move_m);
            Drawable bg = this.imgvMasbaha.getBackground();
            if (bg instanceof AnimationDrawable) {
                this.msbhaAnimation = (AnimationDrawable) bg;
                this.msbhaAnimation.selectDrawable(0);
            }
        }
    }

    private void initializeTouchArea() {
        View touchArea = findViewById(R.id.tasbeehTouchArea);
        if (touchArea != null) {
            touchArea.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    int action = event.getActionMasked();
                    int actionIndex = event.getActionIndex();
                    switch (action) {
                        case MotionEvent.ACTION_DOWN:
                            if (TasabeehActivity.this.isPaused) {
                                return false;
                            }
                            TasabeehActivity.this.activePointerId = event.getPointerId(actionIndex);
                            animateMasbahaPress();
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            if (TasabeehActivity.this.activePointerId == MotionEvent.INVALID_POINTER_ID) {
                                return false;
                            }
                            boolean insideMove = event.getY() >= 0.0f && event.getY() <= v.getHeight();
                            if (!insideMove) {
                                resetMasbahaScale();
                            }
                            return true;
                        case MotionEvent.ACTION_UP:
                            if (TasabeehActivity.this.activePointerId != MotionEvent.INVALID_POINTER_ID
                                    && event.getPointerId(actionIndex) == TasabeehActivity.this.activePointerId) {
                                TasabeehActivity.this.activePointerId = MotionEvent.INVALID_POINTER_ID;
                                resetMasbahaScale();
                                boolean insideUp = event.getY() >= 0.0f && event.getY() <= v.getHeight();
                                if (insideUp) {
                                    performTasbeehIncrement();
                                    v.performClick();
                                }
                                return true;
                            }
                            return false;
                        case MotionEvent.ACTION_POINTER_UP:
                            if (event.getPointerId(actionIndex) == TasabeehActivity.this.activePointerId) {
                                TasabeehActivity.this.activePointerId = MotionEvent.INVALID_POINTER_ID;
                                resetMasbahaScale();
                            }
                            return true;
                        case MotionEvent.ACTION_CANCEL:
                            TasabeehActivity.this.activePointerId = MotionEvent.INVALID_POINTER_ID;
                            resetMasbahaScale();
                            return true;
                        default:
                            return false;
                    }
                }
            });
        }
    }

    private void animateMasbahaPress() {
        if (this.imgvMasbaha != null) {
            this.imgvMasbaha.animate().cancel();
            this.imgvMasbaha.animate()
                    .scaleX(0.96f)
                    .scaleY(0.96f)
                    .setDuration(PRESS_ANIM_DURATION_MS)
                    .start();
        }
    }

    private void resetMasbahaScale() {
        if (this.imgvMasbaha != null) {
            this.imgvMasbaha.animate().cancel();
            this.imgvMasbaha.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setDuration(RELEASE_ANIM_DURATION_MS)
                    .start();
        }
    }

    private void initilalizeMuteButton() {
        final Button bt = (Button) findViewById(R.id.btnIsMutable);
        if (bt == null) {
            return;
        }
        final SharedPreferences pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        this.isMute = pref.getInt(ApplicationConstants.SOUND_PREFERENCES, 0) == 0;
        bt.setBackgroundResource(this.isMute ? R.drawable.mute : R.drawable.sound);
        bt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor edit = pref.edit();
                if (TasabeehActivity.this.isMute) {
                    bt.setBackgroundResource(R.drawable.sound);
                    TasabeehActivity.this.isMute = false;
                    edit.putInt(ApplicationConstants.SOUND_PREFERENCES, 1);
                } else {
                    bt.setBackgroundResource(R.drawable.mute);
                    TasabeehActivity.this.isMute = true;
                    edit.putInt(ApplicationConstants.SOUND_PREFERENCES, 0);
                }
                edit.apply();
            }
        });
    }

    private void initilizeCheckBox() {
        CheckBox ck = (CheckBox) findViewById(R.id.ckShahed);
        if (ck == null) {
            return;
        }
        Utils.setText(ck, getResources().getString(R.string.show_shahed));
        ck.setLayoutDirection(DialogHelper.isRtlLanguage()
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR);
        ck.setChecked(this.isShahedShown);
        ck.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                TasabeehActivity.this.isShahedShown = isChecked;
                if (!isChecked) {
                    hideShahedBannerImmediately();
                }
            }
        });
    }

    private void processShahed() {
        if (this.count != 0 && this.count % 11 == 0 && this.isShahedShown) {
            showShahedBanner();
            vibrateDevice();
        }
    }

    private void showShahedBanner() {
        if (this.shahedBanner == null) {
            return;
        }
        this.mainHandler.removeCallbacks(this.hideShahedRunnable);
        this.shahedBanner.animate().cancel();
        this.shahedBanner.setVisibility(View.VISIBLE);
        this.shahedBanner.setAlpha(0f);
        this.shahedBanner.setScaleX(0.85f);
        this.shahedBanner.setScaleY(0.85f);
        this.shahedBanner.setTranslationY(DialogHelper.dp(this, 12));
        this.shahedBanner.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setDuration(200L)
                .start();
        this.mainHandler.postDelayed(this.hideShahedRunnable, SHAHED_BANNER_DURATION_MS);
    }

    private void hideShahedBannerImmediately() {
        this.mainHandler.removeCallbacks(this.hideShahedRunnable);
        if (this.shahedBanner != null) {
            this.shahedBanner.animate().cancel();
            this.shahedBanner.setVisibility(View.GONE);
            this.shahedBanner.setAlpha(0f);
            this.shahedBanner.setScaleX(1f);
            this.shahedBanner.setScaleY(1f);
            this.shahedBanner.setTranslationY(0f);
        }
    }

    private void vibrateDevice() {
        SharedPreferences pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        boolean isVibrateEnabled = pref.getInt(ApplicationConstants.VIBRATE_PREFERENCES, 0) == 1;
        if (isVibrateEnabled && this.vibrator != null && this.vibrator.hasVibrator()) {
            this.vibrator.vibrate(
                    VibrationEffect.createOneShot(VIBRATION_DURATION_MS, VibrationEffect.DEFAULT_AMPLITUDE));
        }
    }

    private void startTimer() {
        this.isTimerStarted = true;
        if (this.timer != null) {
            this.timer.start();
        }
    }

    private void pauseTimer() {
        if (this.timer != null) {
            this.timer.stop();
            this.endTimeString = this.timer.getSeconds();
        }
    }

    private void resumeTimer() {
        if (this.timer != null) {
            this.timer.start();
        }
    }

    private void initializePauseButton() {
        final Button bt = (Button) findViewById(R.id.btPause);
        if (bt == null) {
            return;
        }
        bt.setBackgroundResource(R.drawable.pause);
        bt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!TasabeehActivity.this.isPaused) {
                    TasabeehActivity.this.pauseCurrentActivity();
                } else {
                    TasabeehActivity.this.dismissPauseDialog();
                    TasabeehActivity.this.enableAll();
                    bt.setBackgroundResource(R.drawable.pause);
                }
            }
        });
    }

    private void initializeInfoButton() {
        ImageButton infoBtn = (ImageButton) findViewById(R.id.btnTasbeehInfo);
        if (infoBtn == null) {
            return;
        }
        infoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TasabeehActivity.this.dismissTipDialog();
                TasabeehActivity.this.tipDialog = DialogHelper.showInfoDialog(
                        TasabeehActivity.this,
                        getString(R.string.tasbeeh_tip_title),
                        getString(R.string.tasbeeh_tip_body),
                        getString(R.string.ok),
                        null);
            }
        });
    }

    private void dismissTipDialog() {
        if (this.tipDialog != null) {
            if (this.tipDialog.isShowing()) {
                this.tipDialog.dismiss();
            }
            this.tipDialog = null;
        }
    }

    private void pauseCurrentActivity() {
        this.activePointerId = MotionEvent.INVALID_POINTER_ID;
        resetMasbahaScale();
        pauseTimer();
        this.isPaused = true;
        showPauseDialog();
    }

    private String formatElapsedTime() {
        if (this.timer != null) {
            return this.timer.getFormattedTime();
        }
        return Timer.formatSeconds(parseFallbackSeconds(this.endTimeString));
    }

    private static long parseFallbackSeconds(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return 0L;
        }
        try {
            return Math.max(0L, Long.parseLong(raw.trim()));
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private void showPauseDialog() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (this.pauseDialog != null && this.pauseDialog.isShowing()) {
            return;
        }

        View layout = LayoutInflater.from(this).inflate(R.layout.pause_dialog, null);
        layout.setLayoutDirection(DialogHelper.isRtlLanguage()
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR);

        TextView tvPauseTitle = (TextView) layout.findViewById(R.id.tvPauseTitle);
        if (tvPauseTitle != null) {
            tvPauseTitle.setText(getString(R.string.pause_dialog_title));
        }
        TextView tvSessionName = (TextView) layout.findViewById(R.id.tvPauseSessionName);
        if (tvSessionName != null) {
            tvSessionName.setText(this.tasbeehName != null ? this.tasbeehName : "");
        }
        TextView tvCountLabel = (TextView) layout.findViewById(R.id.tvPauseCountLabel);
        if (tvCountLabel != null) {
            tvCountLabel.setText(getString(R.string.pause_label_count));
        }
        TextView tvSessionCount = (TextView) layout.findViewById(R.id.tvPauseSessionCount);
        if (tvSessionCount != null) {
            tvSessionCount.setText(String.valueOf(this.count));
        }
        TextView tvTimeLabel = (TextView) layout.findViewById(R.id.tvPauseTimeLabel);
        if (tvTimeLabel != null) {
            tvTimeLabel.setText(getString(R.string.pause_label_time));
        }
        TextView tvSessionTime = (TextView) layout.findViewById(R.id.tvPauseSessionTime);
        if (tvSessionTime != null) {
            tvSessionTime.setText(formatElapsedTime());
        }

        Button btnResume = (Button) layout.findViewById(R.id.btnPauseResume);
        if (btnResume != null) {
            btnResume.setText(getString(R.string.pause_dialog_resume));
        }

        final Dialog dialog = DialogHelper.createDialog(this, layout, false);
        Utils.applyAppFont(layout);
        dialog.setCancelable(true);

        if (btnResume != null) {
            btnResume.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    TasabeehActivity.this.dismissPauseDialog();
                    TasabeehActivity.this.enableAll();
                }
            });
        }

        dialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface d) {
                TasabeehActivity.this.pauseDialog = null;
                finish();
            }
        });

        this.pauseDialog = dialog;
        DialogHelper.showCentered(dialog, this);
    }

    private void dismissPauseDialog() {
        if (this.pauseDialog != null) {
            if (this.pauseDialog.isShowing()) {
                this.pauseDialog.dismiss();
            }
            this.pauseDialog = null;
        }
    }

    private void enableAll() {
        this.isPaused = false;
        this.isBackFromPause = false;
        if (this.isTimerStarted) {
            resumeTimer();
        } else {
            if (this.timer != null) {
                this.timer.reset();
            }
            startTimer();
        }
    }

    private void initializeTvTsabeehName() {
        this.tasbeehName = getTasbeehName(tasbeehId);
        TextView tv = (TextView) findViewById(R.id.tvTsbeehName);
        if (tv != null) {
            Utils.setText(tv, this.tasbeehName);
        }
    }

    private void initializeTasbeehCountAndTime() {
        if (this.tvCounter != null) {
            Utils.setTypeFace(this.tvCounter);
            this.tvCounter.setText(String.valueOf(this.count));
        }
    }

    private String getTasbeehName(int id) {
        Cursor c = null;
        try {
            c = Azkar_DB_Adapter.select_tasbeehName_Categories(id);
            if (c != null && c.moveToFirst()) {
                int colIndex = c.getColumnIndex("CAT_NAME");
                if (colIndex >= 0) {
                    String name = c.getString(colIndex);
                    return name != null ? name : "";
                }
            }
        } finally {
            if (c != null) {
                c.close();
            }
        }
        return "";
    }

    private void playSound() {
        if (this.soundPool != null && this.isTickLoaded && this.tickSoundId != 0) {
            this.soundPool.play(this.tickSoundId, 1.0f, 1.0f, 1, 0, 1.0f);
        }
    }

    private void updateTvTasbeehCount() {
        if (this.tvCounter != null) {
            this.tvCounter.setText(String.valueOf(this.count));
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (this.isBackFromPause) {
            pauseCurrentActivity();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (this.isBackFromPause && (this.pauseDialog == null || !this.pauseDialog.isShowing())) {
            pauseCurrentActivity();
        }
    }

    @Override
    protected void onPause() {
        this.activePointerId = MotionEvent.INVALID_POINTER_ID;
        resetMasbahaScale();
        if (!isFinishing() && !isChangingConfigurations()) {
            pauseTimer();
            this.isPaused = true;
            this.isBackFromPause = true;
        }
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TASBEEH_ID, this.tasbeehId);
        outState.putInt(STATE_COUNT, this.count);
        outState.putInt(STATE_PERSISTED_COUNT, this.persistedCount);
        outState.putLong(STATE_PERSISTED_SECONDS, this.persistedSeconds);
        outState.putBoolean(STATE_SHAHED_SHOWN, this.isShahedShown);
        outState.putLong(STATE_TIMER_ELAPSED_MS, this.timer != null ? this.timer.getElapsedMillis() : 0L);
    }

    private void persistSessionDeltaAsync() {
        if (!this.isTimerStarted || this.tasbeehId <= 0) {
            return;
        }
        long currentSeconds = this.timer != null ? this.timer.getElapsedSeconds() : 0L;
        final int countDelta = this.count - this.persistedCount;
        final long secondsDelta = Math.max(0L, currentSeconds - this.persistedSeconds);
        if (countDelta <= 0 && secondsDelta <= 0L) {
            return;
        }
        this.persistedCount = this.count;
        this.persistedSeconds = Math.max(this.persistedSeconds, currentSeconds);
        final int targetId = this.tasbeehId;
        final android.content.Context appContext = getApplicationContext();
        Azkar_DB_Adapter.runAsync(new Runnable() {
            @Override
            public void run() {
                try {
                    Azkar_DB_Adapter.Init(appContext);
                    Azkar_DB_Adapter.open();
                    Azkar_DB_Adapter.increment_Categories_Count_Time(
                            String.valueOf(Math.max(0, countDelta)),
                            String.valueOf(secondsDelta),
                            String.valueOf(targetId));
                } catch (Exception e) {
                    Log.w(TAG, "Failed to save tasbeeh session", e);
                }
            }
        });
    }

    @Override
    protected void onStop() {
        this.mainHandler.removeCallbacks(this.hideShahedRunnable);
        dismissPauseDialog();
        dismissTipDialog();
        persistSessionDeltaAsync();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        this.mainHandler.removeCallbacks(this.hideShahedRunnable);
        dismissPauseDialog();
        dismissTipDialog();
        if (this.isTimerStarted) {
            pauseTimer();
            persistSessionDeltaAsync();
        }
        releaseSoundPool();
        super.onDestroy();
    }

    private void performTasbeehIncrement() {
        if (this.isPaused) {
            return;
        }
        this.count++;
        if (!this.isMute) {
            playSound();
        }
        processShahed();
        if (this.msbhaAnimation != null) {
            this.msbhaAnimation.stop();
            this.msbhaAnimation.selectDrawable(0);
            this.msbhaAnimation.start();
        }
        updateTvTasbeehCount();
    }
}
