package com.gamepress.arrow;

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

        Tapsell.showRewardedAd(adId, getActivity(),
            new AdStateListener.Rewarded() {

                @Override
                public void onAdClosed(@NonNull AdShowCompletionState state) {
                    if (completed.compareAndSet(false, true)) {
                        JSObject result = new JSObject();
                        result.put("rewarded", false);
                        call.resolve(result);
                    }
                }

                @Override
                public void onAdImpression() {}

                @Override
                public void onAdClicked() {}

                @Override
                public void onRewarded() {
                    if (completed.compareAndSet(false, true)) {
                        JSObject result = new JSObject();
                        result.put("rewarded", true);
                        call.resolve(result);
                    }
                }

                @Override
                public void onAdFailed(@NonNull String message) {
                    if (completed.compareAndSet(false, true)) {
                        call.reject(message);
                    }
                }
            });
    }
}
