package com.ciphervault;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private TextView tvTitle, tvSubtitle, tvTagline;
    private View ivLogo, glowRing, glowRing2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        tvTitle    = findViewById(R.id.tv_splash_title);
        tvSubtitle = findViewById(R.id.tv_splash_subtitle);
        tvTagline  = findViewById(R.id.tv_splash_tagline);
        ivLogo     = findViewById(R.id.iv_splash_logo);
        glowRing   = findViewById(R.id.glow_ring);
        glowRing2  = findViewById(R.id.glow_ring2);

        startSplashAnimation();
    }

    private void startSplashAnimation() {
        // Initial state
        tvTitle.setAlpha(0f);
        tvSubtitle.setAlpha(0f);
        tvTagline.setAlpha(0f);
        ivLogo.setAlpha(0f);
        ivLogo.setScaleX(0.3f);
        ivLogo.setScaleY(0.3f);
        glowRing.setAlpha(0f);
        glowRing.setScaleX(0.3f);
        glowRing.setScaleY(0.3f);
        glowRing2.setAlpha(0f);

        // Logo explode in
        ObjectAnimator logoAlpha  = ObjectAnimator.ofFloat(ivLogo,  "alpha",  0f, 1f);
        ObjectAnimator logoScaleX = ObjectAnimator.ofFloat(ivLogo,  "scaleX", 0.3f, 1f);
        ObjectAnimator logoScaleY = ObjectAnimator.ofFloat(ivLogo,  "scaleY", 0.3f, 1f);
        logoAlpha.setDuration(600);
        logoScaleX.setDuration(600);
        logoScaleY.setDuration(600);
        logoAlpha.setInterpolator(new DecelerateInterpolator());
        logoScaleX.setInterpolator(new DecelerateInterpolator());
        logoScaleY.setInterpolator(new DecelerateInterpolator());

        AnimatorSet logoSet = new AnimatorSet();
        logoSet.playTogether(logoAlpha, logoScaleX, logoScaleY);
        logoSet.setStartDelay(200);

        // Glow ring expand
        ObjectAnimator ringAlpha = ObjectAnimator.ofFloat(glowRing, "alpha", 0f, 0.6f, 0f);
        ObjectAnimator ringSX    = ObjectAnimator.ofFloat(glowRing, "scaleX", 0.5f, 1.8f);
        ObjectAnimator ringSY    = ObjectAnimator.ofFloat(glowRing, "scaleY", 0.5f, 1.8f);
        ringAlpha.setDuration(1200);
        ringSX.setDuration(1200);
        ringSY.setDuration(1200);

        AnimatorSet ringSet = new AnimatorSet();
        ringSet.playTogether(ringAlpha, ringSX, ringSY);
        ringSet.setStartDelay(400);

        // Second ring with delay
        ObjectAnimator ring2Alpha = ObjectAnimator.ofFloat(glowRing2, "alpha", 0f, 0.3f, 0f);
        ObjectAnimator ring2SX    = ObjectAnimator.ofFloat(glowRing2, "scaleX", 0.3f, 2.2f);
        ObjectAnimator ring2SY    = ObjectAnimator.ofFloat(glowRing2, "scaleY", 0.3f, 2.2f);
        ring2Alpha.setDuration(1400);
        ring2SX.setDuration(1400);
        ring2SY.setDuration(1400);

        AnimatorSet ring2Set = new AnimatorSet();
        ring2Set.playTogether(ring2Alpha, ring2SX, ring2SY);
        ring2Set.setStartDelay(600);

        // Title fade in
        ObjectAnimator titleAnim = ObjectAnimator.ofFloat(tvTitle, "alpha", 0f, 1f);
        titleAnim.setDuration(500);
        titleAnim.setStartDelay(900);
        ObjectAnimator titleTransY = ObjectAnimator.ofFloat(tvTitle, "translationY", 30f, 0f);
        titleTransY.setDuration(500);
        titleTransY.setStartDelay(900);
        titleTransY.setInterpolator(new DecelerateInterpolator());

        // Subtitle fade in
        ObjectAnimator subtitleAnim = ObjectAnimator.ofFloat(tvSubtitle, "alpha", 0f, 1f);
        subtitleAnim.setDuration(400);
        subtitleAnim.setStartDelay(1100);

        // Tagline fade in
        ObjectAnimator taglineAnim = ObjectAnimator.ofFloat(tvTagline, "alpha", 0f, 1f);
        taglineAnim.setDuration(400);
        taglineAnim.setStartDelay(1350);

        // Pulsing logo after load
        ValueAnimator logoPulse = ValueAnimator.ofFloat(1f, 1.06f, 1f);
        logoPulse.setDuration(2000);
        logoPulse.setRepeatCount(1);
        logoPulse.setStartDelay(800);
        logoPulse.addUpdateListener(a -> {
            float v = (float) a.getAnimatedValue();
            ivLogo.setScaleX(v);
            ivLogo.setScaleY(v);
        });

        AnimatorSet fullSet = new AnimatorSet();
        fullSet.playTogether(logoSet, ringSet, ring2Set, titleAnim, titleTransY,
                             subtitleAnim, taglineAnim, logoPulse);
        fullSet.start();

        // Navigate to main after delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2800);
    }
}
