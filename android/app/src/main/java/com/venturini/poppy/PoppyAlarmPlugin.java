package com.venturini.poppy;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "PoppyAlarm")
public class PoppyAlarmPlugin extends Plugin {

  private PendingIntent broadcastPI(int id, String title, String body) {
    Context ctx = getContext();
    Intent i = new Intent(ctx, AlarmReceiver.class);
    i.setAction("it.venturini.poppy.ALARM_" + id);
    i.putExtra("id", id);
    i.putExtra("title", title == null ? "Promemoria" : title);
    i.putExtra("body", body == null ? "" : body);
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
    if (at <= 0) { call.reject("at mancante"); return; }
    try {
      AlarmManager am = (AlarmManager) getContext().getSystemService(Context.ALARM_SERVICE);
      PendingIntent op = broadcastPI(id, title, body);
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        Intent show = new Intent(getContext(), AlarmActivity.class);
        int sf = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) sf |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent showPI = PendingIntent.getActivity(getContext(), id, show, sf);
        am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, showPI), op);
      } else {
        am.setExact(AlarmManager.RTC_WAKEUP, at, op);
      }
      call.resolve();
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
      am.cancel(broadcastPI(id, "", ""));
    } catch (Exception e) {}
    call.resolve();
  }

  @PluginMethod
  public void isAvailable(PluginCall call) {
    JSObject r = new JSObject();
    r.put("available", true);
    call.resolve(r);
  }
}
