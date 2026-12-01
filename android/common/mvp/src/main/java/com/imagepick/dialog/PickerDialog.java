package com.imagepick.dialog;

import android.app.Activity;
import android.view.Menu;

import com.cocosw.bottomsheet.BottomSheet;
import com.imagepick.utils.MenuUtils;

import java.lang.ref.WeakReference;

public class PickerDialog implements PickerDialogBuilder {

    private WeakReference<Activity> activity;
    private ActionListener actionListener;
    private OnDismissListener dismissListener;
    private int layoutResId;
    private int titleResId;

    private PickerDialog(Activity activity) {
        this.activity = new WeakReference<>(activity);
    }

    public static PickerDialogBuilder withActivity(Activity activity) {
        return new PickerDialog(activity);
    }

    @Override
    public PickerDialogBuilder actionListener(ActionListener actionListener) {
        this.actionListener = actionListener;
        return this;
    }

    @Override
    public PickerDialogBuilder menuLayout(int layoutResId) {
        this.layoutResId = layoutResId;
        return this;
    }

    @Override
    public PickerDialogBuilder title(int titleResId) {
        this.titleResId = titleResId;
        return this;
    }

    @Override
    public PickerDialogBuilder dismissListener(OnDismissListener dismissListener) {
        this.dismissListener = dismissListener;
        return this;
    }

    @Override
    public void show() {
        showSourcePicker();
    }

    // Image source

    private void showSourcePicker() {
        BottomSheet.Builder builder = buildImagePickerSheet();
        builder = builder.listener((dialog, which) -> {
                    if (actionListener != null) {
                        actionListener.onAction(which);
                    }
                })
                .setOnDismissListener((i) -> {
                    if (dismissListener != null) {
                        dismissListener.onDismiss();
                    }
                });

        MenuUtils.showMenu(activity.get(), builder);
    }

    private BottomSheet.Builder buildImagePickerSheet() {
        Menu menu = MenuUtils.inflateMenu(activity.get(), layoutResId);
        BottomSheet.Builder builder = new BottomSheet.Builder(activity.get(),
                com.everlog.android.common.mvp.R.style.BottomSheet_StyleDialog_Dark)
                .title(titleResId);
        builder = MenuUtils.populateSheetWithCameraMenuActions(activity.get(), menu, builder);
        return builder;
    }
}
