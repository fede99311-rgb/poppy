package com.venturini.poppy;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {
  public static final String CHANNEL = "poppy_fullscreen";

  @Override
  public void onReceive(Context ctx, Intent intent) {
    int id = intent.getIntExtra("id", 4001);
    String title = intent.getStringExtra("title");
    String body = intent.getStringExtra("body");
    String sound = intent.getStringExtra("sound");
    String feedback = intent.getStringExtra("feedback");
    int volume = intent.getIntExtra("volume", 100);
    if (title == null) title = "Tiralatte";
    if (body == null) body = "È ora del tiralatte";
    if (sound == null) sound = "poppy_mel_carillon";
    if (feedback == null) feedback = "both";

    NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      NotificationChannel ch = new NotificationChannel(CHANNEL, "Sveglia Poppy", NotificationManager.IMPORTANCE_HIGH);
      ch.setDescription("Sveglia a tutto schermo per i promemoria");
      ch.setSound(null, null);
      ch.enableVibration(false);
      ch.setBypassDnd(true);
      ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
      nm.createNotificationChannel(ch);
    }

    Intent full = new Intent(ctx, AlarmActivity.class);
    full.putExtra("id", id);
    full.putExtra("title", title);
    full.putExtra("body", body);
    full.putExtra("sound", sound);
    full.putExtra("feedback", feedback);
    full.putExtra("volume", volume);
    full.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NO_USER_ACTION);

    int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) piFlags |= PendingIntent.FLAG_IMMUTABLE;
    PendingIntent fsPI = PendingIntent.getActivity(ctx, id + 100000, full, piFlags);

    Notification.Builder b;
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) b = new Notification.Builder(ctx, CHANNEL);
    else b = new Notification.Builder(ctx);
    b.setSmallIcon(ctx.getApplicationInfo().icon)
     .setContentTitle(title)
     .setContentText(body)
     .setCategory(Notification.CATEGORY_ALARM)
     .setPriority(Notification.PRIORITY_MAX)
     .setAutoCancel(true)
     .setOngoing(true)
     .setFullScreenIntent(fsPI, true)
     .setContentIntent(fsPI);

    nm.notify(id, b.build());

    try { ctx.startActivity(full); } catch (Exception e) {}
  }
}
