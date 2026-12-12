package com.fornax.app;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.Toast;

public class MainActivity extends Activity {
    private HomeView homeView;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);

        homeView = new HomeView(this, new HomeView.OnPick() {
            @Override
            public void onPick(int index, String label) {
                Toast.makeText(MainActivity.this, "قريباً: " + label, Toast.LENGTH_SHORT).show();
            }
        });

        homeView.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                homeView.setInsets(bars.top, bars.bottom);
                return insets;
            }
        });

        setContentView(homeView);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (homeView != null) {
            homeView.startLoop();
        }
    }

    @Override
    protected void onPause() {
        if (homeView != null) {
            homeView.stopLoop();
        }
        super.onPause();
    }

    private static final class HomeView extends View {
        interface OnPick {
            void onPick(int index, String label);
        }

        private static final String[] LABELS = {"الودجات", "التأثيرات", "الأنيميشن", "المظهر"};

        private final OnPick listener;
        private final float d;
        private final int touchSlop;

        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bgGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint logoRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint logoOrbitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint logoGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final Paint phoneFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint phoneBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint phonePunchPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint previewGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint previewStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint previewAccentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final Paint capGlassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint capActivePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint capBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint capGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF logoOrbitRect = new RectF();
        private final RectF phoneRect = new RectF();
        private final RectF capRect = new RectF();
        private final RectF tmpRect = new RectF();
        private final Path path = new Path();

        private int topInset = 0;
        private int bottomInset = 0;

        private float scrollPos = 1f;
        private float downX = 0f;
        private float lastX = 0f;
        private boolean dragging = false;
        private float animPhase = 0f;

        private ValueAnimator loopAnim;
        private ValueAnimator snapAnim;

        HomeView(Context ctx, OnPick listener) {
            super(ctx);
            this.listener = listener;
            this.d = ctx.getResources().getDisplayMetrics().density;
            this.touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();

            titlePaint.setColor(0xFFFFFFFF);
            titlePaint.setTextSize(18f * d);
            titlePaint.setTypeface(Typeface.DEFAULT_BOLD);
            titlePaint.setLetterSpacing(0.20f);

            logoRingPaint.setStyle(Paint.Style.STROKE);
            logoRingPaint.setStrokeWidth(2.2f * d);

            logoOrbitPaint.setStyle(Paint.Style.STROKE);
            logoOrbitPaint.setColor(0xFF64D2FF);
            logoOrbitPaint.setStrokeWidth(1.5f * d);
            logoOrbitPaint.setStrokeCap(Paint.Cap.ROUND);

            phoneFillPaint.setStyle(Paint.Style.FILL);
            phoneFillPaint.setColor(0x14FFFFFF);

            phoneBorderPaint.setStyle(Paint.Style.STROKE);
            phoneBorderPaint.setStrokeWidth(1.3f * d);

            phonePunchPaint.setStyle(Paint.Style.FILL);
            phonePunchPaint.setColor(0x99FFFFFF);

            previewGlowPaint.setStyle(Paint.Style.STROKE);
            previewGlowPaint.setStrokeCap(Paint.Cap.ROUND);

            previewStrokePaint.setStyle(Paint.Style.STROKE);
            previewStrokePaint.setStrokeWidth(1.8f * d);
            previewStrokePaint.setStrokeCap(Paint.Cap.ROUND);
            previewStrokePaint.setStrokeJoin(Paint.Join.ROUND);

            previewAccentPaint.setStyle(Paint.Style.FILL);

            capGlassPaint.setStyle(Paint.Style.FILL);
            capActivePaint.setStyle(Paint.Style.FILL);
            capBorderPaint.setStyle(Paint.Style.STROKE);
            capBorderPaint.setStrokeWidth(1.2f * d);
            capGlowPaint.setStyle(Paint.Style.FILL);

            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeWidth(2.0f * d);
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeJoin(Paint.Join.ROUND);

            labelPaint.setTextSize(14f * d);
            labelPaint.setTypeface(Typeface.DEFAULT_BOLD);
            labelPaint.setTextAlign(Paint.Align.CENTER);
        }

        void setInsets(int top, int bottom) {
            this.topInset = top;
            this.bottomInset = bottom;
            updateLayoutMetrics(getWidth(), getHeight());
            invalidate();
        }

        void startLoop() {
            if (loopAnim != null && loopAnim.isRunning()) {
                return;
            }
            loopAnim = ValueAnimator.ofFloat(0f, 360f);
            loopAnim.setDuration(7500);
            loopAnim.setRepeatCount(ValueAnimator.INFINITE);
            loopAnim.setInterpolator(new LinearInterpolator());
            loopAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator a) {
                    animPhase = (Float) a.getAnimatedValue();
                    invalidate();
                }
            });
            loopAnim.start();
        }

        void stopLoop() {
            if (loopAnim != null) {
                loopAnim.cancel();
                loopAnim = null;
            }
        }

        private void snapTo(int target) {
            int clamped = Math.max(0, Math.min(LABELS.length - 1, target));
            if (snapAnim != null) {
                snapAnim.cancel();
            }
            snapAnim = ValueAnimator.ofFloat(scrollPos, (float) clamped);
            snapAnim.setDuration(260);
            snapAnim.setInterpolator(new DecelerateInterpolator());
            snapAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator a) {
                    scrollPos = (Float) a.getAnimatedValue();
                    invalidate();
                }
            });
            snapAnim.start();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            updateLayoutMetrics(w, h);
        }

        private void updateLayoutMetrics(int w, int h) {
            if (w <= 0 || h <= 0) {
                return;
            }
            bgPaint.setShader(new LinearGradient(
                    0, 0, w, h,
                    0xFF050A14, 0xFF0C2236,
                    Shader.TileMode.CLAMP));
            bgGlowPaint.setShader(new RadialGradient(
                    w * 0.72f, h * 0.22f, Math.max(w, h) * 0.55f,
                    0x2A64D2FF, 0x0064D2FF,
                    Shader.TileMode.CLAMP));

            float topY = topInset + 22f * d;
            float logoCx = 36f * d;
            float logoCy = topY + 14f * d;
            logoGlowPaint.setShader(new RadialGradient(
                    logoCx, logoCy, 22f * d,
                    0x4464D2FF, 0x0064D2FF,
                    Shader.TileMode.CLAMP));
            logoRingPaint.setShader(new LinearGradient(
                    logoCx, logoCy - 11f * d, logoCx, logoCy + 11f * d,
                    0xFFFFFFFF, 0xFF64D2FF,
                    Shader.TileMode.CLAMP));
            logoOrbitRect.set(logoCx - 19f * d, logoCy - 7.5f * d, logoCx + 19f * d, logoCy + 7.5f * d);

            float carouselCenterY = h - bottomInset - 118f * d;
            float previewTop = topY + 52f * d;
            float previewBottom = carouselCenterY - 96f * d;
            float previewH = Math.max(140f * d, previewBottom - previewTop);
            float previewW = Math.min(w * 0.48f, previewH * 0.52f);
            previewH = previewW / 0.52f;
            float pcx = w / 2f;
            float pcy = (previewTop + previewBottom) / 2f;
            phoneRect.set(pcx - previewW / 2f, pcy - previewH / 2f, pcx + previewW / 2f, pcy + previewH / 2f);

            phoneBorderPaint.setShader(new LinearGradient(
                    phoneRect.left, phoneRect.top, phoneRect.right, phoneRect.bottom,
                    0x66FFFFFF, 0x2264D2FF,
                    Shader.TileMode.CLAMP));

            float capW = 92f * d;
            float capH = 148f * d;
            capRect.set(-capW / 2f, -capH / 2f, capW / 2f, capH / 2f);
            capActivePaint.setShader(new LinearGradient(
                    0, -capH / 2f, 0, capH / 2f,
                    0xFF7BE0FF, 0xFF2FA5E6,
                    Shader.TileMode.CLAMP));
            capGlowPaint.setShader(new RadialGradient(
                    0, 0, 82f * d,
                    0x5564D2FF, 0x0064D2FF,
                    Shader.TileMode.CLAMP));
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            float w = getWidth();
            float h = getHeight();
            float carouselY = h - bottomInset - 118f * d;
            float stepPx = Math.max(88f * d, w * 0.25f);

            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (snapAnim != null) {
                        snapAnim.cancel();
                    }
                    downX = e.getX();
                    lastX = downX;
                    dragging = false;
                    return true;

                case MotionEvent.ACTION_MOVE:
                    float x = e.getX();
                    if (!dragging && Math.abs(x - downX) > touchSlop) {
                        dragging = true;
                    }
                    if (dragging) {
                        float dx = x - lastX;
                        scrollPos -= dx / stepPx;
                        scrollPos = Math.max(-0.35f, Math.min(LABELS.length - 0.65f, scrollPos));
                        invalidate();
                    }
                    lastX = x;
                    return true;

                case MotionEvent.ACTION_UP:
                    if (dragging) {
                        snapTo(Math.round(scrollPos));
                    } else if (Math.abs(e.getY() - carouselY) < 95f * d) {
                        int best = Math.round(scrollPos);
                        float bestDist = Float.MAX_VALUE;
                        for (int i = 0; i < LABELS.length; i++) {
                            float cx = w / 2f + (i - scrollPos) * stepPx;
                            float dist = Math.abs(e.getX() - cx);
                            if (dist < bestDist) {
                                bestDist = dist;
                                best = i;
                            }
                        }
                        if (bestDist < 62f * d) {
                            if (best == Math.round(scrollPos)) {
                                if (listener != null) {
                                    listener.onPick(best, LABELS[best]);
                                }
                            } else {
                                snapTo(best);
                            }
                        }
                    }
                    dragging = false;
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    snapTo(Math.round(scrollPos));
                    dragging = false;
                    return true;
            }
            return super.onTouchEvent(e);
        }

        @Override
        protected void onDraw(Canvas c) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }

            c.drawRect(0, 0, w, h, bgPaint);
            c.drawRect(0, 0, w, h, bgGlowPaint);

            drawHeader(c);
            drawPhonePreview(c);
            drawCarousel(c, w, h);
        }

        private void drawHeader(Canvas c) {
            float topY = topInset + 22f * d;
            float cx = 36f * d;
            float cy = topY + 14f * d;

            c.drawCircle(cx, cy, 22f * d, logoGlowPaint);
            c.drawCircle(cx, cy, 11f * d, logoRingPaint);

            c.save();
            c.rotate(-30f, cx, cy);
            c.drawArc(logoOrbitRect, animPhase, 130f, false, logoOrbitPaint);
            c.drawArc(logoOrbitRect, animPhase + 185f, 115f, false, logoOrbitPaint);
            c.restore();

            float textY = cy - (titlePaint.descent() + titlePaint.ascent()) / 2f;
            c.drawText("FORNAX", cx + 26f * d, textY, titlePaint);
        }

        private void drawPhonePreview(Canvas c) {
            float r = 24f * d;
            c.drawRoundRect(phoneRect, r, r, phoneFillPaint);
            c.drawRoundRect(phoneRect, r, r, phoneBorderPaint);

            float pcx = phoneRect.centerX();
            float pcy = phoneRect.centerY();
            c.drawCircle(pcx, phoneRect.top + 12f * d, 3.2f * d, phonePunchPaint);

            int active = Math.max(0, Math.min(LABELS.length - 1, Math.round(scrollPos)));
            float pulse = 0.5f + 0.5f * (float) Math.sin(Math.toRadians(animPhase * 2f));

            if (active == 0) {
                // Widgets preview inside mini phone
                previewStrokePaint.setColor(0xAAFFFFFF);
                previewAccentPaint.setColor(0x5564D2FF);
                float pad = 16f * d;
                tmpRect.set(phoneRect.left + pad, phoneRect.top + 30f * d,
                        phoneRect.right - pad, phoneRect.top + 82f * d);
                c.drawRoundRect(tmpRect, 12f * d, 12f * d, previewAccentPaint);
                c.drawRoundRect(tmpRect, 12f * d, 12f * d, previewStrokePaint);

                float halfW = (phoneRect.width() - pad * 2f - 8f * d) / 2f;
                tmpRect.set(phoneRect.left + pad, phoneRect.top + 92f * d,
                        phoneRect.left + pad + halfW, phoneRect.top + 136f * d);
                c.drawRoundRect(tmpRect, 10f * d, 10f * d, previewStrokePaint);

                tmpRect.offset(halfW + 8f * d, 0);
                c.drawRoundRect(tmpRect, 10f * d, 10f * d, previewAccentPaint);
            } else if (active == 1) {
                // Glowing edge effect preview
                int glowAlpha = Math.round((0.45f + 0.45f * pulse) * 255);
                previewGlowPaint.setColor((glowAlpha << 24) | 0x64D2FF);
                previewGlowPaint.setStrokeWidth((2.5f + 2.5f * pulse) * d);
                tmpRect.set(phoneRect.left + 3f * d, phoneRect.top + 3f * d,
                        phoneRect.right - 3f * d, phoneRect.bottom - 3f * d);
                c.drawRoundRect(tmpRect, 21f * d, 21f * d, previewGlowPaint);

                previewStrokePaint.setColor(0xCCFFFFFF);
                c.drawCircle(pcx, pcy, (18f + 5f * pulse) * d, previewStrokePaint);
            } else if (active == 2) {
                // Orbital animations preview
                previewStrokePaint.setColor(0xFF64D2FF);
                for (int k = 0; k < 2; k++) {
                    c.save();
                    c.rotate(animPhase + k * 90f, pcx, pcy);
                    tmpRect.set(pcx - 32f * d, pcy - 14f * d, pcx + 32f * d, pcy + 14f * d);
                    c.drawArc(tmpRect, 0f, 220f, false, previewStrokePaint);
                    c.restore();
                }
                previewAccentPaint.setColor(0xFFFFFFFF);
                c.drawCircle(pcx, pcy, 5f * d, previewAccentPaint);
            } else {
                // Theme two-color preview
                previewAccentPaint.setColor(0xCCFFFFFF);
                c.drawCircle(pcx - 10f * d, pcy, 18f * d, previewAccentPaint);
                previewAccentPaint.setColor(0xCC64D2FF);
                c.drawCircle(pcx + 10f * d, pcy, 18f * d, previewAccentPaint);
            }
        }

        private void drawCarousel(Canvas c, int w, int h) {
            float cy = h - bottomInset - 118f * d;
            float stepPx = Math.max(88f * d, w * 0.25f);

            int[] order = {0, 1, 2, 3};
            for (int i = 0; i < order.length - 1; i++) {
                for (int j = i + 1; j < order.length; j++) {
                    if (Math.abs(order[i] - scrollPos) < Math.abs(order[j] - scrollPos)) {
                        int t = order[i];
                        order[i] = order[j];
                        order[j] = t;
                    }
                }
            }

            for (int idx : order) {
                float dist = Math.abs(idx - scrollPos);
                float focus = Math.max(0f, 1f - dist);
                float scale = 0.78f + 0.22f * focus;
                float cx = w / 2f + (idx - scrollPos) * stepPx;

                c.save();
                c.translate(cx, cy);
                c.scale(scale, scale);

                if (focus > 0.05f) {
                    capGlowPaint.setAlpha(Math.round(focus * 255));
                    c.drawCircle(0, 0, 82f * d, capGlowPaint);
                }

                float r = 24f * d;
                int glassAlpha = Math.round((0.10f + 0.10f * (1f - focus)) * 255);
                capGlassPaint.setColor((glassAlpha << 24) | 0xFFFFFF);
                c.drawRoundRect(capRect, r, r, capGlassPaint);

                if (focus > 0.02f) {
                    capActivePaint.setAlpha(Math.round(focus * 235));
                    c.drawRoundRect(capRect, r, r, capActivePaint);
                }

                int borderAlpha = Math.round((0.28f + 0.55f * focus) * 255);
                capBorderPaint.setColor((borderAlpha << 24) | 0xFFFFFF);
                c.drawRoundRect(capRect, r, r, capBorderPaint);

                int contentColor = focus > 0.5f ? 0xFF061524 : 0xCCFFFFFF;
                iconPaint.setColor(contentColor);
                labelPaint.setColor(contentColor);

                drawSectionIcon(c, idx, -18f * d);
                c.drawText(LABELS[idx], 0, 38f * d, labelPaint);

                c.restore();
            }
        }

        private void drawSectionIcon(Canvas c, int idx, float iy) {
            if (idx == 0) {
                // Widgets: 4 rounded squares
                float s = 8.5f * d;
                float g = 3f * d;
                tmpRect.set(-s - g / 2f, iy - s - g / 2f, -g / 2f, iy - g / 2f);
                c.drawRoundRect(tmpRect, 2.5f * d, 2.5f * d, iconPaint);
                tmpRect.set(g / 2f, iy - s - g / 2f, s + g / 2f, iy - g / 2f);
                c.drawRoundRect(tmpRect, 2.5f * d, 2.5f * d, iconPaint);
                tmpRect.set(-s - g / 2f, iy + g / 2f, -g / 2f, iy + s + g / 2f);
                c.drawRoundRect(tmpRect, 2.5f * d, 2.5f * d, iconPaint);
                tmpRect.set(g / 2f, iy + g / 2f, s + g / 2f, iy + s + g / 2f);
                c.drawRoundRect(tmpRect, 2.5f * d, 2.5f * d, iconPaint);
            } else if (idx == 1) {
                // Effects: 4-point star
                path.reset();
                float rOuter = 11f * d;
                float rInner = 3.5f * d;
                path.moveTo(0, iy - rOuter);
                path.lineTo(rInner, iy - rInner);
                path.lineTo(rOuter, iy);
                path.lineTo(rInner, iy + rInner);
                path.lineTo(0, iy + rOuter);
                path.lineTo(-rInner, iy + rInner);
                path.lineTo(-rOuter, iy);
                path.lineTo(-rInner, iy - rInner);
                path.close();
                c.drawPath(path, iconPaint);
            } else if (idx == 2) {
                // Animations: smooth wave curve
                path.reset();
                path.moveTo(-11f * d, iy + 2f * d);
                path.cubicTo(-4f * d, iy - 12f * d, 4f * d, iy + 12f * d, 11f * d, iy - 2f * d);
                c.drawPath(path, iconPaint);
            } else {
                // Theme: dual circles
                c.drawCircle(-4f * d, iy, 7.5f * d, iconPaint);
                c.drawCircle(4f * d, iy, 7.5f * d, iconPaint);
            }
        }
    }
}
