package com.frigosmart.app.controller;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.frigosmart.app.R;

/**
 * Utilitaire pour créer le canal et afficher les notifications locales d'expiration.
 */
public class NotificationHelper {

    public static final String CHANNEL_ID = "frigosmart_expiration_channel";

    public static void creerCanal(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Alertes d'expiration FrigoSmart",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Rappels doux avant l'expiration de vos aliments");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static void envoyerNotification(Context context, String titre, String message) {
        creerCanal(context);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_fridge)
                .setContentTitle(titre)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(1001, builder.build());
        }
    }
}
