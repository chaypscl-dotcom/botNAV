package com.example.foodsaver;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class PieChartView extends View {

    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private RectF rectF = new RectF();
    private List<PieEntry> entries = new ArrayList<>();

    public static class PieEntry {
        String label;
        float value;
        int color;

        public PieEntry(String label, float value, int color) {
            this.label = label;
            this.value = value;
            this.color = color;
        }
    }

    public PieChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        paint.setStyle(Paint.Style.FILL);
    }

    public void setEntries(List<PieEntry> entries) {
        this.entries = entries;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (entries.isEmpty()) return;

        float totalValue = 0;
        for (PieEntry entry : entries) {
            totalValue += entry.value;
        }

        if (totalValue == 0) return;

        float width = getWidth();
        float height = getHeight();
        float radius = Math.min(width, height) / 2 * 0.85f;
        rectF.set(width / 2 - radius, height / 2 - radius, width / 2 + radius, height / 2 + radius);

        float startAngle = -90; // Start from top
        for (PieEntry entry : entries) {
            float sweepAngle = (entry.value / totalValue) * 360f;
            paint.setColor(entry.color);
            canvas.drawArc(rectF, startAngle, sweepAngle, true, paint);
            
            // Draw text labels inside slices if needed, but the user image shows them outside or in a legend.
            // For simplicity and matching the user image, we'll rely on the legend next to it.
            
            startAngle += sweepAngle;
        }
    }
}
