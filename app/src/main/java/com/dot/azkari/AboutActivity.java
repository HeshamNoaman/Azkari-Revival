package com.dot.azkari;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class AboutActivity extends Activity {
    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utils.ensureLocaleAndFont(this);
        setContentView(R.layout.about_us);

        boolean isRtl = DialogHelper.isRtlLanguage();
        View root = findViewById(R.id.aboutRoot);
        if (root != null) {
            root.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        }

        int linkColor = getColor(R.color.azkari_link);

        TextView txvHeader = (TextView) findViewById(R.id.txv_aboutUs_header);
        txvHeader.setText(getString(R.string.about_Option_Item));
        txvHeader.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);

        TextView tvAppName = (TextView) findViewById(R.id.tvAboutAppName);
        if (tvAppName != null) {
            tvAppName.setText(getString(R.string.appNamedata));
        }

        TextView txvBody = (TextView) findViewById(R.id.txv_aboutUs_body);
        txvBody.setText(getString(R.string.about_us_body));

        TextView tvVersion = (TextView) findViewById(R.id.tvAboutVersion);
        if (tvVersion != null) {
            tvVersion.setText(getString(R.string.app_version));
            GradientDrawable versionBg = new GradientDrawable();
            versionBg.setShape(GradientDrawable.RECTANGLE);
            versionBg.setCornerRadius(DialogHelper.dp(this, 999));
            versionBg.setColor(getColor(R.color.azkari_primary_container));
            tvVersion.setBackground(versionBg);
        }

        TextView txvLink = (TextView) findViewById(R.id.txv_aboutUs_Link);
        txvLink.setLinkTextColor(linkColor);
        txvLink.setText(getString(R.string.about_site_url));

        TextView tvConnectHeader = (TextView) findViewById(R.id.tvConnectHeader);
        if (tvConnectHeader != null) {
            tvConnectHeader.setText(getString(R.string.about_connect_header));
            tvConnectHeader.setGravity(Gravity.START);
            tvConnectHeader.setLetterSpacing(isRtl ? 0f : 0.06f);
        }

        int rowTextGravity = Gravity.START;
        configureConnectRowText(R.id.tvYouTubeTitle, R.id.tvYouTubeSubtitle,
                getString(R.string.about_watch_youtube), rowTextGravity);
        configureConnectRowText(R.id.tvWebsiteTitle, R.id.tvWebsiteSubtitle,
                getString(R.string.about_official_site), rowTextGravity);
        configureConnectRowText(R.id.tvGitHubTitle, R.id.tvGitHubSubtitle,
                getString(R.string.about_github_repo), rowTextGravity);

        View rowYouTube = findViewById(R.id.rowYouTube);
        if (rowYouTube != null) {
            rowYouTube.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AboutActivity.this.openWebURL(getString(R.string.about_youtube_url));
                }
            });
        }

        View rowWebsite = findViewById(R.id.rowWebsite);
        if (rowWebsite != null) {
            rowWebsite.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AboutActivity.this.openWebURL(getString(R.string.about_site_url));
                }
            });
        }

        View rowGitHub = findViewById(R.id.rowGitHub);
        if (rowGitHub != null) {
            rowGitHub.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    AboutActivity.this.openWebURL(getString(R.string.about_github_url));
                }
            });
        }

        TextView txvDeveloper = (TextView) findViewById(R.id.txv_about_developer);
        txvDeveloper.setText(getString(R.string.about_developer));

        TextView txvDeveloperLink = (TextView) findViewById(R.id.txv_developer_Link);
        txvDeveloperLink.setLinkTextColor(linkColor);
        txvDeveloperLink.setText(getString(R.string.about_developer_Link));

        TextView txvCopy = (TextView) findViewById(R.id.txvRights);
        txvCopy.setText(getString(R.string.copy_rights));
        Utils.applyAppFont(root != null ? root : findViewById(android.R.id.content));
    }

    private void configureConnectRowText(int titleId, int subtitleId, String title, int gravity) {
        TextView tvTitle = (TextView) findViewById(titleId);
        if (tvTitle != null) {
            tvTitle.setText(title);
            tvTitle.setGravity(gravity);
        }
        TextView tvSub = (TextView) findViewById(subtitleId);
        if (tvSub != null) {
            tvSub.setGravity(gravity);
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        Utils.setLocale(getBaseContext());
        super.onResume();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openWebURL(String inURL) {
        try {
            Intent browse = new Intent(Intent.ACTION_VIEW, Uri.parse(inURL));
            startActivity(browse);
        } catch (Exception ignored) {
            Utils.getToast(this, getString(R.string.unable_to_open_link), R.drawable.failed, 0).show();
        }
    }
}
