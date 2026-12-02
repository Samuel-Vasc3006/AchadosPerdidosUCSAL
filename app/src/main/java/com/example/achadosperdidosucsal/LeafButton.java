package com.example.achadosperdidosucsal;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatButton;

public class LeafButton extends AppCompatButton {
    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint veinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path clipPath = new Path();
    private float shineX = -300f;
    private ValueAnimator animator;

    public LeafButton(Context context) {
        super(context);
        init();
    }

    public LeafButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public LeafButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setBackgroundColor(android.graphics.Color.TRANSPARENT);
        setAllCaps(false);
        setPadding(getPaddingLeft(), getPaddingTop(), getPaddingRight(), getPaddingBottom());
        veinPaint.setColor(0x2FFFFFFF);
        veinPaint.setStrokeWidth(dp(1f));
        veinPaint.setStyle(Paint.Style.STROKE);
        setStateListAnimator(null);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startShine();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }

    private void startShine() {
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(-0.55f, 1.55f);
        animator.setDuration(2600);
        animator.setStartDelay(450);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.RESTART);
        animator.addUpdateListener(a -> {
            float progress = (float) a.getAnimatedValue();
            shineX = progress * getWidth();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        rect.set(0, 0, w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float radius = dp(16f);
        int save = canvas.save();
        clipPath.reset();
        clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
        canvas.clipPath(clipPath);

        int top = isPressed() ? 0xFF315F25 : 0xFF5BA83B;
        int bottom = isPressed() ? 0xFF42782F : 0xFF347827;
        basePaint.setShader(new LinearGradient(0, 0, getWidth(), getHeight(), top, bottom, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect, radius, radius, basePaint);

        float step = dp(20f);
        for (float x = -getHeight(); x < getWidth() + getHeight(); x += step) {
            canvas.drawLine(x, getHeight(), x + getHeight(), 0, veinPaint);
        }
        veinPaint.setAlpha(32);
        canvas.drawLine(0, getHeight() * 0.72f, getWidth(), getHeight() * 0.28f, veinPaint);
        veinPaint.setAlpha(47);

        float shineWidth = Math.max(dp(70f), getWidth() * 0.22f);
        shinePaint.setShader(new LinearGradient(
                shineX - shineWidth,
                0,
                shineX + shineWidth,
                getHeight(),
                new int[]{0x00FFFFFF, 0x18FFFFFF, 0x65FFFFFF, 0x18FFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.28f, 0.5f, 0.72f, 1f},
                Shader.TileMode.CLAMP));
        canvas.drawRect(shineX - shineWidth, 0, shineX + shineWidth, getHeight(), shinePaint);

        canvas.restoreToCount(save);
        super.onDraw(canvas);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
