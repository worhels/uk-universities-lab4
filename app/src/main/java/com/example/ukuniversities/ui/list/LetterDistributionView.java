package com.example.ukuniversities.ui.list;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.ukuniversities.R;
import com.example.ukuniversities.model.local.UniversityEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Draws the real A–Z distribution from the current Room snapshot. */
public final class LetterDistributionView extends View {
    private final Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bars = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labels = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] counts = new int[26];
    private int total;
    private float density;

    public LetterDistributionView(Context context) {
        this(context, null);
    }

    public LetterDistributionView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        grid.setColor(getResources().getColor(R.color.line, context.getTheme()));
        grid.setStrokeWidth(dp(0.7f));
        bars.setStyle(Paint.Style.FILL);
        labels.setColor(getResources().getColor(R.color.text_tertiary, context.getTheme()));
        labels.setTextSize(dp(7));
        labels.setTypeface(android.graphics.Typeface.create("monospace", android.graphics.Typeface.NORMAL));
        setContentDescription("University distribution by first letter, A to Z");
    }

    public void setUniversities(@Nullable List<UniversityEntity> universities) {
        Arrays.fill(counts, 0);
        total = universities == null ? 0 : universities.size();
        if (universities != null) {
            for (UniversityEntity university : universities) {
                if (university.name == null) continue;
                String name = university.name.trim();
                if (name.isEmpty()) continue;
                char first = Character.toUpperCase(name.charAt(0));
                if (first >= 'A' && first <= 'Z') counts[first - 'A']++;
            }
        }
        StringBuilder description = new StringBuilder("University count by initial: ");
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] > 0) description.append((char) ('A' + i)).append(' ')
                    .append(counts[i]).append(", ");
        }
        description.append(total).append(" records in Room");
        setContentDescription(description.toString());
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float left = dp(5);
        float right = getWidth() - dp(5);
        float top = dp(7);
        float baseline = getHeight() - dp(13);
        float chartHeight = Math.max(dp(10), baseline - top);
        int max = 0;
        int maxIndex = -1;
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] > max) {
                max = counts[i];
                maxIndex = i;
            }
        }

        for (int row = 0; row < 3; row++) {
            float y = top + chartHeight * row / 2f;
            canvas.drawLine(left, y, right, y, grid);
        }

        float slot = (right - left) / counts.length;
        if (max > 0) {
            float centerX = left + slot * (maxIndex + 0.5f);
            float highestY = baseline - chartHeight * counts[maxIndex] / max;
            glow.setShader(new RadialGradient(centerX, highestY, dp(42),
                    new int[]{0x45FF9252, 0x00FF9252}, null, Shader.TileMode.CLAMP));
            canvas.drawCircle(centerX, highestY, dp(42), glow);
            glow.setShader(null);
        }

        bars.setShader(new LinearGradient(0, top, 0, baseline,
                getResources().getColor(R.color.accent, getContext().getTheme()),
                0x806B3922, Shader.TileMode.CLAMP));
        for (int i = 0; i < counts.length; i++) {
            float centerX = left + slot * (i + 0.5f);
            float height = max == 0 ? 0 : chartHeight * counts[i] / max;
            if (height > 0) {
                float barWidth = Math.min(dp(6), slot * 0.48f);
                canvas.drawRoundRect(new RectF(centerX - barWidth / 2f, baseline - height,
                        centerX + barWidth / 2f, baseline), dp(2), dp(2), bars);
            } else {
                canvas.drawCircle(centerX, baseline - dp(1), dp(0.8f), grid);
            }
            String letter = String.valueOf((char) ('A' + i));
            float textWidth = labels.measureText(letter);
            canvas.drawText(letter, centerX - textWidth / 2f, getHeight() - dp(1), labels);
        }
        bars.setShader(null);
    }

    private float dp(float value) {
        return value * density;
    }
}
