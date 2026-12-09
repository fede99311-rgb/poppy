package com.venturini.poppy;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "PoppyAlarm")
public class PoppyAlarmPlugin extends Plugin {

  private MediaPlayer preview;

  private PendingIntent broadcastPI(int id, String title, String body, String sound, String feedback, int volume) {
    Context ctx = getContext();
    Intent i = new Intent(ctx, AlarmReceiver.class);
    i.setAction("it.venturini.poppy.ALARM_" + id);
    i.putExtra("id", id);
    i.putExtra("title", title == null ? "Promemoria" : title);
    i.putExtra("body", body == null ? "" : body);
    i.putExtra("sound", sound == null ? "poppy_mel_carillon" : sound);
    i.putExtra("feedback", feedback == null ? "both" : feedback);
    i.putExtra("volume", volume);
    int flags = PendingIntent.FLAG_UPDATE_CURRENT;
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
    return PendingIntent.getBroadcast(ctx, id, i, flags);
  }

  @PluginMethod
  public void schedule(PluginCall call) {
    Integer idN = call.getInt("id", 4001);
    int id = idN == null ? 4001 : idN;
    Long atN = call.getLong("at", 0L);
    long at = atN == null ? 0L : atN;
    String title = call.getString("title", "Promemoria");
    String body = call.getString("body", "");
    String sound = call.getString("sound", "poppy_mel_carillon");
    String feedback = call.getString("feedback", "both");
    Integer volN = call.getInt("volume", 100);
    int volume = volN == null ? 100 : volN;
    if (at <= 0) { call.reject("at mancante"); return; }
    try {
      AlarmManager am = (AlarmManager) getContext().getSystemService(Context.ALARM_SERVICE);
      PendingIntent op = broadcastPI(id, title, body, sound, feedback, volume);
      boolean canExact = true;
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        canExact = am.canScheduleExactAlarms();
      }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && canExact) {
        Intent show = new Intent(getContext(), AlarmActivity.class);
        int sf = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) sf |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent showPI = PendingIntent.getActivity(getContext(), id, show, sf);
        am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, showPI), op);
      } else if (canExact) {
        am.setExact(AlarmManager.RTC_WAKEUP, at, op);
      } else {
        // Permesso "Allarmi e promemoria" non concesso: fallback inesatto ma che sveglia comunque
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, op);
      }
      JSObject ret = new JSObject();
      ret.put("exact", canExact);
      call.resolve(ret);
    } catch (Exception e) {
      call.reject(e.getMessage() == null ? "errore" : e.getMessage());
    }
  }

  @PluginMethod
  public void cancel(PluginCall call) {
    Integer idN = call.getInt("id", 4001);
    int id = idN == null ? 4001 : idN;
    try {
      AlarmManager am = (AlarmManager) getContext().getSystemService(Context.ALARM_SERVICE);
      am.cancel(broadcastPI(id, "", "", "", "", 100));
    } catch (Exception e) {}
    call.resolve();
  }

  @PluginMethod
  public void preview(final PluginCall call) {
    final String sound = call.getString("sound", "poppy_mel_carillon");
    Integer volN = call.getInt("volume", 100);
    final int volume = volN == null ? 100 : volN;
    new Handler(Looper.getMainLooper()).post(new Runnable() {
      @Override public void run() {
        stopPreviewInternal();
        try {
          Context ctx = getContext();
          int rid = ctx.getResources().getIdentifier(sound, "raw", ctx.getPackageName());
          if (rid == 0) rid = ctx.getResources().getIdentifier("poppy_mel_carillon", "raw", ctx.getPackageName());
          if (rid == 0) { call.resolve(); return; }
          preview = new MediaPlayer();
          AudioAttributes attrs = new AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_MEDIA)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build();
          preview.setAudioAttributes(attrs);
          preview.setDataSource(ctx, Uri.parse("android.resource://" + ctx.getPackageName() + "/" + rid));
          preview.setLooping(false);
          preview.prepare();
          float v = Math.max(0f, Math.min(1f, volume / 100f));
          preview.setVolume(v, v);
          preview.start();
          new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() { stopPreviewInternal(); }
          }, 7000);
        } catch (Exception e) {}
        call.resolve();
      }
    });
  }

  @PluginMethod
  public void stopPreview(PluginCall call) {
    new Handler(Looper.getMainLooper()).post(new Runnable() {
      @Override public void run() { stopPreviewInternal(); }
    });
    call.resolve();
  }

  private void stopPreviewInternal() {
    try { if (preview != null) { preview.stop(); preview.release(); preview = null; } } catch (Exception e) { preview = null; }
  }

  @PluginMethod
  public void isAvailable(PluginCall call) {
    JSObject r = new JSObject();
    r.put("available", true);
    call.resolve(r);
  }
}
