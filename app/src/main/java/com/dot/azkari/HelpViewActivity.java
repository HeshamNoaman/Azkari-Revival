package com.dot.azkari;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.dot.constants.ApplicationConstants;

public class HelpViewActivity extends Activity {
    public static final String EXTRA_HELP_TOPIC = "EXTRA_HELP_TOPIC";
    private String helpTopic;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utils.ensureLocaleAndFont(this);
        setContentView(R.layout.help_view);
        Intent intent = getIntent();
        if (intent != null) {
            String extraTopic = intent.getStringExtra(EXTRA_HELP_TOPIC);
            if (extraTopic != null && !extraTopic.trim().isEmpty()) {
                this.helpTopic = extraTopic;
            }
        }
        if (savedInstanceState != null && (this.helpTopic == null || this.helpTopic.trim().isEmpty())) {
            this.helpTopic = savedInstanceState.getString(EXTRA_HELP_TOPIC);
        }
        boolean isRtl = DialogHelper.isRtlLanguage();
        View root = findViewById(R.id.helpViewRoot);
        if (root != null) {
            root.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        }
        initializeHeader();
        initializeHelpText();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (this.helpTopic != null) {
            outState.putString(EXTRA_HELP_TOPIC, this.helpTopic);
        }
    }

    private void initializeHeader() {
        TextView txv = (TextView) findViewById(R.id.txv_helpViewHeader);
        txv.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        if (this.helpTopic != null) {
            Utils.setText(txv, this.helpTopic);
        }
    }

    private void initializeHelpText() {
        TextView txv = (TextView) findViewById(R.id.txv_helpViewText);
        ImageView img1 = (ImageView) findViewById(R.id.imv_helpViewSnap1);
        ImageView img2 = (ImageView) findViewById(R.id.imv_helpViewSnap2);
        boolean isRtl = DialogHelper.isRtlLanguage();
        txv.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        txv.setTextDirection(isRtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
        txv.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START);
        txv.setGravity(Gravity.START);
        if (this.helpTopic == null) {
            img1.setVisibility(View.GONE);
            img2.setVisibility(View.GONE);
            return;
        }
        boolean isArabic = ApplicationConstants.APPLICATION_LANGUAGE_ID == 1;
        img1.setVisibility(View.VISIBLE);
        img2.setVisibility(View.VISIBLE);
        if (this.helpTopic.equals(getString(R.string.help_menu_item_main))) {
            Utils.setText(txv, getString(R.string.help_main));
            img1.setImageResource(isArabic ? R.drawable.main_screen_1_arabic : R.drawable.main_screen_1_english);
            img2.setImageResource(isArabic ? R.drawable.main_screen_2_arabic : R.drawable.main_screen_2_english);
        } else if (this.helpTopic.equals(getString(R.string.help_menu_item_widget))) {
            Utils.setText(txv, getString(R.string.help_widget));
            img1.setImageResource(isArabic ? R.drawable.widget_1_arabic : R.drawable.widget_1_english);
            img2.setVisibility(View.GONE);
        } else if (this.helpTopic.equals(getString(R.string.help_menu_item_tsbeeh))) {
            Utils.setText(txv, getString(R.string.help_tsbeeh));
            img1.setImageResource(isArabic ? R.drawable.tsbeha_1_arabic : R.drawable.tsbeha_1_english);
            img2.setImageResource(isArabic ? R.drawable.tsbeha_2_arabic : R.drawable.tsbeha_2_english);
        } else if (this.helpTopic.equals(getString(R.string.help_menu_item_azkar))) {
            Utils.setText(txv, getString(R.string.help_azkar));
            img1.setImageResource(isArabic ? R.drawable.aladkar_1_arabic : R.drawable.aladkar_1_english);
            img2.setImageResource(isArabic ? R.drawable.aladkar_2_arabic : R.drawable.aladkar_2_english);
        } else if (this.helpTopic.equals(getString(R.string.help_menu_ramadan))) {
            Utils.setText(txv, getString(R.string.help_ramadan));
            img1.setImageResource(isArabic ? R.drawable.ramadan_1_arabic : R.drawable.ramadan_1_english);
            img2.setImageResource(isArabic ? R.drawable.ramadan_2_arabic : R.drawable.ramadan_2_english);
        } else if (this.helpTopic.equals(getString(R.string.help_menu_item_setting))) {
            Utils.setText(txv, getString(R.string.help_setting));
            img1.setImageResource(isArabic ? R.drawable.setting_1_arabic : R.drawable.setting_1_english);
            img2.setVisibility(View.GONE);
        } else if (this.helpTopic.equals(getString(R.string.help_menu_addTasbeeha))) {
            Utils.setText(txv, getString(R.string.help_addTasbeeha));
            img1.setImageResource(isArabic ? R.drawable.add_tsbeha_1_arabic : R.drawable.add_tsbeha_1_english);
            img2.setVisibility(View.GONE);
        } else if (this.helpTopic.equals(getString(R.string.help_menu_deleteTasbeeha))) {
            Utils.setText(txv, getString(R.string.help_deleteTasbeeha));
            img1.setImageResource(isArabic ? R.drawable.hzf_tsbeha_1_arabic : R.drawable.hzf_tsbeha_1_english);
            img2.setVisibility(View.GONE);
        } else if (this.helpTopic.equals(getString(R.string.help_menu_log))) {
            Utils.setText(txv, getString(R.string.help_log));
            img1.setImageResource(isArabic ? R.drawable.log_1_arabic : R.drawable.log_1_english);
            img2.setImageResource(isArabic ? R.drawable.log_2_arabic : R.drawable.log_2_english);
        } else if (this.helpTopic.equals(getString(R.string.notificationsSettings))) {
            Utils.setText(txv, getString(R.string.help_notifications));
            img1.setImageResource(isArabic ? R.drawable.tnbehat_1_arabic : R.drawable.tnbehat_1_english);
            img2.setImageResource(isArabic ? R.drawable.tnbehat_2_arabic : R.drawable.tnbehat_2_english);
        } else {
            img1.setVisibility(View.GONE);
            img2.setVisibility(View.GONE);
        }
    }
}
