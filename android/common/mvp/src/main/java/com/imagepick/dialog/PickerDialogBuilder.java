package com.imagepick.dialog;

public interface PickerDialogBuilder {

    PickerDialogBuilder actionListener(ActionListener actionListener);

    PickerDialogBuilder menuLayout(int layoutResId);

    PickerDialogBuilder title(int titleResId);

    PickerDialogBuilder dismissListener(OnDismissListener dismissListener);

    void show();

    interface ActionListener {

        void onAction(int actionId);
    }

    interface OnDismissListener {

        void onDismiss();
    }
}
