package com.freefire.ultralite;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

public final class AdbStatusService extends Service {
    private static final String CHANNEL = "ultra_lite_adb_status";
    private static final int NOTIFICATION_ID = 4101;

    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL, "Conexão ADB Wi-Fi", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Status da conexão ADB Wi-Fi do Ultra Lite");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        builder.setSmallIcon(android.R.drawable.stat_sys_upload_done)
            .setContentTitle("Ultra Lite — ADB Wi-Fi ativo")
            .setContentText("Serviço auxiliar conectado. Toque para abrir o app.")
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_SERVICE);
        startForeground(NOTIFICATION_ID, builder.build());
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            if (!UltraAdbConnectionManager.getInstance(this).isConnected()) {
                stopForeground(true);
                stopSelf();
                return START_NOT_STICKY;
            }
        } catch (Exception e) {
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        }
        return START_STICKY;
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
