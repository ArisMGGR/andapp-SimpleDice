package com.arismggr.simpledice;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Draws a single die face (1-6 pips). Always square. */
public class DieView extends View {

    // Pip positions on a 3x3 grid (column, row), indexed by face value.
    private static final int[][][] PIPS = {
            {},
            {{1, 1}},
            {{0, 0}, {2, 2}},
            {{0, 0}, {1, 1}, {2, 2}},
            {{0, 0}, {2, 0}, {0, 2}, {2, 2}},
            {{0, 0}, {2, 0}, {1, 1}, {0, 2}, {2, 2}},
            {{0, 0}, {2, 0}, {0, 1}, {2, 1}, {0, 2}, {2, 2}},
    };

    private final Paint facePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private int value = 1;

    public DieView(Context context) {
        super(context);
        facePaint.setColor(context.getColor(R.color.die_face));
        edgePaint.setColor(context.getColor(R.color.die_edge));
        edgePaint.setStyle(Paint.Style.STROKE);
        pipPaint.setColor(context.getColor(R.color.die_pip));
        updateDescription();
    }

    public void setValue(int value) {
        this.value = value;
        updateDescription();
        invalidate();
    }

    public int getValue() {
        return value;
    }

    private void updateDescription() {
        setContentDescription(getContext().getString(R.string.die_description, value));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // Draw a square face centred in whatever space the view was given.
        float size = Math.min(getWidth(), getHeight());
        float left = (getWidth() - size) / 2f;
        float top = (getHeight() - size) / 2f;
        float edge = size * 0.04f;
        float corner = size * 0.18f;
        edgePaint.setStrokeWidth(edge);

        rect.set(left + edge, top + edge, left + size - edge, top + size - edge);
        canvas.drawRoundRect(rect, corner, corner, facePaint);
        canvas.drawRoundRect(rect, corner, corner, edgePaint);

        float cell = (size - 2 * edge) / 4f;
        float radius = size * 0.085f;
        for (int[] pip : PIPS[value]) {
            float cx = left + edge + cell * (pip[0] + 1);
            float cy = top + edge + cell * (pip[1] + 1);
            canvas.drawCircle(cx, cy, radius, pipPaint);
        }
    }
}
