package com.everlog.managers;

import android.util.Log;

import com.everlog.android.common.kotlin.AppContext;
import com.everlog.constants.AppConstants;
import com.everlog.logging.CrashlyticsTree;
import com.everlog.logging.HyperlogTree;
import com.everlog.utils.device.DeviceUtils;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.hypertrack.hyperlog.HyperLog;

import java.util.concurrent.TimeUnit;

import timber.log.Timber;

public class ErrorManager {

    private static final String TAG = "ErrorManager";

    public static final ErrorManager manager = new ErrorManager();

    private ErrorManager() {
        // No-op
    }

    public void initialize() {
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true);
        tagFirebaseTestLabRun();
        // Add Crashlytics
        Timber.plant(new CrashlyticsTree());
        // Add Hyperlog
        HyperLog.initialize(AppContext.getAppContext(), (int) TimeUnit.HOURS.toSeconds(24));
        HyperLog.setLogLevel(Log.VERBOSE);
        Timber.plant(new HyperlogTree());
    }

    public void userIdentify(String userId) {
        // Crashlytics
        FirebaseCrashlytics.getInstance().setUserId(userId);
        FirebaseCrashlytics.getInstance().setCustomKey(AppConstants.FIELD_CRASHLYTICS_USER_ID, userId);
        // Test Lab can set its flag after the app process has started (seen on Play pre-launch
        // devices), so check again once the user is known
        tagFirebaseTestLabRun();
    }

    private void tagFirebaseTestLabRun() {
        if (DeviceUtils.isFirebaseTestLabRun()) {
            FirebaseCrashlytics.getInstance().setCustomKey("is_firebase_test_lab_run", true);
        }
    }
}
