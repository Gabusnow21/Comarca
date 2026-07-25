package com.gabus.dev.comarca.ui.animations;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

public class CombatAnimator {

    public interface AnimationCallback {
        void onAnimationStart();
        void onAnimationEnd();
    }

    public static void animateAttack(View attacker, View target, AnimationCallback callback) {
        float startX = attacker.getTranslationX();
        float startY = attacker.getTranslationY();

        ObjectAnimator moveX = ObjectAnimator.ofFloat(attacker, "translationX",
                startX, startX + 80f);
        ObjectAnimator moveY = ObjectAnimator.ofFloat(attacker, "translationY",
                startY, startY - 30f);

        AnimatorSet moveForward = new AnimatorSet();
        moveForward.playTogether(moveX, moveY);
        moveForward.setDuration(200);
        moveForward.setInterpolator(new AccelerateInterpolator());

        ObjectAnimator returnX = ObjectAnimator.ofFloat(attacker, "translationX",
                startX + 80f, startX);
        ObjectAnimator returnY = ObjectAnimator.ofFloat(attacker, "translationY",
                startY - 30f, startY);

        AnimatorSet moveBack = new AnimatorSet();
        moveBack.playTogether(returnX, returnY);
        moveBack.setDuration(250);
        moveBack.setInterpolator(new DecelerateInterpolator());

        AnimatorSet attack = new AnimatorSet();
        attack.playSequentially(moveForward, moveBack);

        attack.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                if (callback != null) callback.onAnimationStart();
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (callback != null) callback.onAnimationEnd();
            }
        });

        attack.start();
    }

    public static void animateDamageFlash(View target) {
        ObjectAnimator flash = ObjectAnimator.ofFloat(target, "alpha", 1f, 0.3f, 1f);
        flash.setDuration(400);
        flash.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator shakeX = ObjectAnimator.ofFloat(target, "translationX", 0f, -12f, 12f, -8f, 8f, -4f, 4f, 0f);
        shakeX.setDuration(400);

        AnimatorSet damage = new AnimatorSet();
        damage.playTogether(flash, shakeX);
        damage.start();
    }

    public static void animateCardPlay(View cardView, View targetSlot, AnimationCallback callback) {
        float[] startLoc = new float[2];
        float[] endLoc = new float[2];

        int[] startPos = new int[2];
        int[] endPos = new int[2];
        cardView.getLocationOnScreen(startPos);
        targetSlot.getLocationOnScreen(endPos);

        AnimatorSet set = new AnimatorSet();

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(cardView, "scaleX", 1f, 0.6f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(cardView, "scaleY", 1f, 0.8f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(cardView, "alpha", 1f, 0f);
        ObjectAnimator translationX = ObjectAnimator.ofFloat(cardView, "translationX",
                0f, endPos[0] - startPos[0]);
        ObjectAnimator translationY = ObjectAnimator.ofFloat(cardView, "translationY",
                0f, endPos[1] - startPos[1]);

        set.playTogether(scaleX, scaleY, alpha, translationX, translationY);
        set.setDuration(500);
        set.setInterpolator(new AccelerateDecelerateInterpolator());

        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                if (callback != null) callback.onAnimationStart();
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                cardView.setAlpha(1f);
                cardView.setScaleX(1f);
                cardView.setScaleY(1f);
                cardView.setTranslationX(0f);
                cardView.setTranslationY(0f);
                if (callback != null) callback.onAnimationEnd();
            }
        });

        set.start();
    }

    public static void animateEnemyAppear(View enemyView) {
        enemyView.setAlpha(0f);
        enemyView.setScaleX(0.5f);
        enemyView.setScaleY(0.5f);

        ObjectAnimator alpha = ObjectAnimator.ofFloat(enemyView, "alpha", 0f, 1f);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(enemyView, "scaleX", 0.5f, 1.1f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(enemyView, "scaleY", 0.5f, 1.1f, 1f);

        AnimatorSet appear = new AnimatorSet();
        appear.playTogether(alpha, scaleX, scaleY);
        appear.setDuration(600);
        appear.setInterpolator(new OvershootInterpolator(1.2f));
        appear.start();
    }

    public static void animateVictory(View victoryView) {
        victoryView.setAlpha(0f);
        victoryView.setScaleX(0.3f);
        victoryView.setScaleY(0.3f);

        ObjectAnimator alpha = ObjectAnimator.ofFloat(victoryView, "alpha", 0f, 1f);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(victoryView, "scaleX", 0.3f, 1.2f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(victoryView, "scaleY", 0.3f, 1.2f, 1f);

        AnimatorSet victory = new AnimatorSet();
        victory.playTogether(alpha, scaleX, scaleY);
        victory.setDuration(800);
        victory.setInterpolator(new OvershootInterpolator(1.5f));
        victory.start();
    }

    public static void animatePulse(View view, float scaleTo, long duration) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, scaleTo, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, scaleTo, 1f);

        AnimatorSet pulse = new AnimatorSet();
        pulse.playTogether(scaleX, scaleY);
        pulse.setDuration(duration);
        pulse.setInterpolator(new AccelerateDecelerateInterpolator());
        pulse.start();
    }

    public static void animateShake(View view, float distance, long duration) {
        ObjectAnimator shake = ObjectAnimator.ofFloat(view, "translationX",
                0f, distance, -distance, distance * 0.6f, -distance * 0.6f,
                distance * 0.3f, -distance * 0.3f, 0f);
        shake.setDuration(duration);
        shake.setInterpolator(new AccelerateDecelerateInterpolator());
        shake.start();
    }

    public static void animateManaUse(View gemView) {
        AnimatorSet set = new AnimatorSet();

        ObjectAnimator scaleDown = ObjectAnimator.ofFloat(gemView, "scaleX", 1f, 0.5f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(gemView, "scaleY", 1f, 0.5f);
        ObjectAnimator fadeOut = ObjectAnimator.ofFloat(gemView, "alpha", 1f, 0f);

        set.playTogether(scaleDown, scaleDownY, fadeOut);
        set.setDuration(300);
        set.setInterpolator(new AccelerateInterpolator());

        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                gemView.setVisibility(View.INVISIBLE);
            }
        });

        set.start();
    }
}
