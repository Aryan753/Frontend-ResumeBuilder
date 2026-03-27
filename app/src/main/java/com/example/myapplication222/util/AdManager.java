package com.example.myapplication222.util;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

import java.util.Arrays;

/**
 * AdManager — centralised AdMob helper.
 *
 * AD UNIT IDs (TEST IDs used by default — replace with REAL IDs from admob.google.com):
 *  Banner       : ca-app-pub-3940256099942544/6300978111
 *  Interstitial : ca-app-pub-3940256099942544/1033173712
 *  Rewarded     : ca-app-pub-3940256099942544/5224354917
 *
 * For REAL IDs:
 *  1. Go to https://admob.google.com
 *  2. Apps → Add App → Android → Enter package name: com.resumebuilder
 *  3. Ad units → Create Ad Unit (Banner, Interstitial, Rewarded)
 *  4. Replace the IDs below with your real unit IDs
 */
public class AdManager {

    private static final String TAG = "AdManager";

    // ---- REPLACE THESE WITH YOUR REAL ADMOB IDS BEFORE PUBLISHING ----
    public static final String BANNER_AD_ID       = "ca-app-pub-3940256099942544/6300978111";
    public static final String INTERSTITIAL_AD_ID = "ca-app-pub-3940256099942544/1033173712";
    public static final String REWARDED_AD_ID     = "ca-app-pub-3940256099942544/5224354917";
    // -------------------------------------------------------------------

    public static boolean initialized = false;

    /** Call once in Application or MainActivity onCreate */
    public static void init(Context context, Runnable onComplete) {
        if (!initialized) {
            // Set test device configuration to verify ads on physical devices
            RequestConfiguration config = new RequestConfiguration.Builder()
                .setTestDeviceIds(Arrays.asList("YOUR_DEVICE_TEST_ID")) // Replace with ID from Logcat if needed
                .build();
            MobileAds.setRequestConfiguration(config);

            MobileAds.initialize(context, initStatus -> {
                initialized = true;
                Log.d(TAG, "AdMob initialized");
                if (onComplete != null) onComplete.run();
            });
        } else {
            if (onComplete != null) onComplete.run();
        }
    }

    // ===== BANNER AD =====
    public static AdView createBannerAd(Context context) {
        AdView adView = new AdView(context);
        adView.setAdSize(AdSize.BANNER);
        adView.setAdUnitId(BANNER_AD_ID);
        adView.loadAd(new AdRequest.Builder().build());
        return adView;
    }

    public static void loadBannerInto(Context context, FrameLayout container) {
        AdView adView = createBannerAd(context);
        container.removeAllViews();
        container.addView(adView);
    }

    // ===== INTERSTITIAL AD =====
    public interface AdCompleteListener {
        void onAdComplete(boolean watched);
        void onAdFailed(String reason);
    }

    public static void loadAndShowInterstitial(Activity activity, AdCompleteListener listener) {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(activity, INTERSTITIAL_AD_ID, adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(InterstitialAd interstitialAd) {
                        interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                if (listener != null) listener.onAdComplete(true);
                            }
                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError adError) {
                                if (listener != null) listener.onAdFailed(adError.getMessage());
                            }
                        });
                        interstitialAd.show(activity);
                    }
                    @Override
                    public void onAdFailedToLoad(LoadAdError loadAdError) {
                        Log.e(TAG, "Interstitial failed: " + loadAdError.getMessage());
                        if (listener != null) listener.onAdFailed(loadAdError.getMessage());
                    }
                });
    }

    // ===== REWARDED AD (user earns free resume) =====
    public interface RewardListener {
        void onRewarded(String rewardType, int amount);
        void onAdDismissed();
        void onAdFailed(String reason);
    }

    public static void loadAndShowRewarded(Activity activity, RewardListener listener) {
        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(activity, REWARDED_AD_ID, adRequest,
                new RewardedAdLoadCallback() {
                    @Override
                    public void onAdLoaded(RewardedAd rewardedAd) {
                        rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                if (listener != null) listener.onAdDismissed();
                            }
                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError adError) {
                                if (listener != null) listener.onAdFailed(adError.getMessage());
                            }
                        });
                        rewardedAd.show(activity, rewardItem -> {
                            // User earned reward — they watched the full ad
                            if (listener != null)
                                listener.onRewarded(rewardItem.getType(), rewardItem.getAmount());
                        });
                    }
                    @Override
                    public void onAdFailedToLoad(LoadAdError loadAdError) {
                        Log.e(TAG, "Rewarded ad failed: " + loadAdError.getMessage());
                        if (listener != null) listener.onAdFailed(loadAdError.getMessage());
                    }
                });
    }
}
