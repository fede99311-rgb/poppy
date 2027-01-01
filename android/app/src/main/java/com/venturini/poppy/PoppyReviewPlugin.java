package com.venturini.poppy;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;

/**
 * Finestra di valutazione di Google Play dentro l'app (In-App Review).
 * Google decide se mostrarla davvero e non dice mai se l'utente ha votato:
 * qualunque sia l'esito la chiamata si chiude senza errori visibili.
 */
@CapacitorPlugin(name = "PoppyReview")
public class PoppyReviewPlugin extends Plugin {

  @PluginMethod
  public void request(PluginCall call) {
    if (getActivity() == null) { call.resolve(); return; }
    ReviewManager manager = ReviewManagerFactory.create(getContext());
    manager.requestReviewFlow().addOnCompleteListener(task -> {
      if (!task.isSuccessful() || getActivity() == null || getActivity().isFinishing()) { call.resolve(); return; }
      manager.launchReviewFlow(getActivity(), task.getResult()).addOnCompleteListener(done -> call.resolve());
    });
  }
}
