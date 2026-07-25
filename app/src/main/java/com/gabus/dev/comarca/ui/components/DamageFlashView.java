package com.gabus.dev.comarca.ui.components;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateInterpolator;

public class DamageFlashView extends View {

    private final Paint flashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint overlayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean isFlashing = false;
    private float flashAlpha = 0f;
    private float shakeOffset = 0f;
    private int flashColor = Color.RED;

    public DamageFlashView(Context context) {
        super(context);
        init();
    }

    public DamageFlashView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public DamageFlashView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        flashPaint.setStyle(Paint.Style.FILL);
        flashPaint.setColor(flashColor);

        overlayPaint.setStyle(Paint.Style.FILL);
        overlayPaint.setColor(Color.parseColor("#ffffff"));
        overlayPaint.setAlpha(0);

        setWillNotDraw(false);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (isFlashing && flashAlpha > 0f) {
            int w = getWidth();
            int h = getHeight();

            flashPaint.setAlpha((int) (flashAlpha * 120));
            canvas.drawRect(0, 0, w, h, flashPaint);

            overlayPaint.setAlpha((int) (flashAlpha * 80));
            canvas.drawRect(0, 0, w, h / 3f, overlayPaint);
        }
    }

    public void flashDamage() {
        if (isFlashing) return;
        isFlashing = true;

        ValueAnimator animator = ValueAnimator.ofFloat(1f, 0f);
        animator.setDuration(500);
        animator.setInterpolator(new AccelerateInterpolator());

        animator.addUpdateListener(animation -> {
            flashAlpha = (float) animation.getAnimatedValue();
            invalidate();
        });

        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                isFlashing = false;
                flashAlpha = 0f;
                invalidate();
            }
        });

        animator.start();
    }

    public void flashDamageWithColor(int color) {
        this.flashColor = color;
        flashPaint.setColor(color);
        flashDamage();
    }

    public void flashHeal() {
        flashDamageWithColor(Color.parseColor("#40c040"));
    }

    public void flashMana() {
        flashDamageWithColor(Color.parseColor("#4a9bd9"));
    }

    public void setFlashColor(int color) {
        this.flashColor = color;
        flashPaint.setColor(color);
    }
}
