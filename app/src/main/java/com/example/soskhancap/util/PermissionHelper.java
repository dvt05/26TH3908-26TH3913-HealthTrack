package com.example.soskhancap.util;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

public final class PermissionHelper {

    private PermissionHelper() {
    }

    public static boolean hasPermission(Context context, String permission) {
        return ContextCompat.checkSelfPermission(context, permission)
                == PackageManager.PERMISSION_GRANTED;
    }

    // Giải thích rõ lý do cần quyền khi người dùng từ chối và cung cấp lối tắt mở Cài đặt, tránh crash
    public static void showDeniedDialog(Context context, String title, String message, Runnable onRetry) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton("Để sau", null)
                .setNeutralButton("Mở Cài đặt", (dialog, which) -> openAppSettings(context));

        if (onRetry != null) {
            builder.setPositiveButton("Thử lại", (dialog, which) -> onRetry.run());
        }
        builder.show();
    }

    public static void openAppSettings(Context context) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.fromParts("package", context.getPackageName(), null));
        context.startActivity(intent);
    }
}
