package com.example.giftplanner;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
public class GiftReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String giftName = intent.getStringExtra("giftName");
        String person   = intent.getStringExtra("person");
        String occasion = intent.getStringExtra("occasion");

        if (giftName == null) giftName = "a gift";
        if (person == null)   person   = "someone";
        if (occasion == null) occasion = "an upcoming occasion";

        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    "gifts_ch",
                    "Gift Reminders",
                    NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Reminds you to buy gifts on time");
            nm.createNotificationChannel(ch);
        }

        Notification n = new NotificationCompat.Builder(context, "gifts_ch")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Gift Reminder — " + occasion + "!")
                .setContentText("Don't forget: " + giftName + " for " + person)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("It's almost time!\n\nBuy \"" + giftName
                                + "\" for " + person + " — " + occasion + " is coming up!"))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build();

        nm.notify(giftName.hashCode(), n);
    }
}
