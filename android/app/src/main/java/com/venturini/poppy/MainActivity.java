package com.venturini.poppy;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
  @Override
  public void onCreate(Bundle savedInstanceState) {
    registerPlugin(PoppyAlarmPlugin.class);
    registerPlugin(PoppyReviewPlugin.class);
    super.onCreate(savedInstanceState);
  }
}
