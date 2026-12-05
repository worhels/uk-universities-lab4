package com.example.ukuniversities.ui.list;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

/** Small custom directory glyph for empty and no-match states. */
public final class EmptyStateGraphic extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float density;

    public EmptyStateGraphic(Context context) {
        this(context, null);
    }

    public EmptyStateGraphic(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        setContentDescription("Directory search illustration");
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float unit = density;
        paint.setShader(new RadialGradient(cx, cy, 38 * unit,
                new int[]{0x38FF9252, 0x00FF9252}, null, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, 38 * unit, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.2f * unit);
        paint.setColor(0x99FF9252);
        canvas.drawCircle(cx - 4 * unit, cy - 3 * unit, 13 * unit, paint);
        canvas.drawLine(cx + 5 * unit, cy + 6 * unit, cx + 17 * unit, cy + 18 * unit, paint);
        paint.setStrokeWidth(0.7f * unit);
        paint.setColor(0x66353B43);
        for (int i = -2; i <= 2; i++) {
            canvas.drawLine(cx - 8 * unit, cy + i * 4 * unit,
                    cx + 1 * unit, cy + i * 4 * unit, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFF9252);
        canvas.drawCircle(cx - 4 * unit, cy - 3 * unit, 1.5f * unit, paint);
    }
}
