package com.dot.azkari;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.ContextMenu;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.TabHost;
import android.widget.TabWidget;
import android.widget.TextView;
import com.arttech.languageCategory.Category;
import com.arttech.ramadan.RamadanPreferences;
import com.dot.adapter.database.Azkar_DB_Adapter;
import com.dot.arabic.ArabicUtilities;
import com.dot.constants.ApplicationConstants;
import java.util.Locale;
import org.xmlpull.v1.XmlPullParser;

/* JADX INFO: loaded from: classes.dex */
public class Menu extends Activity {
    private Dialog activeDialog;
    private Cursor azkarCursor;
    ImageButton btnAdd;
    private Locale currentLocale;
    private GridView gvPrayers;
    private TabHost host;
    ImageView imgNativeShare;
    private View selectedTasbeha;
    private Cursor tasabeehCursor;
    private Boolean wasPosted;
    GridView gvTasabeh = null;
    private final Handler applicationHandler = new Handler(Looper.getMainLooper());
    Runnable notificationRunnable = new Runnable() { // from class: com.dot.azkari.Menu.1
        @Override // java.lang.Runnable
        public void run() {
            if (!Menu.this.wasPosted.booleanValue()) {
                if (!Menu.this.wasPosted.booleanValue() && !Utils.isOnline(Menu.this)) {
                    Utils.getToast(Menu.this, Menu.this.getString(R.string.no_internet_Access), R.drawable.failed, 1).show();
                    return;
                } else {
                    Utils.getToast(Menu.this, Menu.this.getString(R.string.failed_To_Post), R.drawable.failed, 1).show();
                    return;
                }
            }
            Utils.getToast(Menu.this, Menu.this.getString(R.string.successfully_Posted), R.drawable.success, 1).show();
        }
    };

    @Override // android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utils.ensureLocaleAndFont(this);
        setContentView(R.layout.menu);
        Utils.setLocale(getBaseContext());
        applyLayoutDirection();
        initializeConstants();
        initializeAddButtonHandler();
        initializeNativeShareIconHandler();
        initializeTabHost();
        fillPrayersGridView();
        fillTasabeehGridView();
        initializeTabSwipeNavigation();
        checkNotificationPrayer();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        checkNotificationPrayer();
    }

    private void checkNotificationPrayer() {
        // Clear any legacy pref left by older versions so it never auto-opens Azkar
        Utils.setNotificationPrayerCatID(getApplicationContext(), "-1");
        Intent launch = getIntent();
        if (launch == null || !launch.hasExtra(ApplicationConstants.EXTRA_NOTIFICATION_CAT_ID)) {
            return;
        }
        String catId = launch.getStringExtra(ApplicationConstants.EXTRA_NOTIFICATION_CAT_ID);
        launch.removeExtra(ApplicationConstants.EXTRA_NOTIFICATION_CAT_ID);
        if (catId != null && !catId.trim().isEmpty() && !"-1".equals(catId.trim())) {
            try {
                if (Integer.parseInt(catId.trim()) != -1) {
                    String localizedCatId = Category.getLocalizedCategoryID(getApplicationContext(), catId.trim());
                    if (localizedCatId != null && !"-1".equals(localizedCatId)) {
                        startPrayersActivity(localizedCatId);
                    }
                }
            } catch (NumberFormatException ignored) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void OpenRTF() {
        Intent i = new Intent(this, (Class<?>) TasksMaster.class);
        startActivity(i);
    }

    private void initializeAddButtonHandler() {
        ImageButton rtf = (ImageButton) findViewById(R.id.imgRTf1);
        if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
            rtf.setBackgroundResource(R.drawable.rtf_selector);
        } else {
            rtf.setBackgroundResource(R.drawable.rtf_selector_english);
        }
        rtf.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Menu.5
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                Menu.this.OpenRTF();
            }
        });
        ImageButton rtf2 = (ImageButton) findViewById(R.id.imgRTf2);
        if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
            rtf2.setBackgroundResource(R.drawable.rtf_selector);
        } else {
            rtf2.setBackgroundResource(R.drawable.rtf_selector_english);
        }
        rtf2.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Menu.6
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                Menu.this.OpenRTF();
            }
        });
        this.btnAdd = (ImageButton) findViewById(R.id.btnCustom);
        this.btnAdd.setBackgroundResource(R.drawable.addtasbehaicon);
        this.btnAdd.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Menu.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Menu.this.showAddTasbeehDialog();
            }
        });
        ImageView img_menu = (ImageView) findViewById(R.id.imgMenu1);
        img_menu.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Menu.8
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                Menu.this.showOptionsMenuDialog();
            }
        });
        ImageView img_menu2 = (ImageView) findViewById(R.id.imgMenu2);
        img_menu2.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Menu.9
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                Menu.this.showOptionsMenuDialog();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showOptionsMenuDialog() {
        dismissActiveDialog();
        String[] labels = new String[]{
            getString(R.string.log_Option_Item),
            getString(R.string.settings_Option_Item),
            getString(R.string.notificationsSettings),
            getString(R.string.help_Option_Item),
            getString(R.string.about_Option_Item)
        };
        int[] icons = new int[]{
            R.drawable.ic_menu_history,
            R.drawable.ic_menu_settings,
            R.drawable.ic_menu_notifications,
            R.drawable.ic_menu_help,
            R.drawable.ic_menu_about
        };
        this.activeDialog = DialogHelper.showBottomSheetMenu(
                this,
                labels,
                icons,
                2,
                DialogHelper.isRtlLanguage(),
                new DialogHelper.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(int index) {
                        switch (index) {
                            case 0:
                                Menu.this.startActivity(new Intent(Menu.this, (Class<?>) LogActivity.class));
                                break;
                            case 1:
                                Menu.this.startActivity(new Intent(Menu.this, (Class<?>) SettingsActivity.class));
                                break;
                            case 2:
                                Menu.this.startActivity(new Intent(Menu.this, (Class<?>) NotificationSettingsActivity.class));
                                break;
                            case 3:
                                Menu.this.startActivity(new Intent(Menu.this, (Class<?>) HelpActivity.class));
                                break;
                            case 4:
                                Menu.this.startActivity(new Intent(Menu.this, (Class<?>) AboutActivity.class));
                                break;
                            default:
                                break;
                        }
                    }
                });
    }

    private void dismissActiveDialog() {
        if (this.activeDialog != null && this.activeDialog.isShowing()) {
            try {
                this.activeDialog.dismiss();
            } catch (Exception ignored) {
            }
        }
        this.activeDialog = null;
    }

    private static void closeCursor(Cursor cursor) {
        if (cursor != null && !cursor.isClosed()) {
            try {
                cursor.close();
            } catch (Exception ignored) {
            }
        }
    }

    private void initializeFacebookIconHandler() {
    }

    private void initializeTwitterIconHandler() {
    }

    private void initializeNativeShareIconHandler() {
        this.imgNativeShare = (ImageView) findViewById(R.id.imgNateShare);
        this.imgNativeShare.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Menu.10
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                try {
                    Intent sharingIntent = new Intent("android.intent.action.SEND");
                    sharingIntent.setType("text/plain");
                    String shareBody = Menu.this.getResources().getString(R.string.azkariNativeShareingBody);
                    sharingIntent.putExtra("android.intent.extra.SUBJECT", Menu.this.getResources().getString(R.string.appNamedata));
                    sharingIntent.putExtra("android.intent.extra.TEXT", shareBody);
                    Menu.this.startActivity(Intent.createChooser(sharingIntent, Menu.this.getResources().getString(R.string.azkariShareingVia)));
                    Menu.this.wasPosted = true;
                } catch (Exception e) {
                    Utils.getToast(Menu.this, Menu.this.getString(R.string.unable_to_open_link), R.drawable.failed, 0).show();
                }
            }
        });
    }

    private void refreshTasabeehAdapter() {
        Azkar_DB_Adapter.Init(this);
        Cursor newCursor = Azkar_DB_Adapter.selectAll_Tasabeeh_Categories();
        Cursor oldCursor = this.tasabeehCursor;
        this.tasabeehCursor = newCursor;
        if (this.gvTasabeh != null) {
            this.gvTasabeh.setAdapter((ListAdapter) new CategoryItem(this, this.tasabeehCursor, CategoryItem.type.TASABEEH));
        }
        if (oldCursor != newCursor) {
            closeCursor(oldCursor);
        }
    }

    private void refreshPrayersAdapter() {
        Azkar_DB_Adapter.Init(this);
        Cursor newCursor = Azkar_DB_Adapter.select_categories();
        Cursor oldCursor = this.azkarCursor;
        this.azkarCursor = newCursor;
        if (this.gvPrayers != null) {
            this.gvPrayers.setAdapter((ListAdapter) new CategoryItem(this, this.azkarCursor, CategoryItem.type.PRAYERS));
        }
        if (oldCursor != newCursor) {
            closeCursor(oldCursor);
        }
    }

    private void fillTasabeehGridView() {
        this.gvTasabeh = (GridView) findViewById(R.id.gvTasabeh);
        refreshTasabeehAdapter();
        this.gvTasabeh.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: com.dot.azkari.Menu.11
            @Override // android.widget.AdapterView.OnItemLongClickListener
            public boolean onItemLongClick(AdapterView<?> arg0, View view, int arg2, long arg3) {
                TextView txvItemText = (TextView) view.findViewById(R.id.tvTxt);
                if (!txvItemText.getTag().toString().equals("0")) {
                    Menu.this.selectedTasbeha = view;
                    Menu.this.showDeleteConfirmDialog(view);
                } else {
                    Utils.getToast(Menu.this, Menu.this.getString(R.string.failedToDeleteTasbeeha), R.drawable.failed, 0).show();
                }
                return true;
            }
        });
        this.gvTasabeh.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.dot.azkari.Menu.12
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View view, int arg2, long arg3) {
                Menu.this.startTasabeehActivity(view.getTag().toString());
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteTasbeeha(View view) {
        if (view == null || view.getTag() == null) {
            return;
        }
        String catId = view.getTag().toString();
        TextView txvItemText = (TextView) view.findViewById(R.id.tvTxt);
        if (txvItemText != null && txvItemText.getTag() != null && txvItemText.getTag().toString().equals("1")) {
            Azkar_DB_Adapter.open();
            Azkar_DB_Adapter.delete_Tasbeeh_Categories(Integer.parseInt(catId));
            Azkar_DB_Adapter.close();
            refreshTasabeehAdapter();
            Utils.getToast(this, getString(R.string.succesfullyDeleted), R.drawable.success, 0).show();
        }
    }

    private void fillPrayersGridView() {
        this.gvPrayers = (GridView) findViewById(R.id.gvPrayers);
        refreshPrayersAdapter();
        this.gvPrayers.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.dot.azkari.Menu.13
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View view, int arg2, long arg3) {
                if (view != null && view.getTag() != null) {
                    String catId = view.getTag().toString();
                    Menu.this.startPrayersActivity(catId);
                }
            }
        });
    }

    private void initializeConstants() {
        this.currentLocale = ApplicationConstants.CURRENT_LOCALE;
    }

    private View createTabIndicator(String label, int iconRes) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER);
        container.setMinimumHeight(DialogHelper.dp(this, 62));
        container.setPadding(
                DialogHelper.dp(this, 8),
                DialogHelper.dp(this, 8),
                DialogHelper.dp(this, 8),
                DialogHelper.dp(this, 10));

        ImageView icon = new ImageView(this);
        icon.setId(android.R.id.icon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                DialogHelper.dp(this, 24), DialogHelper.dp(this, 24));
        iconLp.bottomMargin = DialogHelper.dp(this, 4);
        icon.setLayoutParams(iconLp);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImageResource(iconRes);
        container.addView(icon);

        TextView title = new TextView(this);
        title.setId(android.R.id.title);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        title.setSingleLine(true);
        title.setAllCaps(false);
        title.setGravity(Gravity.CENTER);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP,
                ApplicationConstants.APPLICATION_LANGUAGE_ID == 1 ? 14f : 13f);
        if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
            Utils.setText(title, label);
        } else {
            title.setText(label);
        }
        container.addView(title);
        return container;
    }

    private void initializeTabHost() {
        this.host = (TabHost) findViewById(R.id.tab);
        TabHost.TabSpec prayersTab = this.host.newTabSpec("PrayerTab");
        TabHost.TabSpec tasabehTab = this.host.newTabSpec("TasabehTab");
        this.host.setup();
        prayersTab.setIndicator(createTabIndicator(getString(R.string.azkar), R.drawable.prayers));
        prayersTab.setContent(R.id.rl1);
        this.host.addTab(prayersTab);
        tasabehTab.setIndicator(createTabIndicator(getString(R.string.tasbeeh), R.drawable.tasabeeh));
        tasabehTab.setContent(R.id.rl);
        this.host.addTab(tasabehTab);
        TabWidget tb = this.host.getTabWidget();
        tb.setLayoutDirection(DialogHelper.isRtlLanguage()
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR);
        this.host.setCurrentTabByTag("PrayerTab");
        styleTabWidget();
        for (int i = 0; i < tb.getTabCount(); i++) {
            final int tabIndex = i;
            View tabView = tb.getChildTabViewAt(i);
            if (tabView != null) {
                tabView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (Menu.this.host == null || Menu.this.isTabAnimating) {
                            return;
                        }
                        int cur = Menu.this.host.getCurrentTab();
                        if (cur == tabIndex) {
                            return;
                        }
                        boolean isRtl = DialogHelper.isRtlLanguage();
                        boolean fromRight = isRtl ? (tabIndex < cur) : (tabIndex > cur);
                        Menu.this.switchTabWithSlide(tabIndex, fromRight);
                    }
                });
            }
        }
        this.host.setOnTabChangedListener(new TabHost.OnTabChangeListener() { // from class: com.dot.azkari.Menu.14
            @Override // android.widget.TabHost.OnTabChangeListener
            public void onTabChanged(String tabId) {
                Menu.this.styleTabWidget();
                if (tabId.equals("PrayerTab")) {
                    Menu.this.imgNativeShare.setVisibility(View.VISIBLE);
                    Menu.this.btnAdd.setVisibility(View.GONE);
                } else if (tabId.equals("TasabehTab")) {
                    Menu.this.imgNativeShare.setVisibility(View.GONE);
                    Menu.this.btnAdd.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void styleTabWidget() {
        if (this.host == null) {
            return;
        }
        TabWidget tb = this.host.getTabWidget();
        if (tb == null) {
            return;
        }
        tb.setBackgroundColor(getColor(R.color.azkari_surface_bar));
        tb.setLayoutDirection(DialogHelper.isRtlLanguage()
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR);
        int currentTab = this.host.getCurrentTab();
        int minH = DialogHelper.dp(this, 62);
        int activeBarH = DialogHelper.dp(this, 3);
        int inactiveBarH = DialogHelper.dp(this, 1);
        int activeTextColor = getColor(R.color.azkari_text_primary);
        int activeIndicatorColor = getColor(R.color.azkari_primary);
        int inactiveTextColor = getColor(R.color.azkari_text_secondary);
        int dividerColor = getColor(R.color.azkari_divider);

        for (int i = 0; i < tb.getTabCount(); i++) {
            View tabView = tb.getChildAt(i);
            if (tabView == null) {
                continue;
            }
            tabView.setMinimumHeight(minH);
            boolean isSelected = (i == currentTab);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.TRANSPARENT);
            GradientDrawable bar = new GradientDrawable();
            bar.setColor(isSelected ? activeIndicatorColor : dividerColor);
            LayerDrawable layers = new LayerDrawable(new Drawable[]{bg, bar});
            layers.setLayerGravity(1, Gravity.BOTTOM);
            layers.setLayerHeight(1, isSelected ? activeBarH : inactiveBarH);
            tabView.setBackground(layers);

            TextView title = (TextView) tabView.findViewById(android.R.id.title);
            if (title != null) {
                title.setTextColor(isSelected ? activeTextColor : inactiveTextColor);
                if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1
                        && ApplicationConstants.ARABIC_TYPE_FACE != null) {
                    title.setTypeface(
                            ApplicationConstants.ARABIC_TYPE_FACE,
                            isSelected ? Typeface.BOLD : Typeface.NORMAL);
                } else {
                    title.setTypeface(
                            Typeface.DEFAULT,
                            isSelected ? Typeface.BOLD : Typeface.NORMAL);
                }
            }
            ImageView icon = (ImageView) tabView.findViewById(android.R.id.icon);
            if (icon != null) {
                icon.setImageTintList(android.content.res.ColorStateList.valueOf(
                        isSelected ? activeIndicatorColor : inactiveTextColor));
                icon.setAlpha(isSelected ? 1.0f : 0.72f);
            }
        }
    }

    private void initializeTabSwipeNavigation() {
        if (this.gvPrayers != null) {
            this.gvPrayers.setOnTouchListener(createTabSwipeListener());
        }
        if (this.gvTasabeh != null) {
            this.gvTasabeh.setOnTouchListener(createTabSwipeListener());
        }
        if (this.host != null && this.host.getTabContentView() != null) {
            this.host.getTabContentView().setOnTouchListener(createTabSwipeListener());
        }
    }

    private boolean isTabAnimating = false;

    private View getTabPane(int tabIndex) {
        return findViewById(tabIndex == 0 ? R.id.rl1 : R.id.rl);
    }

    private View.OnTouchListener createTabSwipeListener() {
        final int touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        final float flingVelocityThreshold = DialogHelper.dp(this, 450);
        return new View.OnTouchListener() {
            private float downX;
            private float downY;
            private boolean swiping;
            private int activePointerId = MotionEvent.INVALID_POINTER_ID;
            private VelocityTracker velocityTracker;
            private int neighborTab = -1;
            private int containerWidth = 0;

            private void recycleVelocity() {
                if (this.velocityTracker != null) {
                    this.velocityTracker.recycle();
                    this.velocityTracker = null;
                }
            }

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (Menu.this.host == null || Menu.this.isTabAnimating) {
                    recycleVelocity();
                    return false;
                }
                int action = event.getActionMasked();
                switch (action) {
                    case MotionEvent.ACTION_DOWN:
                        Menu.this.cancelIdlePaneAnimators();
                        recycleVelocity();
                        this.velocityTracker = VelocityTracker.obtain();
                        this.velocityTracker.addMovement(event);
                        this.activePointerId = event.getPointerId(0);
                        this.downX = event.getRawX();
                        this.downY = event.getRawY();
                        this.swiping = false;
                        this.neighborTab = -1;
                        View content = Menu.this.host.getTabContentView();
                        this.containerWidth = content != null ? content.getWidth() : v.getWidth();
                        return false;
                    case MotionEvent.ACTION_POINTER_UP: {
                        int pointerIndex = event.getActionIndex();
                        int pointerId = event.getPointerId(pointerIndex);
                        if (pointerId == this.activePointerId) {
                            this.activePointerId = MotionEvent.INVALID_POINTER_ID;
                            if (this.swiping) {
                                resetDragVisuals(Menu.this.host.getCurrentTab(), this.neighborTab);
                            }
                            this.swiping = false;
                            this.neighborTab = -1;
                            recycleVelocity();
                        }
                        return false;
                    }
                    case MotionEvent.ACTION_MOVE: {
                        if (this.activePointerId == MotionEvent.INVALID_POINTER_ID) {
                            return false;
                        }
                        if (this.velocityTracker != null) {
                            this.velocityTracker.addMovement(event);
                        }
                        float dx = event.getRawX() - this.downX;
                        float dy = event.getRawY() - this.downY;
                        if (!this.swiping && Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy) * 1.25f) {
                            this.swiping = true;
                            v.cancelLongPress();
                        }
                        if (this.swiping && this.containerWidth > 0) {
                            int currentTab = Menu.this.host.getCurrentTab();
                            boolean isRtl = DialogHelper.isRtlLanguage();
                            int desiredNeighbor = -1;
                            if (isRtl) {
                                if (dx > 0 && currentTab == 0) desiredNeighbor = 1;
                                else if (dx < 0 && currentTab == 1) desiredNeighbor = 0;
                            } else {
                                if (dx < 0 && currentTab == 0) desiredNeighbor = 1;
                                else if (dx > 0 && currentTab == 1) desiredNeighbor = 0;
                            }
                            View curPane = Menu.this.getTabPane(currentTab);
                            if (desiredNeighbor != this.neighborTab) {
                                if (this.neighborTab != -1 && this.neighborTab != currentTab) {
                                    View oldNeighbor = Menu.this.getTabPane(this.neighborTab);
                                    if (oldNeighbor != null) {
                                        oldNeighbor.setTranslationX(0f);
                                        oldNeighbor.setVisibility(View.GONE);
                                    }
                                }
                                this.neighborTab = desiredNeighbor;
                            }
                            if (desiredNeighbor != -1) {
                                View nxtPane = Menu.this.getTabPane(desiredNeighbor);
                                if (curPane != null) {
                                    curPane.setTranslationX(dx);
                                }
                                if (nxtPane != null) {
                                    if (nxtPane.getVisibility() != View.VISIBLE) {
                                        nxtPane.setVisibility(View.VISIBLE);
                                    }
                                    float offset = dx > 0 ? dx - this.containerWidth : dx + this.containerWidth;
                                    nxtPane.setTranslationX(offset);
                                }
                            } else if (curPane != null) {
                                // Light rubber-band resistance at edges
                                curPane.setTranslationX(dx * 0.18f);
                            }
                            return true;
                        }
                        return false;
                    }
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL: {
                        if (this.activePointerId == MotionEvent.INVALID_POINTER_ID) {
                            this.swiping = false;
                            recycleVelocity();
                            return false;
                        }
                        float vx = 0f;
                        if (this.velocityTracker != null) {
                            this.velocityTracker.addMovement(event);
                            this.velocityTracker.computeCurrentVelocity(1000);
                            vx = this.velocityTracker.getXVelocity(this.activePointerId);
                        }
                        recycleVelocity();
                        this.activePointerId = MotionEvent.INVALID_POINTER_ID;
                        float dx = event.getRawX() - this.downX;
                        boolean wasSwiping = this.swiping;
                        int currentTab = Menu.this.host.getCurrentTab();
                        int target = this.neighborTab;
                        int width = this.containerWidth;
                        this.swiping = false;
                        this.neighborTab = -1;

                        if (wasSwiping) {
                            boolean commit = false;
                            if (action == MotionEvent.ACTION_UP && target != -1 && width > 0) {
                                float distThreshold = width * 0.22f;
                                boolean distMet = Math.abs(dx) >= distThreshold;
                                boolean velMet = (dx > 0 && vx >= flingVelocityThreshold) || (dx < 0 && vx <= -flingVelocityThreshold);
                                commit = distMet || velMet;
                            }
                            boolean isRtl = DialogHelper.isRtlLanguage();
                            boolean slidingRight = target != -1
                                    ? (isRtl ? (target > currentTab) : (target < currentTab))
                                    : (dx > 0);
                            if (commit) {
                                Menu.this.completeTabTransition(currentTab, target, slidingRight, width);
                            } else {
                                Menu.this.cancelTabTransition(currentTab, target, slidingRight, width);
                            }
                            MotionEvent cancelEvent = MotionEvent.obtain(event);
                            cancelEvent.setAction(MotionEvent.ACTION_CANCEL);
                            v.onTouchEvent(cancelEvent);
                            cancelEvent.recycle();
                            return true;
                        }
                        if (action == MotionEvent.ACTION_UP) {
                            v.performClick();
                        }
                        return false;
                    }
                    default:
                        return false;
                }
            }

            private void resetDragVisuals(int currentTab, int otherTab) {
                View cur = Menu.this.getTabPane(currentTab);
                if (cur != null) {
                    cur.setTranslationX(0f);
                }
                if (otherTab != -1 && otherTab != currentTab) {
                    View oth = Menu.this.getTabPane(otherTab);
                    if (oth != null) {
                        oth.setTranslationX(0f);
                        oth.setVisibility(View.GONE);
                    }
                }
            }
        };
    }

    private void cancelIdlePaneAnimators() {
        View p0 = getTabPane(0);
        View p1 = getTabPane(1);
        if (p0 != null) {
            p0.animate().setListener(null).cancel();
            p0.setTranslationX(0f);
        }
        if (p1 != null) {
            p1.animate().setListener(null).cancel();
            p1.setTranslationX(0f);
        }
        if (this.host != null) {
            int cur = this.host.getCurrentTab();
            if (p0 != null) {
                p0.setVisibility(cur == 0 ? View.VISIBLE : View.GONE);
            }
            if (p1 != null) {
                p1.setVisibility(cur == 1 ? View.VISIBLE : View.GONE);
            }
        }
    }

    private void completeTabTransition(final int fromTab, final int toTab, boolean slidingRight, int width) {
        final View outPane = getTabPane(fromTab);
        final View inPane = getTabPane(toTab);
        if (outPane == null || inPane == null || width <= 0) {
            if (this.host != null) {
                this.host.setCurrentTab(toTab);
            }
            this.isTabAnimating = false;
            return;
        }
        this.isTabAnimating = true;
        final float outTarget = slidingRight ? width : -width;
        inPane.setVisibility(View.VISIBLE);
        outPane.animate().setListener(null).cancel();
        inPane.animate().setListener(null).cancel();
        DecelerateInterpolator interp = new DecelerateInterpolator(1.5f);
        long dur = 200L;
        final boolean[] finished = new boolean[]{false};
        final Runnable finishTransition = new Runnable() {
            @Override
            public void run() {
                if (finished[0]) {
                    return;
                }
                finished[0] = true;
                inPane.animate().setListener(null);
                outPane.setTranslationX(0f);
                inPane.setTranslationX(0f);
                if (Menu.this.host != null) {
                    Menu.this.host.setCurrentTab(toTab);
                }
                outPane.setVisibility(View.GONE);
                inPane.setVisibility(View.VISIBLE);
                Menu.this.isTabAnimating = false;
            }
        };
        outPane.animate().translationX(outTarget).setDuration(dur).setInterpolator(interp).start();
        inPane.animate().translationX(0f).setDuration(dur).setInterpolator(interp)
                .setListener(new android.animation.AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(android.animation.Animator animation) {
                        finishTransition.run();
                    }

                    @Override
                    public void onAnimationCancel(android.animation.Animator animation) {
                        finishTransition.run();
                    }
                }).start();
    }

    private void cancelTabTransition(int currentTab, int otherTab, boolean wasSlidingRight, int width) {
        final View curPane = getTabPane(currentTab);
        final View othPane = (otherTab != -1 && otherTab != currentTab) ? getTabPane(otherTab) : null;
        if (curPane != null) {
            curPane.animate().setListener(null).cancel();
            curPane.animate().translationX(0f).setDuration(170L).setInterpolator(new DecelerateInterpolator(1.4f)).start();
        }
        if (othPane != null && width > 0) {
            othPane.animate().setListener(null).cancel();
            float resetTarget = wasSlidingRight ? -width : width;
            othPane.animate().translationX(resetTarget).setDuration(170L).setInterpolator(new DecelerateInterpolator(1.4f))
                    .setListener(new android.animation.AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(android.animation.Animator animation) {
                            othPane.animate().setListener(null);
                            othPane.setTranslationX(0f);
                            othPane.setVisibility(View.GONE);
                        }

                        @Override
                        public void onAnimationCancel(android.animation.Animator animation) {
                            othPane.animate().setListener(null);
                        }
                    }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchTabWithSlide(int targetTab, boolean fromRight) {
        if (this.host == null || this.isTabAnimating) {
            return;
        }
        int currentTab = this.host.getCurrentTab();
        if (currentTab == targetTab) {
            return;
        }
        View content = this.host.getTabContentView();
        int width = content != null ? content.getWidth() : 0;
        View inPane = getTabPane(targetTab);
        if (inPane != null && width > 0) {
            inPane.setTranslationX(fromRight ? width : -width);
            inPane.setVisibility(View.VISIBLE);
        }
        completeTabTransition(currentTab, targetTab, !fromRight, width);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startPrayersActivity(String categoryID) {
        Intent intent = new Intent(this, (Class<?>) Prayers.class);
        Bundle bundle = new Bundle();
        bundle.putString("CAT_ID", categoryID);
        intent.putExtras(bundle);
        startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTasabeehActivity(String TasbeehID) {
        Intent intent = new Intent(this, (Class<?>) TasabeehActivity.class);
        Bundle bundle = new Bundle();
        bundle.putString("Tasbeeh_Id", TasbeehID);
        intent.putExtras(bundle);
        startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAddTasbeehDialog() {
        dismissActiveDialog();
        LayoutInflater layoutInflater = LayoutInflater.from(this);
        final View layout = layoutInflater.inflate(R.layout.add_new_tasbeeh_dialog, (ViewGroup) null);
        boolean isRtl = DialogHelper.isRtlLanguage();
        layout.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);

        TextView txvTasbeeha = (TextView) layout.findViewById(R.id.tv_newTasbeeh);
        TextView tvMaxCharsHint = (TextView) layout.findViewById(R.id.tvMaxCharsHint);
        final TextView tvCharCount = (TextView) layout.findViewById(R.id.tvCharCount);
        final EditText edt = (EditText) layout.findViewById(R.id.EditText_newTasbeeh);
        final TextView txvRequiered = (TextView) layout.findViewById(R.id.txvRequiered);
        Button btnCancel = (Button) layout.findViewById(R.id.btnCancelTasbeeh);
        Button btnSave = (Button) layout.findViewById(R.id.btnSaveTasbeeh);

        if (txvTasbeeha != null) {
            txvTasbeeha.setText(getString(R.string.tasabeh_title_dialog));
        }
        if (tvMaxCharsHint != null) {
            tvMaxCharsHint.setText(getString(R.string.add_tasbeeh_max_chars));
        }
        if (tvCharCount != null) {
            tvCharCount.setTextDirection(View.TEXT_DIRECTION_LTR);
            tvCharCount.setText("0 / 50");
            tvCharCount.setTextColor(getColor(R.color.azkari_text_muted));
        }
        if (btnCancel != null) {
            btnCancel.setText(getString(R.string.cancel));
        }
        if (btnSave != null) {
            btnSave.setText(getString(R.string.add_tasbeeh_save));
        }

        edt.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        edt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int len = s != null ? s.length() : 0;
                if (tvCharCount != null) {
                    tvCharCount.setText(len + " / 50");
                    tvCharCount.setTextColor(Menu.this.getColor(
                            len >= 50 ? R.color.azkari_danger_text : R.color.azkari_text_muted));
                }
                if (len > 0 && txvRequiered != null && txvRequiered.getVisibility() == View.VISIBLE) {
                    txvRequiered.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        final Dialog dialog = DialogHelper.createDialog(this, layout, false);
        dialog.setCancelable(true);

        if (btnCancel != null) {
            btnCancel.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Menu.19
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    dialog.dismiss();
                    Menu.this.activeDialog = null;
                }
            });
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.Menu.18
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    String tasbehaTxt = edt.getText().toString().trim();
                    if (tasbehaTxt.isEmpty()) {
                        txvRequiered.setGravity(Gravity.START);
                        txvRequiered.setText(Menu.this.getString(R.string.requiered));
                        txvRequiered.setVisibility(View.VISIBLE);
                        return;
                    }
                    if (tasbehaTxt.length() > 50) {
                        txvRequiered.setGravity(Gravity.START);
                        txvRequiered.setText(Menu.this.getString(R.string.reachLimit));
                        txvRequiered.setVisibility(View.VISIBLE);
                        return;
                    }
                    Menu.this.insertTasbeha(tasbehaTxt);
                    dialog.dismiss();
                    Menu.this.activeDialog = null;
                    Utils.getToast(Menu.this, Menu.this.getString(R.string.succesfullyAdded), R.drawable.success, 0).show();
                }
            });
        }

        this.activeDialog = dialog;
        Utils.applyAppFont(layout);
        DialogHelper.showCentered(dialog, this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeleteConfirmDialog(final View tasbeehaView) {
        dismissActiveDialog();
        this.activeDialog = DialogHelper.showConfirmDialog(
                this,
                getString(R.string.help_menu_deleteTasbeeha),
                getString(R.string.confirmDeletion),
                getString(R.string.ok),
                getString(R.string.cancel),
                new Runnable() {
                    @Override
                    public void run() {
                        Menu.this.deleteTasbeeha(tasbeehaView);
                    }
                });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void insertTasbeha(String tasbehaTxt) {
        if (tasbehaTxt == null) {
            return;
        }
        String trimmed = tasbehaTxt.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        Azkar_DB_Adapter.open();
        Azkar_DB_Adapter.insert_Tasbeeh_Categories(trimmed, "0", "masbaha_user_defined", 0, 1);
        refreshTasabeehAdapter();
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.azkar_options_menu, menu);
        MenuItem helpItem = menu.findItem(R.id.mi_help);
        helpItem.setIntent(new Intent(this, (Class<?>) HelpActivity.class));
        MenuItem settingsItem = menu.findItem(R.id.mi_settings);
        settingsItem.setIntent(new Intent(this, (Class<?>) SettingsActivity.class));
        MenuItem notificationsSettingsItem = menu.findItem(R.id.notifications_settings);
        notificationsSettingsItem.setIntent(new Intent(this, (Class<?>) NotificationSettingsActivity.class));
        MenuItem scoresItem = menu.findItem(R.id.mi_scores);
        scoresItem.setIntent(new Intent(this, (Class<?>) LogActivity.class));
        MenuItem aboutItem = menu.findItem(R.id.mi_aboutUs);
        aboutItem.setIntent(new Intent(this, (Class<?>) AboutActivity.class));
        helpItem.setTitle(getString(R.string.help_Option_Item));
        settingsItem.setTitle(getString(R.string.settings_Option_Item));
        scoresItem.setTitle(getString(R.string.log_Option_Item));
        notificationsSettingsItem.setTitle(getString(R.string.notificationsSettings));
        aboutItem.setTitle(getResources().getString(R.string.about_Option_Item));
        return true;
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean onMenuOpened(int featureId, android.view.Menu menu) {
        menu.clear();
        getMenuInflater().inflate(R.menu.azkar_options_menu, menu);
        MenuItem helpItem = menu.findItem(R.id.mi_help);
        helpItem.setIntent(new Intent(this, (Class<?>) HelpActivity.class));
        MenuItem settingsItem = menu.findItem(R.id.mi_settings);
        settingsItem.setIntent(new Intent(this, (Class<?>) SettingsActivity.class));
        MenuItem notificationsSettingsItem = menu.findItem(R.id.notifications_settings);
        notificationsSettingsItem.setIntent(new Intent(this, (Class<?>) NotificationSettingsActivity.class));
        MenuItem scoresItem = menu.findItem(R.id.mi_scores);
        scoresItem.setIntent(new Intent(this, (Class<?>) LogActivity.class));
        MenuItem aboutItem = menu.findItem(R.id.mi_aboutUs);
        aboutItem.setIntent(new Intent(this, (Class<?>) AboutActivity.class));
        helpItem.setTitle(getString(R.string.help_Option_Item));
        settingsItem.setTitle(getString(R.string.settings_Option_Item));
        scoresItem.setTitle(getString(R.string.log_Option_Item));
        aboutItem.setTitle(getString(R.string.about_Option_Item));
        notificationsSettingsItem.setTitle(getString(R.string.notificationsSettings));
        return super.onMenuOpened(featureId, menu);
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        dismissActiveDialog();
        closeCursor(this.tasabeehCursor);
        this.tasabeehCursor = null;
        closeCursor(this.azkarCursor);
        this.azkarCursor = null;
        super.onDestroy();
    }

    @Override // android.app.Activity
    protected void onPause() {
        cancelIdlePaneAnimators();
        this.isTabAnimating = false;
        super.onPause();
    }

    @Override // android.app.Activity
    protected void onStop() {
        super.onStop();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        checkNotificationPrayer();
        if (this.currentLocale == null || ApplicationConstants.CURRENT_LOCALE == null) {
            return;
        }
        if (!this.currentLocale.equals(ApplicationConstants.CURRENT_LOCALE) || ApplicationConstants.REFILL_GRIDS) {
            ApplicationConstants.REFILL_GRIDS = false;
            refreshTasabeehAdapter();
            refreshPrayersAdapter();
            TabWidget tb = this.host.getTabWidget();
            TextView txt1 = (TextView) tb.getChildAt(0).findViewById(android.R.id.title);
            TextView txt2 = (TextView) tb.getChildAt(1).findViewById(android.R.id.title);
            txt2.setTypeface(null);
            txt1.setTypeface(null);
            Utils.setText(txt1, getString(R.string.azkar));
            Utils.setText(txt2, getString(R.string.tasbeeh));
            styleTabWidget();
            ImageButton rtf = (ImageButton) findViewById(R.id.imgRTf1);
            if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
                rtf.setBackgroundResource(R.drawable.rtf_selector);
            } else {
                rtf.setBackgroundResource(R.drawable.rtf_selector_english);
            }
            ImageButton rtf2 = (ImageButton) findViewById(R.id.imgRTf2);
            if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
                rtf2.setBackgroundResource(R.drawable.rtf_selector);
            } else {
                rtf2.setBackgroundResource(R.drawable.rtf_selector_english);
            }
            this.currentLocale = ApplicationConstants.CURRENT_LOCALE;
            applyLayoutDirection();
        }
    }

    private void applyLayoutDirection() {
        int dir = DialogHelper.isRtlLanguage()
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR;
        getWindow().getDecorView().setLayoutDirection(dir);
        if (this.gvPrayers != null) {
            this.gvPrayers.setLayoutDirection(dir);
        }
        if (this.gvTasabeh != null) {
            this.gvTasabeh.setLayoutDirection(dir);
        }
    }
}
