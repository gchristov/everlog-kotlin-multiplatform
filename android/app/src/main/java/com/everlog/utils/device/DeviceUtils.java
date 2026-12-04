package com.everlog.utils.device;

import android.os.Build;

import org.apache.commons.lang3.text.WordUtils;

public class DeviceUtils {

	public static boolean isAndroidO() {
		return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O;
	}

    public static String getDeviceName() {
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;
        if (model.toLowerCase().startsWith(manufacturer.toLowerCase())) {
            return WordUtils.capitalize(model.toLowerCase());
        } else {
            return WordUtils.capitalize(manufacturer.toLowerCase()) + " " + model;
        }
    }

}
