package com.dot.azkari;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ToggleButton;
import android.widget.ViewFlipper;
import com.dot.adapter.database.Azkar_DB_Adapter;
import com.dot.constants.ApplicationConstants;
import com.dot.timer.Timer;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.xmlpull.v1.XmlPullParser;

/* JADX INFO: loaded from: classes.dex */
public class Prayers extends Activity {
    private volatile boolean isPlayingAudio;
    private final ExecutorService audioExecutor = Executors.newSingleThreadExecutor();
    private final AtomicInteger audioGeneration = new AtomicInteger(0);
    private volatile boolean activityDestroyed = false;
    private volatile boolean hasPendingOrActivePlayer = false;
    private AudioManager audioManager;
    private AudioFocusRequest audioFocusRequest;
    private AudioManager.OnAudioFocusChangeListener audioFocusListener;
    Date applicationPauseDate;
    Date applicationResumeDate;
    private String currentAudioName = "";
    private Boolean canPlaySound;
    private Boolean canVibrate;
    private String categoryId;
    private Chronometer chrone;
    private int currentRepetition;
    private ImageButton goToNextPrayer;
    private ImageButton imgbtnPrefer;
    private boolean isAutoPlayEnabled;
    private boolean isPlaying;
    private ViewFlipper mFlipper;
    private Boolean mustShowDialog;
    private Dialog pauseDialog;
    private boolean pauseDialogShown;
    private String prayerCategoryName = "";
    private Dialog preferDialog;
    private Dialog tipDialog;
    private MediaPlayer player;
    private Cursor prayersCursor;
    private SharedPreferences pref;
    private ProgressBar progress;
    private Stack<Progress> progressList;
    private int repetition;
    private SoundPool sfxPool;
    private int flipSoundId = 0;
    private int tickSoundId = 0;
    private ToggleButton tbtAutoPlay;
    private Timer timer;
    private TextView txvPrayerTitle;
    private TextView txvPrayers;
    private TextView txvPrayersRepitition;
    private Vibrator vibrator;
    private Boolean wasPosted;
    private GestureDetector gestureDetector;
    private final Handler applicationHandler = new Handler(Looper.getMainLooper());
    private boolean callReceived = false;
    Runnable notificationRunnable = new Runnable() { // from class: com.dot.azkari.Prayers.2
        @Override // java.lang.Runnable
        public void run() {
            if (!Prayers.this.wasPosted.booleanValue()) {
                if (!Prayers.this.wasPosted.booleanValue() && !Utils.isOnline(Prayers.this)) {
                    Utils.getToast(Prayers.this, Prayers.this.getString(R.string.no_internet_Access), R.drawable.failed, 1).show();
                    return;
                } else {
                    Utils.getToast(Prayers.this, Prayers.this.getString(R.string.failed_To_Post), R.drawable.failed, 1).show();
                    return;
                }
            }
            Utils.getToast(Prayers.this, Prayers.this.getString(R.string.successfully_Posted), R.drawable.success, 1).show();
        }
    };

    enum Sounds {
        PAGEFLIP,
        CUSROM_SOUND;

        /* JADX INFO: renamed from: values, reason: to resolve conflict with enum method */
        public static Sounds[] valuesCustom() {
            Sounds[] soundsArrValuesCustom = values();
            int length = soundsArrValuesCustom.length;
            Sounds[] soundsArr = new Sounds[length];
            System.arraycopy(soundsArrValuesCustom, 0, soundsArr, 0, length);
            return soundsArr;
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utils.ensureLocaleAndFont(this);
        Azkar_DB_Adapter.Init(this);
        String catId = getIntent() != null ? getIntent().getStringExtra("CAT_ID") : null;
        if (catId == null || catId.trim().isEmpty()) {
            finish();
            return;
        }
        this.categoryId = catId.trim();
        setContentView(R.layout.prayers);
        initializeVariables();
        startTimer();
        initializeTextViews();
        initializePlayer();
        initializeHandlers();
        initializeProgressBar();
        loadPrayers();
        setLayoutDirection();
        loadVibrationAndSoundStatus();
        initializeAutoPlaySettings();
        initializeToggleBtn();
        initializeCallDetector();
    }

    private void initializeCallDetector() {
        try {
            this.audioManager = (AudioManager) getSystemService(android.content.Context.AUDIO_SERVICE);
            this.audioFocusListener = new AudioManager.OnAudioFocusChangeListener() {
                @Override
                public void onAudioFocusChange(int focusChange) {
                    if (focusChange == AudioManager.AUDIOFOCUS_LOSS
                            || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                        Prayers.this.applicationHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                if (Prayers.this.activityDestroyed) {
                                    return;
                                }
                                if (Prayers.this.isPlayingAudio) {
                                    Prayers.this.callReceived = true;
                                    Prayers.this.applicationResumeDate = new Date();
                                    if (Prayers.this.timer != null) {
                                        Prayers.this.timer.stop();
                                    }
                                    Prayers.this.mustShowDialog = true;
                                    Prayers.this.pauseAudioAsync();
                                }
                            }
                        });
                    }
                }
            };
        } catch (Exception ignored) {
        }
    }

    private void requestPlaybackAudioFocus() {
        if (this.audioManager == null || this.audioFocusListener == null) {
            return;
        }
        try {
            if (this.audioFocusRequest == null) {
                AudioAttributes attrs = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build();
                this.audioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                        .setAudioAttributes(attrs)
                        .setOnAudioFocusChangeListener(this.audioFocusListener)
                        .build();
            }
            this.audioManager.requestAudioFocus(this.audioFocusRequest);
        } catch (Exception ignored) {
        }
    }

    private void abandonPlaybackAudioFocus() {
        if (this.audioManager != null && this.audioFocusRequest != null) {
            try {
                this.audioManager.abandonAudioFocusRequest(this.audioFocusRequest);
            } catch (Exception ignored) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playAudio() {
        if (this.activityDestroyed || isFinishing() || isDestroyed() || this.audioExecutor.isShutdown()) {
            return;
        }
        final int gen = this.audioGeneration.incrementAndGet();
        final String audioName = this.currentAudioName != null ? this.currentAudioName.trim() : "";
        if (audioName.isEmpty()) {
            this.isPlayingAudio = false;
            this.hasPendingOrActivePlayer = false;
            abandonPlaybackAudioFocus();
            try {
                this.audioExecutor.execute(new Runnable() {
                    @Override
                    public void run() {
                        Prayers.this.releasePlayerSync();
                    }
                });
            } catch (Exception ignored) {
            }
            return;
        }
        requestPlaybackAudioFocus();
        this.isPlayingAudio = true;
        this.hasPendingOrActivePlayer = true;
        final android.content.Context appCtx = getApplicationContext();
        final String pkgName = getPackageName();
        try {
            this.audioExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    Prayers.this.releasePlayerSync();
                    if (Prayers.this.activityDestroyed || Prayers.this.audioGeneration.get() != gen) {
                        return;
                    }
                    int resId = appCtx.getResources().getIdentifier(audioName, "raw", pkgName);
                    if (resId == 0) {
                        Prayers.this.applicationHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                if (!Prayers.this.activityDestroyed && Prayers.this.audioGeneration.get() == gen) {
                                    Prayers.this.isPlayingAudio = false;
                                    Prayers.this.hasPendingOrActivePlayer = false;
                                    Prayers.this.abandonPlaybackAudioFocus();
                                }
                            }
                        });
                        return;
                    }
                    MediaPlayer mp = null;
                    try {
                        mp = MediaPlayer.create(appCtx, resId);
                    } catch (Exception ignored) {
                    }
                    if (mp == null) {
                        Prayers.this.applicationHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                if (!Prayers.this.activityDestroyed && Prayers.this.audioGeneration.get() == gen) {
                                    Prayers.this.isPlayingAudio = false;
                                    Prayers.this.hasPendingOrActivePlayer = false;
                                    Prayers.this.abandonPlaybackAudioFocus();
                                }
                            }
                        });
                        return;
                    }
                    if (Prayers.this.activityDestroyed || Prayers.this.audioGeneration.get() != gen) {
                        try {
                            mp.release();
                        } catch (Exception ignored) {
                        }
                        return;
                    }
                    final MediaPlayer createdMp = mp;
                    createdMp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.dot.azkari.Prayers.6
                        @Override // android.media.MediaPlayer.OnCompletionListener
                        public void onCompletion(MediaPlayer arg0) {
                            Prayers.this.applicationHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (Prayers.this.activityDestroyed
                                            || Prayers.this.isFinishing()
                                            || Prayers.this.isDestroyed()
                                            || Prayers.this.audioGeneration.get() != gen) {
                                        return;
                                    }
                                    Prayers.this.isPlayingAudio = false;
                                    if (!Prayers.this.isAutoPlayEnabled) {
                                        Prayers.this.abandonPlaybackAudioFocus();
                                        return;
                                    }
                                    Prayers.this.loadNextPrayer(false);
                                }
                            });
                        }
                    });
                    createdMp.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.dot.azkari.Prayers.7
                        @Override // android.media.MediaPlayer.OnErrorListener
                        public boolean onError(MediaPlayer mp2, int what, int extra) {
                            if (!Prayers.this.audioExecutor.isShutdown()) {
                                try {
                                    Prayers.this.audioExecutor.execute(new Runnable() {
                                        @Override
                                        public void run() {
                                            Prayers.this.releasePlayerSync();
                                        }
                                    });
                                } catch (Exception ignored) {
                                }
                            }
                            Prayers.this.applicationHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (!Prayers.this.activityDestroyed && Prayers.this.audioGeneration.get() == gen) {
                                        Prayers.this.isPlayingAudio = false;
                                        Prayers.this.hasPendingOrActivePlayer = false;
                                        Prayers.this.abandonPlaybackAudioFocus();
                                    }
                                }
                            });
                            return true;
                        }
                    });
                    try {
                        Prayers.this.player = createdMp;
                        createdMp.start();
                    } catch (Exception e) {
                        Prayers.this.releasePlayerSync();
                        Prayers.this.applicationHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                if (!Prayers.this.activityDestroyed && Prayers.this.audioGeneration.get() == gen) {
                                    Prayers.this.isPlayingAudio = false;
                                    Prayers.this.hasPendingOrActivePlayer = false;
                                    Prayers.this.abandonPlaybackAudioFocus();
                                }
                            }
                        });
                    }
                }
            });
        } catch (Exception ignored) {
            this.isPlayingAudio = false;
            this.hasPendingOrActivePlayer = false;
            abandonPlaybackAudioFocus();
        }
    }

    private void releasePlayerSync() {
        MediaPlayer mp = this.player;
        this.player = null;
        if (mp != null) {
            try {
                mp.setOnCompletionListener(null);
                mp.setOnErrorListener(null);
                if (mp.isPlaying()) {
                    mp.stop();
                }
            } catch (Exception ignored) {
            }
            try {
                mp.release();
            } catch (Exception ignored) {
            }
        }
    }

    private void pauseAudioAsync() {
        final int gen = this.audioGeneration.get();
        if (!this.hasPendingOrActivePlayer || this.audioExecutor.isShutdown()) {
            return;
        }
        try {
            this.audioExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    if (Prayers.this.activityDestroyed || Prayers.this.audioGeneration.get() != gen) {
                        return;
                    }
                    MediaPlayer mp = Prayers.this.player;
                    if (mp != null) {
                        try {
                            if (mp.isPlaying()) {
                                mp.pause();
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }
            });
        } catch (Exception ignored) {
        }
    }

    private void resumeAudioAsync() {
        final int gen = this.audioGeneration.get();
        if (!this.isPlayingAudio || !this.hasPendingOrActivePlayer || this.audioExecutor.isShutdown()) {
            return;
        }
        requestPlaybackAudioFocus();
        try {
            this.audioExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    if (Prayers.this.activityDestroyed || Prayers.this.audioGeneration.get() != gen) {
                        return;
                    }
                    MediaPlayer mp = Prayers.this.player;
                    if (mp != null) {
                        try {
                            mp.start();
                        } catch (Exception ignored) {
                        }
                    }
                }
            });
        } catch (Exception ignored) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopAudio() {
        this.audioGeneration.incrementAndGet();
        this.isPlayingAudio = false;
        abandonPlaybackAudioFocus();
        this.hasPendingOrActivePlayer = false;
        if (!this.audioExecutor.isShutdown()) {
            try {
                this.audioExecutor.execute(new Runnable() {
                    @Override
                    public void run() {
                        Prayers.this.releasePlayerSync();
                    }
                });
            } catch (Exception ignored) {
            }
        }
    }

    private void initializeAutoPlaySettings() {
        this.tbtAutoPlay = (ToggleButton) findViewById(R.id.tbtAutoPlay);
        this.tbtAutoPlay.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.dot.azkari.Prayers.8
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Prayers.this.isAutoPlayEnabled = isChecked;
                Prayers.this.updateAutoPlayButtonVisual(Prayers.this.tbtAutoPlay, isChecked);
                if (isChecked) {
                    Prayers.this.playAudio();
                    return;
                }
                Prayers.this.stopAudio();
            }
        });
    }

    private void updateAutoPlayButtonVisual(ToggleButton btn, boolean isActive) {
        if (btn == null) {
            return;
        }
        btn.setLayoutDirection(DialogHelper.isRtlLanguage()
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR);
        int iconSize = DialogHelper.dp(this, 16);
        int padH = DialogHelper.dp(this, 18);
        int padV = DialogHelper.dp(this, 8);
        btn.setTextColor(Color.WHITE);
        if (isActive) {
            btn.setBackgroundResource(R.drawable.bg_btn_emerald_active);
            btn.setPaddingRelative(padH, padV, padH, padV);
            Drawable stopIcon = getDrawable(R.drawable.ic_stop_white);
            if (stopIcon != null) {
                stopIcon.setBounds(0, 0, iconSize, iconSize);
            }
            btn.setCompoundDrawablesRelative(stopIcon, null, null, null);
        } else {
            btn.setBackgroundResource(R.drawable.bg_btn_autoplay_idle);
            btn.setPaddingRelative(padH, padV, padH, padV);
            Drawable playIcon = getDrawable(R.drawable.ic_play_sky);
            if (playIcon != null) {
                playIcon.setBounds(0, 0, iconSize, iconSize);
            }
            btn.setCompoundDrawablesRelative(playIcon, null, null, null);
        }
    }

    private void initializeVibrationAndSoundHandler() {
        final SharedPreferences.Editor editor = this.pref.edit();
        Button btnVibrate = (Button) findViewById(R.id.btnVibtate);
        btnVibrate.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Prayers.9
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Prayers.this.canVibrate = Boolean.valueOf(!Prayers.this.canVibrate.booleanValue());
                if (Prayers.this.canVibrate.booleanValue()) {
                    editor.putInt(ApplicationConstants.VIBRATE_PREFERENCES, 1);
                } else {
                    editor.putInt(ApplicationConstants.VIBRATE_PREFERENCES, 0);
                }
                editor.apply();
                Prayers.this.setIcons();
            }
        });
        Button imgbtnSound = (Button) findViewById(R.id.btnSound);
        imgbtnSound.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Prayers.10
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Prayers.this.canPlaySound = Boolean.valueOf(!Prayers.this.canPlaySound.booleanValue());
                if (Prayers.this.canPlaySound.booleanValue()) {
                    editor.putInt(ApplicationConstants.SOUND_PREFERENCES, 1);
                } else {
                    editor.putInt(ApplicationConstants.SOUND_PREFERENCES, 0);
                }
                editor.apply();
                Prayers.this.setIcons();
            }
        });
    }

    private void loadVibrationAndSoundStatus() {
        int vibrate = this.pref.getInt(ApplicationConstants.VIBRATE_PREFERENCES, 0);
        if (vibrate == 1) {
            this.canVibrate = true;
        } else {
            this.canVibrate = false;
        }
        int sound = this.pref.getInt(ApplicationConstants.SOUND_PREFERENCES, 0);
        if (sound == 1) {
            this.canPlaySound = true;
        } else {
            this.canPlaySound = false;
        }
        setIcons();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setIcons() {
        Button imgbtnSound = (Button) findViewById(R.id.btnSound);
        imgbtnSound.setBackgroundResource(this.canPlaySound.booleanValue() ? R.drawable.sound : R.drawable.mute);
        Button imgbtnVibrate = (Button) findViewById(R.id.btnVibtate);
        imgbtnVibrate.setBackgroundResource(this.canVibrate.booleanValue() ? R.drawable.vibrate_on : R.drawable.vibrate_off);
    }

    private void setLayoutDirection() {
        boolean isRtl = DialogHelper.isRtlLanguage();
        int dir = isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR;
        this.txvPrayers.setLayoutDirection(dir);
        this.txvPrayers.setTextDirection(isRtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
        this.txvPrayers.setGravity(Gravity.START);
        this.txvPrayers.invalidate();
        this.mFlipper.setLayoutDirection(dir);
        this.mFlipper.setForegroundGravity(Gravity.START);
        this.mFlipper.invalidate();
    }

    private void initializeVariables() {
        this.progressList = new Stack<>();
        this.currentRepetition = 1;
        this.txvPrayersRepitition = (TextView) findViewById(R.id.txvRepetition);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vm = (VibratorManager) getSystemService(VIBRATOR_MANAGER_SERVICE);
            this.vibrator = vm != null ? vm.getDefaultVibrator() : null;
        } else {
            this.vibrator = getLegacyVibrator();
        }
        this.pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        this.mFlipper = (ViewFlipper) findViewById(R.id.flipper);
        this.mustShowDialog = false;
        this.isPlayingAudio = false;
        this.isAutoPlayEnabled = false;
    }

    @SuppressWarnings("deprecation")
    private Vibrator getLegacyVibrator() {
        return (Vibrator) getSystemService(VIBRATOR_SERVICE);
    }

    private void initializeBackButtonHandler() {
        ImageButton imgbutBack = (ImageButton) findViewById(R.id.imgbtnBack);
        imgbutBack.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Prayers.11
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Prayers.this.loadPreviousPrayer();
            }
        });
    }

    private void initializeNextButtonHandler() {
        ImageButton imgbutNext = (ImageButton) findViewById(R.id.imgbtnNext);
        imgbutNext.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Prayers.12
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Prayers.this.loadNextPrayer(false);
            }
        });
        this.goToNextPrayer = (ImageButton) findViewById(R.id.imgbtnGoToNextPrayer);
        this.goToNextPrayer.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Prayers.13
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Prayers.this.loadNextPrayer(true);
            }
        });
    }

    private void initializePlayer() {
        this.isPlaying = false;
        releaseSfxPool();
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        this.sfxPool = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build();
        this.flipSoundId = this.sfxPool.load(this, R.raw.page_flip, 1);
        this.tickSoundId = this.sfxPool.load(this, R.raw.tick, 1);
    }

    private void releaseSfxPool() {
        this.flipSoundId = 0;
        this.tickSoundId = 0;
        if (this.sfxPool != null) {
            try {
                this.sfxPool.release();
            } catch (Exception ignored) {
            }
            this.sfxPool = null;
        }
    }

    private void playSound(Sounds soundSrc) {
        if (this.canPlaySound != null && this.canPlaySound.booleanValue() && this.sfxPool != null) {
            int sampleId = (soundSrc == Sounds.CUSROM_SOUND) ? this.tickSoundId : this.flipSoundId;
            if (sampleId != 0) {
                try {
                    this.sfxPool.play(sampleId, 1.0f, 1.0f, 1, 0, 1.0f);
                } catch (Exception ignored) {
                }
            }
        }
    }

    private void initializeProgressBar() {
        this.progress = (ProgressBar) findViewById(R.id.progress);
        Azkar_DB_Adapter.open();
        this.progress.setMax(Azkar_DB_Adapter.select_prayers_repetition_sum(this.categoryId));
    }

    private void loadPrayers() {
        this.prayersCursor = Azkar_DB_Adapter.select_prayers_by_catid(this.categoryId);
        if (this.prayersCursor != null && this.prayersCursor.moveToFirst()) {
            Utils.setText(this.txvPrayers, this.prayersCursor.getString(this.prayersCursor.getColumnIndexOrThrow("PRA_TEXT")));
            this.txvPrayers.setTag(this.prayersCursor.getString(this.prayersCursor.getColumnIndexOrThrow("PRA_ID")));
            this.repetition = this.prayersCursor.getInt(this.prayersCursor.getColumnIndexOrThrow("PRA_REPETITION"));
            Utils.setTypeFace(this.txvPrayersRepitition);
            this.txvPrayersRepitition.setText(this.currentRepetition + "/" + this.repetition);
            String prefTxt = this.prayersCursor.getString(this.prayersCursor.getColumnIndexOrThrow("PRA_PREFE"));
            if (prefTxt == null || prefTxt.trim().isEmpty()) {
                this.imgbtnPrefer.setVisibility(View.GONE);
            }
            this.currentAudioName = this.prayersCursor.getString(this.prayersCursor.getColumnIndexOrThrow("PRA_AUD"));
            this.progress.incrementSecondaryProgressBy(this.repetition);
            this.progress.incrementProgressBy(1);
            setEnabledBackButton(false);
        } else {
            if (this.prayersCursor != null && !this.prayersCursor.isClosed()) {
                this.prayersCursor.close();
            }
            this.prayersCursor = null;
            finish();
        }
    }

    public void loadNextPrayer(boolean SkipCurrent) {
        if (this.isPlayingAudio || this.hasPendingOrActivePlayer) {
            stopAudio();
        }
        if (this.progress.getSecondaryProgress() == this.progress.getProgress() || SkipCurrent) {
            if (this.prayersCursor != null && this.prayersCursor.moveToNext()) {
                this.currentRepetition = 1;
                Utils.setText(this.txvPrayers, this.prayersCursor.getString(this.prayersCursor.getColumnIndexOrThrow("PRA_TEXT")));
                this.txvPrayers.setTag(this.prayersCursor.getString(this.prayersCursor.getColumnIndexOrThrow("PRA_ID")));
                this.repetition = this.prayersCursor.getInt(this.prayersCursor.getColumnIndexOrThrow("PRA_REPETITION"));
                this.txvPrayersRepitition.setText(this.currentRepetition + "/" + this.repetition);
                if (SkipCurrent) {
                    this.progress.incrementProgressBy(this.progress.getSecondaryProgress() - this.progress.getProgress());
                    this.progressList.push(new Progress(this.progress.getSecondaryProgress(), this.progress.getSecondaryProgress()));
                } else {
                    this.progressList.push(new Progress(this.progress.getProgress(), this.progress.getSecondaryProgress()));
                }
                this.progress.incrementSecondaryProgressBy(this.repetition);
                this.progress.incrementProgressBy(1);
                String prefTxt = this.prayersCursor.getString(this.prayersCursor.getColumnIndexOrThrow("PRA_PREFE"));
                if (prefTxt == null || prefTxt.trim().isEmpty()) {
                    this.imgbtnPrefer.setVisibility(View.GONE);
                } else {
                    this.imgbtnPrefer.setVisibility(View.VISIBLE);
                }
                this.currentAudioName = this.prayersCursor.getString(this.prayersCursor.getColumnIndexOrThrow("PRA_AUD"));
                ScrollView sv = (ScrollView) findViewById(R.id.scrollviewText);
                if (sv != null) {
                    sv.scrollTo(0, 0);
                }
                if (this.isAutoPlayEnabled) {
                    playAudio();
                } else {
                    playSound(Sounds.PAGEFLIP);
                }
                vibrateDevice();
                animatePrayerTransition(true);
            } else {
                this.isAutoPlayEnabled = false;
                if (this.tbtAutoPlay != null) {
                    this.tbtAutoPlay.setChecked(false);
                    updateAutoPlayButtonVisual(this.tbtAutoPlay, false);
                }
                this.timer.stop();
                Azkar_DB_Adapter.open();
                updateCountAndTime();
                finish();
                return;
            }
        } else {
            this.progress.incrementProgressBy(1);
            this.currentRepetition++;
            this.txvPrayersRepitition.setText(String.valueOf(this.currentRepetition) + "/" + this.repetition);
            if (this.isAutoPlayEnabled) {
                playAudio();
            } else {
                playSound(Sounds.CUSROM_SOUND);
            }
            if (this.txvPrayers != null) {
                this.txvPrayers.animate().cancel();
                this.txvPrayers.setAlpha(0.84f);
                this.txvPrayers.animate().alpha(1.0f).setDuration(110L).start();
            }
        }
        setEnabledBackButton(true);
    }

    private void updateCountAndTime() {
        Azkar_DB_Adapter.increment_Categories_Count_Time(this.timer.getSeconds(), this.categoryId);
    }

    private void initializeTextViews() {
        this.txvPrayers = (TextView) findViewById(R.id.tvPrayerTxt);
        this.txvPrayerTitle = (TextView) findViewById(R.id.tvPrayerTitle);
        SharedPreferences pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        int prayerFontSize = pref.getInt(ApplicationConstants.PRAYERS_TEXT_FONT_SIZE, 17);
        this.txvPrayers.setTextSize(prayerFontSize);
        this.txvPrayerTitle.setTextSize(19.0f);
        final int touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        final boolean[] verticalScrollStarted = new boolean[]{false};
        this.gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapUp(MotionEvent e) {
                ScrollView sv = (ScrollView) Prayers.this.findViewById(R.id.scrollviewText);
                boolean inBounds = sv == null || (e != null && e.getY() >= 0.0f && e.getY() <= sv.getHeight());
                if (!Prayers.this.pauseDialogShown && !verticalScrollStarted[0] && inBounds) {
                    Prayers.this.loadNextPrayer(false);
                    return true;
                }
                return false;
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null || Prayers.this.pauseDialogShown || verticalScrollStarted[0]) {
                    return false;
                }
                float dx = e2.getX() - e1.getX();
                float dy = e2.getY() - e1.getY();
                int minSwipe = DialogHelper.dp(Prayers.this, 48);
                if (Math.abs(dx) > minSwipe && Math.abs(dx) > Math.abs(dy) * 1.25f) {
                    boolean swipeNext = (dx < 0.0f);
                    if (swipeNext) {
                        Prayers.this.loadNextPrayer(false);
                    } else {
                        Prayers.this.loadPreviousPrayer();
                    }
                    return true;
                }
                return false;
            }
        });
        final ScrollView scroll = (ScrollView) findViewById(R.id.scrollviewText);
        if (scroll != null) {
            scroll.setOnTouchListener(new View.OnTouchListener() {
                private float downX;
                private float downY;
                private boolean gestureHandled;

                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    int action = event.getActionMasked();
                    if (action == MotionEvent.ACTION_DOWN) {
                        this.downX = event.getX();
                        this.downY = event.getY();
                        this.gestureHandled = false;
                        verticalScrollStarted[0] = false;
                    } else if (action == MotionEvent.ACTION_MOVE && !verticalScrollStarted[0]) {
                        float dx = event.getX() - this.downX;
                        float dy = event.getY() - this.downY;
                        if (Math.abs(dy) > touchSlop && Math.abs(dy) > Math.abs(dx)) {
                            verticalScrollStarted[0] = true;
                        }
                    } else if (action == MotionEvent.ACTION_CANCEL) {
                        verticalScrollStarted[0] = false;
                        return false;
                    }
                    if (!verticalScrollStarted[0]
                            && Prayers.this.gestureDetector != null
                            && Prayers.this.gestureDetector.onTouchEvent(event)) {
                        this.gestureHandled = true;
                        return true;
                    }
                    if (action == MotionEvent.ACTION_UP
                            && !this.gestureHandled
                            && !verticalScrollStarted[0]
                            && !Prayers.this.pauseDialogShown) {
                        float dx = event.getX() - this.downX;
                        float dy = event.getY() - this.downY;
                        int minDrag = DialogHelper.dp(Prayers.this, 64);
                        if (Math.abs(dx) > minDrag && Math.abs(dx) > Math.abs(dy) * 1.4f) {
                            boolean swipeNext = (dx < 0.0f);
                            if (swipeNext) {
                                Prayers.this.loadNextPrayer(false);
                            } else {
                                Prayers.this.loadPreviousPrayer();
                            }
                            return true;
                        }
                        v.performClick();
                    }
                    return false;
                }
            });
        }
        String prayerTitle = Azkar_DB_Adapter.select_category_name_by_category_ID(this.categoryId);
        this.prayerCategoryName = prayerTitle != null ? prayerTitle : "";
        Utils.setText(this.txvPrayerTitle, this.prayerCategoryName);
    }

    private void initializeToggleBtn() {
        this.tbtAutoPlay = (ToggleButton) findViewById(R.id.tbtAutoPlay);
        if (this.tbtAutoPlay != null) {
            String stopLabel = getString(R.string.stopAutoPlay);
            String startLabel = getString(R.string.startAutoPlay);
            Utils.setText(this.tbtAutoPlay, stopLabel, startLabel);
            updateAutoPlayButtonVisual(this.tbtAutoPlay, false);
        }
    }

    private void initializeHandlers() {
        initializeNativeShareListener();
        initializeInfoListener();
        initializeControlListener();
        initializePrayerPreferListener();
        initializeBackButtonHandler();
        initializeNextButtonHandler();
        initializeVibrationAndSoundHandler();
    }

    private void initializeInfoListener() {
        ImageButton infoBtn = (ImageButton) findViewById(R.id.btnPrayerInfo);
        if (infoBtn == null) {
            return;
        }
        infoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Prayers.this.dismissTipDialog();
                Prayers.this.tipDialog = DialogHelper.showInfoDialog(
                        Prayers.this,
                        getString(R.string.prayers_tip_title),
                        getString(R.string.prayers_tip_body),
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

    private void initializeNativeShareListener() {
        ImageButton imgbtnNativeShareShare = (ImageButton) findViewById(R.id.imgbtnNativeShare);
        imgbtnNativeShareShare.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Prayers.17
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                try {
                    Intent sharingIntent = new Intent("android.intent.action.SEND");
                    sharingIntent.setType("text/plain");
                    String shareBody = Prayers.this.txvPrayers.getText().toString();
                    sharingIntent.putExtra("android.intent.extra.SUBJECT", String.valueOf(Prayers.this.getResources().getString(R.string.appNamedata)) + ", " + Prayers.this.txvPrayerTitle.getText().toString());
                    sharingIntent.putExtra("android.intent.extra.TEXT", shareBody);
                    Prayers.this.startActivity(Intent.createChooser(sharingIntent, Prayers.this.getResources().getString(R.string.shareingVia)));
                    Prayers.this.wasPosted = true;
                } catch (Exception e) {
                    Utils.getToast(Prayers.this, Prayers.this.getString(R.string.unable_to_open_link), R.drawable.failed, 0).show();
                }
            }
        });
    }

    private void initializePrayerPreferListener() {
        this.imgbtnPrefer = (ImageButton) findViewById(R.id.imgbtnPrayerPrefer);
        this.imgbtnPrefer.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Prayers.18
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Prayers.this.showPreferDialog();
            }
        });
    }

    @Override // android.app.Activity
    protected void onPause() {
        if (!isFinishing() && !isChangingConfigurations()) {
            if (this.isPlayingAudio && !this.isAutoPlayEnabled) {
                pauseAudioAsync();
                if (this.timer != null) {
                    this.timer.stop();
                }
                this.mustShowDialog = true;
            } else if (!this.isPlayingAudio && !this.isAutoPlayEnabled) {
                if (this.timer != null) {
                    this.timer.stop();
                }
                this.mustShowDialog = true;
            } else if (this.isPlayingAudio && this.isAutoPlayEnabled) {
                if (this.timer != null) {
                    this.timer.stop();
                }
                this.applicationPauseDate = new Date();
            }
        }
        super.onPause();
    }

    @Override // android.app.Activity
    protected void onResume() {
        if (this.isAutoPlayEnabled && this.applicationPauseDate != null && !this.pauseDialogShown) {
            if (!this.callReceived || this.applicationResumeDate == null) {
                this.applicationResumeDate = new Date();
            }
            long totalTime = Math.max(0L, this.applicationResumeDate.getTime() - this.applicationPauseDate.getTime());
            if (this.timer != null) {
                long milesDiff = totalTime + this.timer.getElapsedMillis();
                this.timer.setTime(Long.valueOf(milesDiff));
            }
            this.applicationPauseDate = null;
        }
        if (this.mustShowDialog.booleanValue()) {
            showPauseDialog();
            this.mustShowDialog = false;
        }
        if (!this.pauseDialogShown && this.timer != null) {
            this.timer.start();
        }
        this.callReceived = false;
        super.onResume();
    }

    private void initializeControlListener() {
        ImageButton imgbtnControl = (ImageButton) findViewById(R.id.imgbtnControl);
        imgbtnControl.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Prayers.19
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (Prayers.this.timer != null) {
                    Prayers.this.timer.stop();
                }
                if (Prayers.this.isPlayingAudio) {
                    Prayers.this.pauseAudioAsync();
                }
                Prayers.this.showPauseDialog();
            }
        });
    }

    private String formatElapsedTime() {
        if (this.timer != null) {
            return this.timer.getFormattedTime();
        }
        return Timer.formatSeconds(0L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showPauseDialog() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (this.pauseDialog != null && this.pauseDialog.isShowing()) {
            return;
        }
        this.pauseDialogShown = true;
        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View layout = layoutInflater.inflate(R.layout.pause_dialog, (ViewGroup) null);
        layout.setLayoutDirection(DialogHelper.isRtlLanguage()
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR);

        TextView tvPauseTitle = (TextView) layout.findViewById(R.id.tvPauseTitle);
        if (tvPauseTitle != null) {
            tvPauseTitle.setText(getString(R.string.pause_dialog_title));
        }
        TextView tvSessionName = (TextView) layout.findViewById(R.id.tvPauseSessionName);
        if (tvSessionName != null) {
            String name = (this.prayerCategoryName != null && !this.prayerCategoryName.isEmpty())
                    ? this.prayerCategoryName
                    : (this.txvPrayerTitle != null ? this.txvPrayerTitle.getText().toString() : "");
            tvSessionName.setText(name);
        }
        TextView tvCountLabel = (TextView) layout.findViewById(R.id.tvPauseCountLabel);
        if (tvCountLabel != null) {
            tvCountLabel.setText(getString(R.string.pause_label_count));
        }
        TextView tvSessionCount = (TextView) layout.findViewById(R.id.tvPauseSessionCount);
        if (tvSessionCount != null) {
            String repText = this.txvPrayersRepitition != null && this.txvPrayersRepitition.getText() != null
                    && this.txvPrayersRepitition.getText().length() > 0
                    ? this.txvPrayersRepitition.getText().toString()
                    : (this.currentRepetition + "/" + this.repetition);
            tvSessionCount.setText(repText);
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
            btnResume.setVisibility(View.VISIBLE);
            btnResume.setText(getString(R.string.pause_dialog_resume));
        }

        final Dialog dialog = DialogHelper.createDialog(this, layout, false);
        dialog.setCancelable(true);
        if (btnResume != null) {
            btnResume.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Prayers.20
                @Override // android.view.View.OnClickListener
                public void onClick(View arg0) {
                    if (dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    Prayers.this.pauseDialog = null;
                    Prayers.this.pauseDialogShown = false;
                    if (Prayers.this.isPlayingAudio) {
                        Prayers.this.resumeAudioAsync();
                    }
                    if (Prayers.this.timer != null) {
                        Prayers.this.timer.start();
                    }
                }
            });
        }
        dialog.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.dot.azkari.Prayers.21
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface d) {
                Prayers.this.pauseDialog = null;
                Prayers.this.pauseDialogShown = false;
                Prayers.this.finish();
            }
        });
        this.pauseDialog = dialog;
        Utils.applyAppFont(layout);
        DialogHelper.showCentered(dialog, this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showPreferDialog() {
        if (this.preferDialog != null && this.preferDialog.isShowing()) {
            this.preferDialog.dismiss();
        }
        Object tag = this.txvPrayers != null ? this.txvPrayers.getTag() : null;
        if (tag == null) {
            return;
        }
        String prayerID = tag.toString();
        LayoutInflater layoutInflater = LayoutInflater.from(this);
        View layout = layoutInflater.inflate(R.layout.prefer_dialog, (ViewGroup) null);
        boolean isRtl = DialogHelper.isRtlLanguage();
        layout.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);

        Button btnClose = (Button) layout.findViewById(R.id.btnPreferClose);
        if (btnClose != null) {
            btnClose.setText(getString(R.string.back));
        }
        TextView tvTitle = (TextView) layout.findViewById(R.id.tvPreferTitle);
        if (tvTitle != null) {
            tvTitle.setText(getString(R.string.preferDialogTitle));
            tvTitle.setGravity(Gravity.START);
            tvTitle.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        }
        TextView tvPreTxt = (TextView) layout.findViewById(R.id.tvPreferTxt);
        Azkar_DB_Adapter.open();
        String preferText = Azkar_DB_Adapter.select_prayer_prefer_by_prayerId(prayerID);
        if (tvPreTxt != null) {
            tvPreTxt.setText(preferText != null ? preferText : XmlPullParser.NO_NAMESPACE);
            tvPreTxt.setGravity(Gravity.START);
            tvPreTxt.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        }
        final Dialog dialog = DialogHelper.createDialog(this, layout, true);
        dialog.setCancelable(true);
        if (btnClose != null) {
            btnClose.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Prayers.22
                @Override // android.view.View.OnClickListener
                public void onClick(View arg0) {
                    if (dialog.isShowing()) {
                        dialog.dismiss();
                    }
                    Prayers.this.preferDialog = null;
                }
            });
        }
        dialog.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.dot.azkari.Prayers.23
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface d) {
                Prayers.this.preferDialog = null;
            }
        });
        this.preferDialog = dialog;
        Utils.applyAppFont(layout);
        DialogHelper.showCentered(dialog, this);
    }

    private void animatePrayerTransition(boolean forward) {
        if (this.txvPrayers == null) {
            return;
        }
        this.txvPrayers.animate().cancel();
        float offsetPx = DialogHelper.dp(this, forward ? 36 : -36);
        this.txvPrayers.setTranslationX(offsetPx);
        this.txvPrayers.setAlpha(0.25f);
        this.txvPrayers.animate()
                .translationX(0f)
                .alpha(1.0f)
                .setDuration(200L)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
    }

    private void startTimer() {
        this.chrone = (Chronometer) findViewById(R.id.ChronTimer);
        Utils.setTypeFace(this.chrone);
        this.timer = new Timer(this.chrone);
        this.timer.start();
    }

    public void loadPreviousPrayer() {
        if (this.progressList.size() != 0) {
            if (this.isPlayingAudio || this.hasPendingOrActivePlayer) {
                stopAudio();
            }
            Progress prog = this.progressList.pop();
            this.progress.setProgress(prog.getPrimaryValue());
            this.progress.setSecondaryProgress(prog.getSecondaryValue());
            if (this.prayersCursor != null && this.prayersCursor.moveToPrevious()) {
                Utils.setText(this.txvPrayers, this.prayersCursor.getString(this.prayersCursor.getColumnIndexOrThrow("PRA_TEXT")));
                this.txvPrayers.setTag(this.prayersCursor.getString(this.prayersCursor.getColumnIndexOrThrow("PRA_ID")));
                this.repetition = Math.max(1, this.prayersCursor.getInt(this.prayersCursor.getColumnIndexOrThrow("PRA_REPETITION")));
                this.currentRepetition = 1;
                this.txvPrayersRepitition.setText(this.currentRepetition + "/" + this.repetition);
                this.currentAudioName = this.prayersCursor.getString(this.prayersCursor.getColumnIndexOrThrow("PRA_AUD"));
                ScrollView sv = (ScrollView) findViewById(R.id.scrollviewText);
                if (sv != null) {
                    sv.scrollTo(0, 0);
                }
                String prefTxt = this.prayersCursor.getString(this.prayersCursor.getColumnIndexOrThrow("PRA_PREFE"));
                if (prefTxt == null || prefTxt.trim().isEmpty()) {
                    this.imgbtnPrefer.setVisibility(View.GONE);
                } else {
                    this.imgbtnPrefer.setVisibility(View.VISIBLE);
                }
                if (this.isAutoPlayEnabled) {
                    playAudio();
                }
                animatePrayerTransition(false);
            }
            if (!this.isAutoPlayEnabled) {
                playSound(Sounds.PAGEFLIP);
                return;
            }
            return;
        }
        setEnabledBackButton(false);
    }

    private void setEnabledBackButton(Boolean isEnabled) {
        ImageButton imgbtnBack = (ImageButton) findViewById(R.id.imgbtnBack);
        imgbtnBack.setEnabled(isEnabled.booleanValue());
    }

    private void vibrateDevice() {
        if (this.canVibrate != null && this.canVibrate.booleanValue()
                && this.vibrator != null && this.vibrator.hasVibrator()) {
            this.vibrator.vibrate(VibrationEffect.createOneShot(
                    500L, VibrationEffect.DEFAULT_AMPLITUDE));
        }
    }

    private void dismissActiveDialogs() {
        if (this.pauseDialog != null && this.pauseDialog.isShowing()) {
            this.pauseDialog.dismiss();
        }
        this.pauseDialog = null;
        this.pauseDialogShown = false;
        if (this.preferDialog != null && this.preferDialog.isShowing()) {
            this.preferDialog.dismiss();
        }
        this.preferDialog = null;
        dismissTipDialog();
    }

    @Override // android.app.Activity
    protected void onStop() {
        dismissActiveDialogs();
        super.onStop();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        this.activityDestroyed = true;
        this.audioGeneration.incrementAndGet();
        this.applicationHandler.removeCallbacksAndMessages(null);
        dismissActiveDialogs();
        abandonPlaybackAudioFocus();
        stopAudio();
        this.audioExecutor.shutdown();
        releaseSfxPool();
        if (this.prayersCursor != null && !this.prayersCursor.isClosed()) {
            this.prayersCursor.close();
        }
        this.prayersCursor = null;
        super.onDestroy();
    }
}
