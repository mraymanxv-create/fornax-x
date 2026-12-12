package com.fornax.app;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Insets;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private FornaxLogoView logoView;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);

        final FrameLayout root = new FrameLayout(this);
        root.setBackground(new SpaceBg());

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(32), dp(40), dp(32), dp(36));
        card.setBackground(new GlassCard(dp(30), dp(1.2f)));

        logoView = new FornaxLogoView(this);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(120), dp(120));
        card.addView(logoView, logoLp);

        TextView title = new TextView(this);
        title.setText("FORNAX");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLetterSpacing(0.28f);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(20);
        card.addView(title, titleLp);

        TextView sub = new TextView(this);
        sub.setText("منصة تخصيص الهاتف");
        sub.setTextColor(0xFF64D2FF);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(8);
        card.addView(sub, subLp);

        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.CENTER;
        cardLp.leftMargin = dp(28);
        cardLp.rightMargin = dp(28);
        root.addView(card, cardLp);

        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                root.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return insets;
            }
        });

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (logoView != null) {
            logoView.startAnim();
        }
    }

    @Override
    protected void onPause() {
        if (logoView != null) {
            logoView.stopAnim();
        }
        super.onPause();
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private static final class SpaceBg extends Drawable {
        private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);

        @Override
        protected void onBoundsChange(Rect b) {
            super.onBoundsChange(b);
            int w = b.width();
            int h = b.height();
            bg.setShader(new LinearGradient(
                    0, 0, w, h,
                    0xFF060A14, 0xFF0C182B,
                    Shader.TileMode.CLAMP));
            glow.setShader(new RadialGradient(
                    w * 0.5f, h * 0.35f, Math.max(w, h) * 0.5f,
                    0x2A64D2FF, 0x0064D2FF,
                    Shader.TileMode.CLAMP));
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            c.drawRect(b, bg);
            c.drawRect(b, glow);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    private static final class GlassCard extends Drawable {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float r;
        private final float stroke;

        GlassCard(float r, float stroke) {
            this.r = r;
            this.stroke = stroke;
            fill.setStyle(Paint.Style.FILL);
            fill.setColor(0x18FFFFFF);
            border.setStyle(Paint.Style.STROKE);
            border.setStrokeWidth(stroke);
        }

        @Override
        protected void onBoundsChange(Rect b) {
            super.onBoundsChange(b);
            float p = stroke / 2f;
            rect.set(b.left + p, b.top + p, b.right - p, b.bottom - p);
            border.setShader(new LinearGradient(
                    b.left, b.top, b.right, b.bottom,
                    0x77FFFFFF, 0x3364D2FF,
                    Shader.TileMode.CLAMP));
        }

        @Override
        public void draw(Canvas c) {
            c.drawRoundRect(rect, r, r, fill);
            c.drawRoundRect(rect, r, r, border);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static final class FornaxLogoView extends View {
        private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint orbitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF orbitRect = new RectF();
        private final float d;
        private float phase = 0f;
        private ValueAnimator anim;

        FornaxLogoView(Context ctx) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;

            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(4.2f * d);

            orbitPaint.setStyle(Paint.Style.STROKE);
            orbitPaint.setColor(0xFF64D2FF);
            orbitPaint.setStrokeWidth(2.8f * d);
            orbitPaint.setStrokeCap(Paint.Cap.ROUND);
        }

        void startAnim() {
            if (anim != null && anim.isRunning()) {
                return;
            }
            anim = ValueAnimator.ofFloat(0f, 360f);
            anim.setDuration(7000);
            anim.setRepeatCount(ValueAnimator.INFINITE);
            anim.setInterpolator(new LinearInterpolator());
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator a) {
                    phase = (Float) a.getAnimatedValue();
                    invalidate();
                }
            });
            anim.start();
        }

        void stopAnim() {
            if (anim != null) {
                anim.cancel();
                anim = null;
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            float cx = w / 2f;
            float cy = h / 2f;
            haloPaint.setShader(new RadialGradient(
                    cx, cy, 48f * d,
                    0x4464D2FF, 0x0064D2FF,
                    Shader.TileMode.CLAMP));
            ringPaint.setShader(new LinearGradient(
                    cx, cy - 26f * d, cx, cy + 26f * d,
                    0xFFFFFFFF, 0xFF64D2FF,
                    Shader.TileMode.CLAMP));
            orbitRect.set(cx - 46f * d, cy - 17f * d, cx + 46f * d, cy + 17f * d);
        }

        @Override
        protected void onDraw(Canvas c) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;

            c.drawCircle(cx, cy, 48f * d, haloPaint);
            c.drawCircle(cx, cy, 26f * d, ringPaint);

            c.save();
            c.rotate(-32f + phase * 0.1f * 0f - 0f, cx, cy);
            c.drawArc(orbitRect, phase, 130f, false, orbitPaint);
            c.drawArc(orbitRect, phase + 185f, 115f, false, orbitPaint);
            c.restore();
        }
    }
}
