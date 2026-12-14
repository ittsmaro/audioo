package com.github.anrimian.musicplayer.data.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.content.ContextCompat;

public class Permissions {

    public static boolean hasFilePermission(Context context) {
        return hasPermission(context, getFilePermissionName());
    }

    public static String getFilePermissionName() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return Manifest.permission.READ_MEDIA_AUDIO;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Manifest.permission.READ_EXTERNAL_STORAGE;
        } else {
            return Manifest.permission.WRITE_EXTERNAL_STORAGE;
        }
    }

    /**
     * Notifications need an explicit permission from Android 13 on. Below that the system grants
     * them at install time, so there is nothing to ask and nothing to show.
     */
    public static boolean isNotificationPermissionRequired() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
    }

    public static boolean hasNotificationPermission(Context context) {
        if (!isNotificationPermissionRequired()) {
            return true;
        }
        return hasPermission(context, Manifest.permission.POST_NOTIFICATIONS);
    }

    public static String getNotificationPermissionName() {
        return Manifest.permission.POST_NOTIFICATIONS;
    }

    public static boolean hasPermission(Context context, String permissionName) {
        return ContextCompat.checkSelfPermission(context, permissionName)
                == PackageManager.PERMISSION_GRANTED;
    }
}
