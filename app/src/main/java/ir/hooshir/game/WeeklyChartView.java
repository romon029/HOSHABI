package ir.hooshir.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

public class WeeklyChartView extends View {

    private int[] dailyScores = new int[7];
    private String[] dayLabels = {"ش", "ی", "د", "س", "چ", "پ", "ج"};

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public WeeklyChartView(Context context) {
        super(context);
        init();
    }

    public WeeklyChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        barPaint.setColor(0xFF00E5B8);
        barPaint.setStyle(Paint.Style.FILL);

        linePaint.setColor(0xFFFFB020);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(5f);

        dotPaint.setColor(0xFFFFD166);
        dotPaint.setStyle(Paint.Style.FILL);

        labelPaint.setColor(0xFFE2E8F0);
        labelPaint.setTextSize(28f);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        gridPaint.setColor(0xFF22335C);
        gridPaint.setStrokeWidth(2f);
    }

    public void applyStyle(ThemeAndStyleManager.GameThemePalette palette, Typeface tf, float scale) {
        barPaint.setColor(palette.accentColor);
        linePaint.setColor(palette.secondaryAccent);
        dotPaint.setColor(palette.secondaryAccent);
        labelPaint.setColor(palette.textPrimary);
        labelPaint.setTypeface(tf);
        labelPaint.setTextSize(26f * scale);
        gridPaint.setColor(palette.strokeColor);
        invalidate();
    }

    public void setWeeklyData(int[] scores, String[] labels) {
        if (scores != null && scores.length == 7) {
            this.dailyScores = scores;
        }
        if (labels != null && labels.length == 7) {
            this.dayLabels = labels;
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float topPad = 24f;
        float bottomPad = 44f;
        float sidePad = 24f;
        float chartH = Math.max(40f, h - topPad - bottomPad);
        float chartW = Math.max(40f, w - 2 * sidePad);

        canvas.drawLine(sidePad, topPad + chartH, w - sidePad, topPad + chartH, gridPaint);

        int maxVal = 50;
        for (int s : dailyScores) {
            if (s > maxVal) maxVal = s;
        }

        float slotW = chartW / 7f;
        float barW = slotW * 0.45f;
        Path trendPath = new Path();
        float[] centersX = new float[7];
        float[] centersY = new float[7];

        for (int i = 0; i < 7; i++) {
            float cx = sidePad + slotW * i + slotW / 2f;
            float ratio = (float) dailyScores[i] / (float) maxVal;
            float barH = ratio * (chartH - 12f);
            float topY = topPad + chartH - barH;

            RectF rect = new RectF(cx - barW / 2f, topY, cx + barW / 2f, topPad + chartH);
            canvas.drawRoundRect(rect, 12f, 12f, barPaint);

            centersX[i] = cx;
            centersY[i] = Math.min(topY - 6f, topPad + chartH - 8f);

            if (i == 0) {
                trendPath.moveTo(centersX[i], centersY[i]);
            } else {
                trendPath.lineTo(centersX[i], centersY[i]);
            }

            canvas.drawText(dayLabels[i], cx, h - 10f, labelPaint);
        }

        canvas.drawPath(trendPath, linePaint);
        for (int i = 0; i < 7; i++) {
            canvas.drawCircle(centersX[i], centersY[i], 6.5f, dotPaint);
        }
    }
}
