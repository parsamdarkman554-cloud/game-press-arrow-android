package com.gamepress.arrow;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.JSObject;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import ir.tapsell.mediation.Tapsell;
import ir.tapsell.mediation.ad.AdStateListener;
import ir.tapsell.mediation.ad.request.RequestResultListener;
import ir.tapsell.mediation.ad.show.AdShowCompletionState;

import java.util.concurrent.atomic.AtomicBoolean;

@CapacitorPlugin(name = "TapsellRewarded")
public class TapsellRewardedPlugin extends Plugin {

    private static final String TAG = "TapsellRewarded";

    @PluginMethod
    public void requestAd(PluginCall call) {
        String zoneId = call.getString("zoneId");

        if (zoneId == null || zoneId.trim().isEmpty()) {
            call.reject("Zone ID is missing");
            return;
        }

        Tapsell.requestRewardedAd(zoneId, new RequestResultListener() {
            @Override
            public void onSuccess(@NonNull String adId) {
                JSObject result = new JSObject();
                result.put("adId", adId);
                call.resolve(result);
            }

            @Override
            public void onFailure(@NonNull String message) {
                call.reject(message);
            }
        });
    }

    @PluginMethod
    public void showAd(PluginCall call) {
        String adId = call.getString("adId");

        if (adId == null || adId.trim().isEmpty()) {
            call.reject("Ad ID is missing");
            return;
        }

        AtomicBoolean completed = new AtomicBoolean(false);
        Handler handler = new Handler(Looper.getMainLooper());

        Tapsell.showRewardedAd(adId, getActivity(),
            new AdStateListener.Rewarded() {

                @Override
                public void onAdClosed(@NonNull AdShowCompletionState state) {
                    Log.d(TAG, "onAdClosed received");

                    handler.postDelayed(() -> {
                        if (completed.compareAndSet(false, true)) {
                            Log.d(TAG, "Closed without reward confirmation");

                            JSObject result = new JSObject();
                            result.put("rewarded", false);
                            call.resolve(result);
                        }
                    }, 2000);
                }

                @Override
                public void onAdImpression() {
                    Log.d(TAG, "onAdImpression received");
                }

                @Override
                public void onAdClicked() {
                    Log.d(TAG, "onAdClicked received");
                }

                @Override
                public void onRewarded() {
                    Log.d(TAG, "onRewarded received");

                    if (completed.compareAndSet(false, true)) {
                        JSObject result = new JSObject();
                        result.put("rewarded", true);
                        call.resolve(result);
                    }
                }

                @Override
                public void onAdFailed(@NonNull String message) {
                    Log.e(TAG, "onAdFailed: " + message);

                    if (completed.compareAndSet(false, true)) {
                        call.reject(message);
                    }
                }
            });
    }
}
