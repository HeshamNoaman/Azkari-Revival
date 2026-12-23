package com.dot.azkari;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.DisplayMetrics;
import android.util.TypedValue;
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
import com.dot.constants.ApplicationConstants;

/**
 * Restrained Material 3 Oceanic Blue dialog & modal bottom-sheet helper for Azkari (API 26-36).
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
            int maxW = dp(ctx, 400);
            int targetW = Math.min((int) (dm.widthPixels * 0.88f), maxW);
            window.setLayout(targetW, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }
    }

    public static LinearLayout createCardRoot(Context ctx) {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundResource(R.drawable.bg_dialog_card);
        int pad = dp(ctx, 24);
        root.setPadding(pad, pad, pad, dp(ctx, 18));
        root.setLayoutDirection(isRtlLanguage() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        return root;
    }

    public static TextView createTitleView(Context ctx, String title) {
        TextView tv = new TextView(ctx);
        tv.setText(title);
        tv.setTextColor(ctx.getColor(R.color.azkari_text_primary));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setIncludeFontPadding(true);
        tv.setGravity(Gravity.START);
        tv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        tv.setPadding(0, 0, 0, dp(ctx, 12));
        return tv;
    }

    public static View createGoldDivider(Context ctx) {
        View divider = new View(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1));
        lp.bottomMargin = dp(ctx, 12);
        divider.setLayoutParams(lp);
        divider.setBackgroundColor(ctx.getColor(R.color.azkari_divider));
        return divider;
    }

    public static Button createPrimaryButton(Context ctx, String label) {
        Button btn = new Button(ctx);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setStateListAnimator(null);
        btn.setBackgroundResource(R.drawable.bg_btn_primary);
        btn.setTextColor(ctx.getColor(R.color.azkari_text_primary));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setMinimumHeight(dp(ctx, 48));
        btn.setMinHeight(dp(ctx, 48));
        btn.setMinimumWidth(0);
        btn.setMinWidth(0);
        btn.setPadding(dp(ctx, 20), dp(ctx, 8), dp(ctx, 20), dp(ctx, 8));
        return btn;
    }

    public static Button createSecondaryButton(Context ctx, String label) {
        Button btn = new Button(ctx);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setStateListAnimator(null);
        btn.setBackgroundResource(R.drawable.bg_btn_secondary);
        btn.setTextColor(ctx.getColor(R.color.azkari_on_primary_container));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setMinimumHeight(dp(ctx, 48));
        btn.setMinHeight(dp(ctx, 48));
        btn.setMinimumWidth(0);
        btn.setMinWidth(0);
        btn.setPadding(dp(ctx, 18), dp(ctx, 8), dp(ctx, 18), dp(ctx, 8));
        return btn;
    }

    public static Button createTextButton(Context ctx, String label) {
        Button btn = new Button(ctx);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setStateListAnimator(null);
        btn.setBackgroundResource(R.drawable.bg_btn_text);
        btn.setTextColor(ctx.getColor(R.color.azkari_primary));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setMinimumHeight(dp(ctx, 48));
        btn.setMinHeight(dp(ctx, 48));
        btn.setMinimumWidth(0);
        btn.setMinWidth(0);
        btn.setPadding(dp(ctx, 14), dp(ctx, 8), dp(ctx, 14), dp(ctx, 8));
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
        }

        ScrollView scroll = new ScrollView(ctx);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        scrollLp.bottomMargin = dp(ctx, 18);
        scroll.setLayoutParams(scrollLp);

        TextView body = new TextView(ctx);
        body.setText(message);
        body.setTextColor(ctx.getColor(R.color.azkari_text_body));
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        body.setLineSpacing(0f, 1.42f);
        body.setGravity(Gravity.START);
        body.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        scroll.addView(body);
        root.addView(scroll);

        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        actions.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button btnOk = createTextButton(ctx, positiveLabel);
        actions.addView(btnOk);
        root.addView(actions);
        Utils.applyAppFont(root);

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
        }

        ScrollView scroll = new ScrollView(ctx);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        scrollLp.bottomMargin = dp(ctx, 20);
        scroll.setLayoutParams(scrollLp);

        TextView body = new TextView(ctx);
        body.setText(message);
        body.setTextColor(ctx.getColor(R.color.azkari_text_body));
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        body.setLineSpacing(0f, 1.4f);
        body.setGravity(Gravity.START);
        body.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        scroll.addView(body);
        root.addView(scroll);

        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        actions.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button btnCancel = createTextButton(ctx, negativeLabel);
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelLp.setMarginEnd(dp(ctx, 8));
        btnCancel.setLayoutParams(cancelLp);

        Button btnOk = createPrimaryButton(ctx, positiveLabel);

        actions.addView(btnCancel);
        actions.addView(btnOk);
        root.addView(actions);
        Utils.applyAppFont(root);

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
        }

        ScrollView scroll = new ScrollView(ctx);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        scrollLp.bottomMargin = dp(ctx, 20);
        scroll.setLayoutParams(scrollLp);

        TextView body = new TextView(ctx);
        body.setText(message);
        body.setTextColor(ctx.getColor(R.color.azkari_text_body));
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        body.setLineSpacing(0f, 1.4f);
        body.setGravity(Gravity.START);
        body.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        scroll.addView(body);
        root.addView(scroll);

        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        actions.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button btnCancel = createTextButton(ctx, cancelLabel);
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelLp.setMarginEnd(dp(ctx, 8));
        btnCancel.setLayoutParams(cancelLp);

        Button btnDanger = new Button(ctx);
        btnDanger.setText(dangerLabel);
        btnDanger.setAllCaps(false);
        btnDanger.setStateListAnimator(null);
        btnDanger.setBackgroundResource(R.drawable.bg_btn_danger);
        btnDanger.setTextColor(ctx.getColor(R.color.azkari_text_primary));
        btnDanger.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        btnDanger.setTypeface(Typeface.DEFAULT_BOLD);
        btnDanger.setMinimumHeight(dp(ctx, 48));
        btnDanger.setMinHeight(dp(ctx, 48));
        btnDanger.setMinimumWidth(0);
        btnDanger.setMinWidth(0);
        btnDanger.setPadding(dp(ctx, 20), dp(ctx, 8), dp(ctx, 20), dp(ctx, 8));

        actions.addView(btnCancel);
        actions.addView(btnDanger);
        root.addView(actions);
        Utils.applyAppFont(root);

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
                        ctx.getColor(R.color.azkari_primary),
                        ctx.getColor(R.color.azkari_text_secondary)
                }
        );

        for (int i = 0; i < items.length; i++) {
            final int index = i;
            boolean isSelected = (i == selectedIndex);

            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(ctx, 48));
            row.setPadding(dp(ctx, 12), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8));

            GradientDrawable rowBg = new GradientDrawable();
            rowBg.setShape(GradientDrawable.RECTANGLE);
            rowBg.setCornerRadius(dp(ctx, 12));
            rowBg.setColor(isSelected ? ctx.getColor(R.color.azkari_primary_container) : Color.TRANSPARENT);
            row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x26FFFFFF), rowBg, null));

            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = dp(ctx, 4);
            row.setSelected(isSelected);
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
                    ? ctx.getColor(R.color.azkari_text_primary)
                    : ctx.getColor(R.color.azkari_text_body));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            if (isSelected) {
                tv.setTypeface(Typeface.DEFAULT_BOLD);
            }
            if (itemTypefaces != null && i < itemTypefaces.length && itemTypefaces[i] != null) {
                tv.setTypeface(itemTypefaces[i]);
                tv.setTag(Utils.TAG_SKIP_APP_FONT);
            }
            tv.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            tv.setGravity(Gravity.START);
            tv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);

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
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollLp.bottomMargin = dp(ctx, 8);
        scroll.setLayoutParams(scrollLp);
        root.addView(scroll);

        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        actions.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        Button btnCancel = createTextButton(ctx, ctx.getString(R.string.cancel));
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        actions.addView(btnCancel);
        root.addView(actions);
        Utils.applyAppFont(root);

        showCentered(dialog, ctx);
        return dialog;
    }

    /**
     * Native Material 3 Modal Bottom Sheet anchored cleanly to Gravity.BOTTOM for the Main Menu.
     */
    public static Dialog showBottomSheetMenu(
            Context ctx,
            String[] labels,
            int[] iconResIds,
            int dividerAfterIndex,
            boolean isRtl,
            final OnItemSelectedListener listener) {
        LinearLayout sheet = new LinearLayout(ctx);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackgroundResource(R.drawable.bg_bottom_sheet);
        int baseBottomPad = dp(ctx, 20);
        sheet.setPadding(0, dp(ctx, 12), 0, baseBottomPad);
        sheet.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        Utils.applyBottomNavigationInset(sheet, baseBottomPad);

        // Subtle centered drag handle
        View handle = new View(ctx);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setShape(GradientDrawable.RECTANGLE);
        handleBg.setCornerRadius(dp(ctx, 99));
        handleBg.setColor(0x45FFFFFF);
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(dp(ctx, 36), dp(ctx, 4));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.bottomMargin = dp(ctx, 12);
        handle.setLayoutParams(handleLp);
        sheet.addView(handle);

        final Dialog dialog = createDialog(ctx, sheet, true);
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(ctx, 52));
            row.setPadding(dp(ctx, 24), dp(ctx, 10), dp(ctx, 24), dp(ctx, 10));
            row.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(0x22FFFFFF),
                    new ColorDrawable(Color.TRANSPARENT),
                    new ColorDrawable(Color.WHITE)));

            if (iconResIds != null && i < iconResIds.length && iconResIds[i] != 0) {
                ImageView iv = new ImageView(ctx);
                iv.setImageResource(iconResIds[i]);
                iv.setColorFilter(ctx.getColor(R.color.azkari_text_secondary));
                LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(ctx, 22), dp(ctx, 22));
                ivLp.setMarginEnd(dp(ctx, 16));
                iv.setLayoutParams(ivLp);
                row.addView(iv);
            }

            TextView tv = new TextView(ctx);
            tv.setText(labels[i]);
            tv.setTextColor(ctx.getColor(R.color.azkari_text_primary));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            tv.setGravity(Gravity.START);
            tv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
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
            sheet.addView(row);

            if (i == dividerAfterIndex) {
                View sep = new View(ctx);
                LinearLayout.LayoutParams sepLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1));
                sepLp.setMargins(dp(ctx, 24), dp(ctx, 6), dp(ctx, 24), dp(ctx, 6));
                sep.setLayoutParams(sepLp);
                sep.setBackgroundColor(ctx.getColor(R.color.azkari_divider));
                sheet.addView(sep);
            }
        }
        Utils.applyAppFont(sheet);

        if (ctx instanceof Activity) {
            Activity act = (Activity) ctx;
            if (act.isFinishing() || act.isDestroyed()) {
                return dialog;
            }
        }
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            int targetW = Math.min(dm.widthPixels, dp(ctx, 480));
            window.setLayout(targetW, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        }
        return dialog;
    }
}
