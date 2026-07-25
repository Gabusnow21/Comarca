package com.gabus.dev.comarca.ui.components;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class ManaParticleView extends View {

    private static final int MAX_PARTICLES = 30;
    private static final long PARTICLE_LIFETIME = 1200;

    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();
    private boolean isActive = false;

    public ManaParticleView(Context context) {
        super(context);
        init();
    }

    public ManaParticleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ManaParticleView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        particlePaint.setStyle(Paint.Style.FILL);
        particlePaint.setColor(Color.parseColor("#4a9bd9"));

        glowPaint.setStyle(Paint.Style.FILL);
        glowPaint.setColor(Color.parseColor("#4a9bd9"));
        glowPaint.setAlpha(60);

        setWillNotDraw(false);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        for (Particle p : particles) {
            float progress = p.getProgress();
            int alpha = (int) (255 * (1f - progress) * p.alpha);
            float radius = p.radius * (1f - progress * 0.5f);

            glowPaint.setAlpha(alpha / 3);
            canvas.drawCircle(p.x, p.y, radius * 2f, glowPaint);

            particlePaint.setAlpha(alpha);
            canvas.drawCircle(p.x, p.y, radius, particlePaint);
        }
    }

    public void emitParticles(float cx, float cy, int count) {
        isActive = true;

        for (int i = 0; i < Math.min(count, MAX_PARTICLES - particles.size()); i++) {
            Particle p = new Particle();
            p.x = cx;
            p.y = cy;
            p.targetX = cx + (random.nextFloat() - 0.5f) * 200f;
            p.targetY = cy - random.nextFloat() * 150f - 30f;
            p.radius = 3f + random.nextFloat() * 4f;
            p.alpha = 0.6f + random.nextFloat() * 0.4f;
            p.lifetime = PARTICLE_LIFETIME + random.nextLong(400);
            p.startTime = System.currentTimeMillis();
            particles.add(p);
        }

        if (!isAnimating()) {
            startAnimation();
        }
    }

    public void emitBurst(float cx, float cy) {
        emitParticles(cx, cy, 20);
    }

    public void emitStream(float cx, float cy) {
        emitParticles(cx, cy, 8);
    }

    private boolean isAnimating() {
        return getTag() != null && getTag().equals("animating");
    }

    private void startAnimation() {
        setTag("animating");

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(PARTICLE_LIFETIME + 500);
        animator.setInterpolator(new DecelerateInterpolator());

        animator.addUpdateListener(animation -> {
            updateParticles();
            invalidate();
        });

        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                setTag(null);
                Iterator<Particle> it = particles.iterator();
                while (it.hasNext()) {
                    if (it.next().isFinished()) {
                        it.remove();
                    }
                }
                if (!particles.isEmpty()) {
                    startAnimation();
                } else {
                    isActive = false;
                }
            }
        });

        animator.start();
    }

    private void updateParticles() {
        long now = System.currentTimeMillis();
        Iterator<Particle> it = particles.iterator();

        while (it.hasNext()) {
            Particle p = it.next();
            float progress = (now - p.startTime) / (float) p.lifetime;
            p.setProgress(Math.min(1f, progress));
            p.x = p.x + (p.targetX - p.x) * 0.06f;
            p.y = p.y + (p.targetY - p.y) * 0.06f;

            if (p.isFinished()) {
                it.remove();
            }
        }
    }

    public boolean isActive() {
        return isActive;
    }

    private static class Particle {
        float x, y;
        float targetX, targetY;
        float radius;
        float alpha;
        long lifetime;
        long startTime;
        private float progress;

        float getProgress() {
            return progress;
        }

        void setProgress(float progress) {
            this.progress = progress;
        }

        boolean isFinished() {
            return (System.currentTimeMillis() - startTime) >= lifetime;
        }
    }
}
