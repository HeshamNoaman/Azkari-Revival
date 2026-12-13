package com.dot.azkari;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import com.dot.constants.ApplicationConstants;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Shared modern dark-navy & gold dialog builder for Azkari (API 26-36, zero external UI deps).
 */
public final class DialogHelper {

    public interface OnItemSelectedListener {
        void onItemSelected(int index);
    }

    private DialogHelper() {
    }

    public static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }

    public static boolean isRtlLanguage() {
        return ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION != ApplicationConstants.Direction.LTR;
    }

    public static Dialog createDialog(Context ctx, View contentView, boolean cancelableOutside) {
        Dialog dialog = new Dialog(ctx, R.style.AzkariDialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(contentView);
        dialog.setCanceledOnTouchOutside(cancelableOutside);
        return dialog;
    }

    public static void showCentered(Dialog dialog, Context ctx) {
        if (ctx instanceof Activity) {
            Activity act = (Activity) ctx;
            if (act.isFinishing() || act.isDestroyed()) {
                return;
            }
        }
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            int maxW = dp(ctx, 420);
            int targetW = Math.min((int) (dm.widthPixels * 0.90f), maxW);
            window.setLayout(targetW, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }
    }

    public static LinearLayout createCardRoot(Context ctx) {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundResource(R.drawable.bg_dialog_card);
        int pad = dp(ctx, 20);
        root.setPadding(pad, pad, pad, pad);
        root.setLayoutDirection(isRtlLanguage() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        return root;
    }

    public static TextView createTitleView(Context ctx, String title) {
        TextView tv = new TextView(ctx);
        tv.setText(title);
        tv.setTextColor(ctx.getColor(R.color.azkari_gold));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(0, 0, 0, dp(ctx, 12));
        return tv;
    }

    public static View createGoldDivider(Context ctx) {
        View divider = new View(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1));
        lp.bottomMargin = dp(ctx, 14);
        divider.setLayoutParams(lp);
        divider.setBackgroundResource(R.drawable.divider_gold_subtle);
        return divider;
    }

    public static Button createPrimaryButton(Context ctx, String label) {
        Button btn = new Button(ctx);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setBackgroundResource(R.drawable.bg_btn_primary);
        btn.setTextColor(ctx.getColor(R.color.azkari_text_on_gold));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setMinimumHeight(dp(ctx, 44));
        btn.setMinHeight(dp(ctx, 44));
        btn.setPadding(dp(ctx, 20), dp(ctx, 10), dp(ctx, 20), dp(ctx, 10));
        return btn;
    }

    public static Button createSecondaryButton(Context ctx, String label) {
        Button btn = new Button(ctx);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setBackgroundResource(R.drawable.bg_btn_secondary);
        btn.setTextColor(ctx.getColor(R.color.azkari_text_body));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setMinimumHeight(dp(ctx, 44));
        btn.setMinHeight(dp(ctx, 44));
        btn.setPadding(dp(ctx, 20), dp(ctx, 10), dp(ctx, 20), dp(ctx, 10));
        return btn;
    }

    public static Dialog showInfoDialog(
            Context ctx,
            String title,
            String message,
            String positiveLabel,
            final Runnable onPositive) {
        LinearLayout root = createCardRoot(ctx);
        if (title != null && !title.trim().isEmpty()) {
            root.addView(createTitleView(ctx, title));
            root.addView(createGoldDivider(ctx));
        }

        ScrollView scroll = new ScrollView(ctx);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.bottomMargin = dp(ctx, 18);
        scroll.setLayoutParams(scrollLp);

        TextView body = new TextView(ctx);
        body.setText(message);
        body.setTextColor(ctx.getColor(R.color.azkari_text_body));
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        body.setLineSpacing(0f, 1.38f);
        body.setGravity(isRtlLanguage() ? Gravity.RIGHT : Gravity.LEFT);
        scroll.addView(body);
        root.addView(scroll);

        Button btnOk = createPrimaryButton(ctx, positiveLabel);
        btnOk.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(btnOk);

        final Dialog dialog = createDialog(ctx, root, true);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                if (onPositive != null) {
                    onPositive.run();
                }
            }
        });
        showCentered(dialog, ctx);
        return dialog;
    }

    public static Dialog showConfirmDialog(
            Context ctx,
            String title,
            String message,
            String positiveLabel,
            String negativeLabel,
            final Runnable onPositive) {
        LinearLayout root = createCardRoot(ctx);
        if (title != null && !title.trim().isEmpty()) {
            root.addView(createTitleView(ctx, title));
            root.addView(createGoldDivider(ctx));
        }

        TextView body = new TextView(ctx);
        body.setText(message);
        body.setTextColor(ctx.getColor(R.color.azkari_text_body));
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        body.setLineSpacing(0f, 1.35f);
        body.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyLp.bottomMargin = dp(ctx, 20);
        body.setLayoutParams(bodyLp);
        root.addView(body);

        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button btnCancel = createSecondaryButton(ctx, negativeLabel);
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cancelLp.setMarginEnd(dp(ctx, 8));
        btnCancel.setLayoutParams(cancelLp);

        Button btnOk = createPrimaryButton(ctx, positiveLabel);
        LinearLayout.LayoutParams okLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        okLp.setMarginStart(dp(ctx, 8));
        btnOk.setLayoutParams(okLp);

        actions.addView(btnCancel);
        actions.addView(btnOk);
        root.addView(actions);

        final Dialog dialog = createDialog(ctx, root, true);
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                if (onPositive != null) {
                    onPositive.run();
                }
            }
        });
        showCentered(dialog, ctx);
        return dialog;
    }

    public static Dialog showDangerConfirmDialog(
            Context ctx,
            String title,
            String message,
            String dangerLabel,
            String cancelLabel,
            final Runnable onConfirm) {
        LinearLayout root = createCardRoot(ctx);
        if (title != null && !title.trim().isEmpty()) {
            root.addView(createTitleView(ctx, title));
            root.addView(createGoldDivider(ctx));
        }

        TextView body = new TextView(ctx);
        body.setText(message);
        body.setTextColor(ctx.getColor(R.color.azkari_text_body));
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        body.setLineSpacing(0f, 1.35f);
        body.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyLp.bottomMargin = dp(ctx, 20);
        body.setLayoutParams(bodyLp);
        root.addView(body);

        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button btnCancel = createSecondaryButton(ctx, cancelLabel);
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cancelLp.setMarginEnd(dp(ctx, 6));
        btnCancel.setLayoutParams(cancelLp);

        Button btnDanger = new Button(ctx);
        btnDanger.setText(dangerLabel);
        btnDanger.setAllCaps(false);
        btnDanger.setBackgroundResource(R.drawable.bg_btn_danger);
        btnDanger.setTextColor(ctx.getColor(R.color.azkari_text_primary));
        btnDanger.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        btnDanger.setTypeface(Typeface.DEFAULT_BOLD);
        btnDanger.setMinimumHeight(dp(ctx, 44));
        btnDanger.setMinHeight(dp(ctx, 44));
        btnDanger.setPadding(dp(ctx, 18), dp(ctx, 10), dp(ctx, 18), dp(ctx, 10));
        LinearLayout.LayoutParams dangerLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dangerLp.setMarginStart(dp(ctx, 6));
        btnDanger.setLayoutParams(dangerLp);

        actions.addView(btnCancel);
        actions.addView(btnDanger);
        root.addView(actions);

        final Dialog dialog = createDialog(ctx, root, true);
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        btnDanger.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                if (onConfirm != null) {
                    onConfirm.run();
                }
            }
        });
        showCentered(dialog, ctx);
        return dialog;
    }

    public static Dialog showSingleChoiceDialog(
            Context ctx,
            String title,
            String[] items,
            int selectedIndex,
            boolean isRtl,
            Typeface[] itemTypefaces,
            final OnItemSelectedListener listener) {
        LinearLayout root = createCardRoot(ctx);
        root.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);

        if (title != null && !title.trim().isEmpty()) {
            root.addView(createTitleView(ctx, title));
            root.addView(createGoldDivider(ctx));
        }

        ScrollView scroll = new ScrollView(ctx);
        LinearLayout listContainer = new LinearLayout(ctx);
        listContainer.setOrientation(LinearLayout.VERTICAL);

        final Dialog dialog = createDialog(ctx, root, true);
        ColorStateList radioTint = new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{-android.R.attr.state_checked}
                },
                new int[]{
                        ctx.getColor(R.color.azkari_gold),
                        ctx.getColor(R.color.azkari_text_secondary)
                }
        );

        for (int i = 0; i < items.length; i++) {
            final int index = i;
            boolean isSelected = (i == selectedIndex);

            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(ctx, 50));
            row.setPadding(dp(ctx, 14), dp(ctx, 10), dp(ctx, 14), dp(ctx, 10));
            row.setBackgroundResource(isSelected ? R.drawable.bg_pill_selector : R.drawable.bg_btn_secondary);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = dp(ctx, 8);
            row.setLayoutParams(rowLp);

            RadioButton rb = new RadioButton(ctx);
            rb.setChecked(isSelected);
            rb.setClickable(false);
            rb.setFocusable(false);
            rb.setButtonTintList(radioTint);
            LinearLayout.LayoutParams rbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rbLp.setMarginEnd(dp(ctx, 10));
            rb.setLayoutParams(rbLp);

            TextView tv = new TextView(ctx);
            tv.setText(items[i]);
            tv.setTextColor(isSelected
                    ? ctx.getColor(R.color.azkari_gold)
                    : ctx.getColor(R.color.azkari_text_primary));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            if (isSelected) {
                tv.setTypeface(Typeface.DEFAULT_BOLD);
            }
            if (itemTypefaces != null && i < itemTypefaces.length && itemTypefaces[i] != null) {
                tv.setTypeface(itemTypefaces[i]);
            }
            tv.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            tv.setGravity(isRtl ? Gravity.RIGHT : Gravity.LEFT);

            row.addView(rb);
            row.addView(tv);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    if (listener != null) {
                        listener.onItemSelected(index);
                    }
                }
            });
            listContainer.addView(row);
        }

        scroll.addView(listContainer);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.bottomMargin = dp(ctx, 10);
        scroll.setLayoutParams(scrollLp);
        root.addView(scroll);

        Button btnCancel = createSecondaryButton(ctx, ctx.getString(R.string.cancel));
        btnCancel.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        root.addView(btnCancel);

        showCentered(dialog, ctx);
        return dialog;
    }

    public static Dialog showActionMenuDialog(
            Context ctx,
            String title,
            String[] labels,
            int[] iconResIds,
            boolean isRtl,
            final OnItemSelectedListener listener) {
        LinearLayout root = createCardRoot(ctx);
        root.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);

        if (title != null && !title.trim().isEmpty()) {
            root.addView(createTitleView(ctx, title));
            root.addView(createGoldDivider(ctx));
        }

        final Dialog dialog = createDialog(ctx, root, true);
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(ctx, 50));
            row.setPadding(dp(ctx, 14), dp(ctx, 10), dp(ctx, 14), dp(ctx, 10));
            row.setBackgroundResource(R.drawable.bg_btn_secondary);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = dp(ctx, 8);
            row.setLayoutParams(rowLp);

            if (iconResIds != null && i < iconResIds.length && iconResIds[i] != 0) {
                ImageView iv = new ImageView(ctx);
                iv.setImageResource(iconResIds[i]);
                iv.setColorFilter(ctx.getColor(R.color.azkari_gold));
                LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(ctx, 22), dp(ctx, 22));
                ivLp.setMarginEnd(dp(ctx, 14));
                iv.setLayoutParams(ivLp);
                row.addView(iv);
            }

            TextView tv = new TextView(ctx);
            tv.setText(labels[i]);
            tv.setTextColor(ctx.getColor(R.color.azkari_text_primary));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setGravity(isRtl ? Gravity.RIGHT : Gravity.LEFT);
            tv.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(tv);

            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    if (listener != null) {
                        listener.onItemSelected(index);
                    }
                }
            });
            root.addView(row);
        }

        showCentered(dialog, ctx);
        return dialog;
    }
}
