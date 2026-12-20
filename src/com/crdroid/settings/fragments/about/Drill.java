package com.crdroid.settings.fragments.about;

import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

import java.util.Random;

public class Drill extends SettingsPreferenceFragment {

    private static final int[] AIOS_EGG_SOUNDS = new int[] {
        R.raw.aios_egg_1,
        R.raw.aios_egg_2,
        R.raw.aios_egg_3,
        R.raw.aios_egg_4,
        R.raw.aios_egg_5,
        R.raw.aios_egg_6,
        R.raw.aios_egg_7,
    };

    private static final int TAPS_TO_PLAY = 5;
    private final long[] mHits = new long[TAPS_TO_PLAY];
    private final Random mRandom = new Random();
    private MediaPlayer mMediaPlayer;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getActivity() != null) {
            getActivity().setTitle(R.string.drill_title);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        FrameLayout root = new FrameLayout(getContext());
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        ImageView iv = new ImageView(getContext());
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        lp.gravity = Gravity.CENTER;
        iv.setLayoutParams(lp);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);

        try {
            ImageDecoder.Source src = ImageDecoder.createSource(
                    getResources(), R.raw.aios_fxxk);
            Drawable d = ImageDecoder.decodeDrawable(src);
            iv.setImageDrawable(d);
            if (d instanceof AnimatedImageDrawable) {
                ((AnimatedImageDrawable) d).start();
            }
        } catch (Exception e) {
            iv.setImageResource(R.raw.aios_fxxk);
        }

        iv.setOnClickListener(v -> {
            System.arraycopy(mHits, 1, mHits, 0, mHits.length - 1);
            mHits[mHits.length - 1] = SystemClock.uptimeMillis();
            if (mHits[0] >= (SystemClock.uptimeMillis() - 1500)) {
                mHits[0] = 0;
                playRandomEgg();
            }
        });

        root.addView(iv);
        return root;
    }

    private void playRandomEgg() {
        releasePlayer();
        try {
            int resId = AIOS_EGG_SOUNDS[mRandom.nextInt(AIOS_EGG_SOUNDS.length)];
            mMediaPlayer = MediaPlayer.create(getContext(), resId);
            if (mMediaPlayer != null) {
                mMediaPlayer.setOnCompletionListener(mp -> releasePlayer());
                mMediaPlayer.start();
            }
        } catch (Exception ignored) {
            releasePlayer();
        }
    }

    private void releasePlayer() {
        if (mMediaPlayer != null) {
            try {
                if (mMediaPlayer.isPlaying()) {
                    mMediaPlayer.stop();
                }
            } catch (Exception ignored) {
            }
            try {
                mMediaPlayer.release();
            } catch (Exception ignored) {
            }
            mMediaPlayer = null;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        releasePlayer();
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.CRDROID_SETTINGS;
    }
}
