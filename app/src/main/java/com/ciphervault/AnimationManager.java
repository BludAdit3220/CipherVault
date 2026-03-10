package com.ciphervault;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.CycleInterpolator;
import android.view.animation.DecelerateInterpolator;

/**
 * AnimationManager - Handles all UI animations for cyberpunk aesthetic
 */
public class AnimationManager {

    private ValueAnimator scanAnimator;

    /**
     * Pulse/scale a button on press feedback
     */
    public void pulseButton(View view) {
        AnimatorSet set = new AnimatorSet();
        ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.95f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.95f);
        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 0.95f, 1f);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 0.95f, 1f);

        scaleDownX.setDuration(80);
        scaleDownY.setDuration(80);
        scaleUpX.setDuration(150);
        scaleUpY.setDuration(150);
        scaleUpX.setInterpolator(new DecelerateInterpolator());
        scaleUpY.setInterpolator(new DecelerateInterpolator());

        AnimatorSet downSet = new AnimatorSet();
        downSet.playTogether(scaleDownX, scaleDownY);

        AnimatorSet upSet = new AnimatorSet();
        upSet.playTogether(scaleUpX, scaleUpY);

        set.playSequentially(downSet, upSet);
        set.start();
    }

    /**
     * Shake animation for error feedback
     */
    public void shakeView(View view) {
        ObjectAnimator shaker = ObjectAnimator.ofFloat(view, "translationX",
                0, -12, 12, -12, 12, -8, 8, -4, 4, 0);
        shaker.setDuration(500);
        shaker.setInterpolator(new AccelerateDecelerateInterpolator());
        shaker.start();
    }

    /**
     * Fade in a view
     */
    public void fadeIn(View view) {
        view.setAlpha(0f);
        view.setVisibility(View.VISIBLE);
        ObjectAnimator fadeAnim = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f);
        fadeAnim.setDuration(300);
        fadeAnim.setInterpolator(new DecelerateInterpolator());
        fadeAnim.start();
    }

    /**
     * Start vertical scan line animation
     */
    public void startScanAnimation(View scanLine) {
        if (scanLine == null) return;
        scanLine.setVisibility(View.VISIBLE);

        scanAnimator = ValueAnimator.ofFloat(0f, 1f);
        scanAnimator.setDuration(1200);
        scanAnimator.setRepeatCount(ValueAnimator.INFINITE);
        scanAnimator.setRepeatMode(ValueAnimator.RESTART);
        scanAnimator.addUpdateListener(animator -> {
            float fraction = (float) animator.getAnimatedValue();
            View parent = (View) scanLine.getParent();
            if (parent != null) {
                float maxY = parent.getHeight() - scanLine.getHeight();
                scanLine.setTranslationY(fraction * maxY);
            }
        });
        scanAnimator.start();
    }

    /**
     * Stop scan line animation
     */
    public void stopScanAnimation(View scanLine) {
        if (scanAnimator != null) {
            scanAnimator.cancel();
            scanAnimator = null;
        }
        if (scanLine != null) {
            scanLine.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * Success celebration animation on shield icon
     */
    public void celebrateShield(View shieldView) {
        if (shieldView == null) return;

        AnimatorSet set = new AnimatorSet();

        ObjectAnimator scaleUp = ObjectAnimator.ofFloat(shieldView, "scaleX", 1f, 1.3f);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(shieldView, "scaleY", 1f, 1.3f);
        ObjectAnimator scaleDown = ObjectAnimator.ofFloat(shieldView, "scaleX", 1.3f, 1f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(shieldView, "scaleY", 1.3f, 1f);

        scaleUp.setDuration(200);
        scaleUpY.setDuration(200);
        scaleDown.setDuration(300);
        scaleDownY.setDuration(300);
        scaleDown.setInterpolator(new DecelerateInterpolator());
        scaleDownY.setInterpolator(new DecelerateInterpolator());

        ObjectAnimator rotation = ObjectAnimator.ofFloat(shieldView, "rotation", 0f, 15f, -15f, 0f);
        rotation.setDuration(500);

        AnimatorSet upSet = new AnimatorSet();
        upSet.playTogether(scaleUp, scaleUpY);
        AnimatorSet downSet = new AnimatorSet();
        downSet.playTogether(scaleDown, scaleDownY);

        set.play(upSet).before(downSet);
        set.play(rotation).with(upSet);
        set.start();
    }
}
