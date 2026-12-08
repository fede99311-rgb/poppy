package com.venturini.poppy;

import android.app.Activity;
import android.app.KeyguardManager;
import android.app.NotificationManager;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class AlarmActivity extends Activity {
  private MediaPlayer mp;
  private Vibrator vib;
  private int id = 4001;

  private int dp(float v){ return (int)(v * getResources().getDisplayMetrics().density); }

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    id = getIntent().getIntExtra("id", 4001);
    String title = getIntent().getStringExtra("title");
    String body = getIntent().getStringExtra("body");
    String sound = getIntent().getStringExtra("sound");
    String feedback = getIntent().getStringExtra("feedback");
    int volume = getIntent().getIntExtra("volume", 100);
    if (title == null) title = "Tiralatte";
    if (body == null) body = "È ora del tiralatte";
    if (sound == null || sound.length() == 0) sound = "poppy_mel_carillon";
    if (feedback == null) feedback = "both"; // both | sound | vibe

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      setShowWhenLocked(true);
      setTurnScreenOn(true);
      KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
      if (km != null) km.requestDismissKeyguard(this, null);
    } else {
      getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
        | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
    }
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setGravity(Gravity.CENTER);
    root.setBackgroundColor(Color.parseColor("#17151c"));
    root.setPadding(dp(28), dp(28), dp(28), dp(28));

    TextView t = new TextView(this);
    t.setText(title);
    t.setTextColor(Color.WHITE);
    t.setTextSize(32);
    t.setGravity(Gravity.CENTER);

    TextView s = new TextView(this);
    s.setText(body);
    s.setTextColor(Color.parseColor("#c9c2d6"));
    s.setTextSize(18);
    s.setGravity(Gravity.CENTER);
    s.setPadding(0, dp(18), 0, dp(40));

    Button stop = new Button(this);
    stop.setText("Ferma");
    stop.setTextSize(22);
    stop.setAllCaps(false);
    stop.setTextColor(Color.WHITE);
    GradientDrawable bg = new GradientDrawable();
    bg.setColor(Color.parseColor("#9a7fdc"));
    bg.setCornerRadius(dp(20));
    stop.setBackground(bg);
    stop.setPadding(dp(20), dp(20), dp(20), dp(20));
    stop.setOnClickListener(new View.OnClickListener() {
      @Override public void onClick(View v) { stopAll(); finish(); }
    });

    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    lp.topMargin = dp(10);
    lp.leftMargin = dp(10);
    lp.rightMargin = dp(10);

    root.addView(t);
    root.addView(s);
    root.addView(stop, lp);
    setContentView(root);

    boolean playSound = !"vibe".equals(feedback);
    boolean doVibe = !"sound".equals(feedback);
    if (playSound) startSound(sound, volume);
    if (doVibe) startVibe();
  }

  private int rawId(String name){
    try { return getResources().getIdentifier(name, "raw", getPackageName()); }
    catch (Exception e) { return 0; }
  }

  private void startSound(String sound, int volume) {
    try {
      AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
      if (am != null) {
        int max = am.getStreamMaxVolume(AudioManager.STREAM_ALARM);
        int target = Math.round(max * Math.max(0, Math.min(100, volume)) / 100f);
        if (volume > 0 && target < 1) target = 1;
        am.setStreamVolume(AudioManager.STREAM_ALARM, target, 0);
      }
      int rid = rawId(sound);
      if (rid == 0) rid = rawId("poppy_mel_carillon");
      if (rid == 0) return;
      mp = new MediaPlayer();
      AudioAttributes attrs = new AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_ALARM)
          .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
          .build();
      mp.setAudioAttributes(attrs);
      Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + rid);
      mp.setDataSource(this, uri);
      mp.setLooping(true);
      mp.setWakeMode(getApplicationContext(), PowerManager.PARTIAL_WAKE_LOCK);
      mp.prepare();
      mp.start();
    } catch (Exception e) {}
  }

  private void startVibe() {
    try {
      vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
      if (vib != null) {
        long[] pattern = {0, 500, 900};
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          vib.vibrate(VibrationEffect.createWaveform(pattern, 0));
        } else {
          vib.vibrate(pattern, 0);
        }
      }
    } catch (Exception e) {}
  }

  private void stopAll() {
    try { if (mp != null) { mp.stop(); mp.release(); mp = null; } } catch (Exception e) {}
    try { if (vib != null) { vib.cancel(); vib = null; } } catch (Exception e) {}
    try {
      NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
      if (nm != null) nm.cancel(id);
    } catch (Exception e) {}
  }

  @Override public void onBackPressed() { /* la sveglia si chiude solo con "Ferma" */ }

  @Override protected void onDestroy() {
    stopAll();
    super.onDestroy();
  }
}
