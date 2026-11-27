package ir.hooshir.game;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.util.ArrayList;
import java.util.List;

public class LumosityArenaView extends View {

    public interface OnArenaActionListener {
        void onTileTapped(int index);
        void onBubbleTapped(int id, boolean isTarget);
        void onChoiceCardTapped(int index);
    }

    public static class MovingBubble {
        public final int id;
        public float xNorm; // 0..1
        public float yNorm; // 0..1
        public float vx;
        public float vy;
        public final boolean isTarget;
        public final int color;
        public final String label;
        public boolean tapped = false;
        public boolean wrongFlash = false;

        public MovingBubble(int id, float xNorm, float yNorm, float vx, float vy,
                            boolean isTarget, int color, String label) {
            this.id = id;
            this.xNorm = xNorm;
            this.yNorm = yNorm;
            this.vx = vx;
            this.vy = vy;
            this.isTarget = isTarget;
            this.color = color;
            this.label = label;
        }
    }

    public static class ChoiceCard {
        public final String title;
        public final String subtitle;
        public final int badgeColor;
        public final int shapeType; // 0=circle, 1=diamond, 2=square, 3=ring, 4=textOnly

        public ChoiceCard(String title, String subtitle, int badgeColor, int shapeType) {
            this.title = title;
            this.subtitle = subtitle;
            this.badgeColor = badgeColor;
            this.shapeType = shapeType;
        }
    }

    public enum Mode {
        NONE,
        GRID_MATRIX,
        MOVING_BUBBLES,
        CHOICE_CARDS
    }

    private Mode mode = Mode.NONE;
    private OnArenaActionListener listener;

    private int gridCols = 3;
    private int gridRows = 3;
    private final List<Integer> highlightedCells = new ArrayList<>();
    private final List<Integer> revealedCorrectCells = new ArrayList<>();
    private final List<Integer> revealedWrongCells = new ArrayList<>();
    private final String[] cellLabels = new String[36];

    private final List<MovingBubble> bubbles = new ArrayList<>();
    private final RectF[] bubbleHitRects = new RectF[24];

    private final List<ChoiceCard> cards = new ArrayList<>();
    private final RectF[] cardHitRects = new RectF[8];

    private int bgCardColor = 0xFF111B33;
    private int strokeColor = 0xFF22335C;
    private int accentColor = 0xFF00E5B8;
    private int secondaryColor = 0xFFFFB020;
    private int textColor = 0xFFF8FAFC;
    private Typeface typeface = Typeface.SANS_SERIF;
    private float uiScale = 1.0f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ValueAnimator motionAnimator;

    public LumosityArenaView(Context context) {
        super(context);
        textPaint.setTextAlign(Paint.Align.CENTER);
        subPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setListener(OnArenaActionListener listener) {
        this.listener = listener;
    }

    public void applyStyle(int bgCardColor, int strokeColor, int accentColor,
                           int secondaryColor, int textColor, Typeface tf, float scale) {
        this.bgCardColor = bgCardColor;
        this.strokeColor = strokeColor;
        this.accentColor = accentColor;
        this.secondaryColor = secondaryColor;
        this.textColor = textColor;
        this.typeface = tf;
        this.uiScale = scale;
        textPaint.setTypeface(tf);
        subPaint.setTypeface(tf);
        invalidate();
    }

    public void setGridMode(int cols, int rows, String[] labels) {
        stopMotion();
        this.mode = Mode.GRID_MATRIX;
        this.gridCols = Math.max(2, Math.min(6, cols));
        this.gridRows = Math.max(2, Math.min(6, rows));
        highlightedCells.clear();
        revealedCorrectCells.clear();
        revealedWrongCells.clear();
        for (int i = 0; i < cellLabels.length; i++) {
            cellLabels[i] = (labels != null && i < labels.length) ? labels[i] : "";
        }
        invalidate();
    }

    public void setHighlightedCells(List<Integer> cells) {
        highlightedCells.clear();
        if (cells != null) highlightedCells.addAll(cells);
        invalidate();
    }

    public void markCellResult(int idx, boolean correct) {
        if (correct) {
            if (!revealedCorrectCells.contains(idx)) revealedCorrectCells.add(idx);
        } else {
            if (!revealedWrongCells.contains(idx)) revealedWrongCells.add(idx);
        }
        invalidate();
    }

    public void setMovingBubblesMode(List<MovingBubble> newBubbles, boolean animate) {
        this.mode = Mode.MOVING_BUBBLES;
        bubbles.clear();
        if (newBubbles != null) bubbles.addAll(newBubbles);
        if (animate) {
            startMotion();
        } else {
            stopMotion();
            invalidate();
        }
    }

    public void setChoiceCardsMode(List<ChoiceCard> newCards) {
        stopMotion();
        this.mode = Mode.CHOICE_CARDS;
        cards.clear();
        if (newCards != null) cards.addAll(newCards);
        invalidate();
    }

    private void startMotion() {
        stopMotion();
        motionAnimator = ValueAnimator.ofFloat(0f, 1f);
        motionAnimator.setDuration(100000L);
        motionAnimator.setRepeatCount(ValueAnimator.INFINITE);
        motionAnimator.setInterpolator(new LinearInterpolator());
        motionAnimator.addUpdateListener(anim -> {
            stepBubbles(0.016f);
            invalidate();
        });
        motionAnimator.start();
    }

    public void stopMotion() {
        if (motionAnimator != null) {
            motionAnimator.cancel();
            motionAnimator = null;
        }
    }

    private void stepBubbles(float dt) {
        for (MovingBubble b : bubbles) {
            b.xNorm += b.vx * dt;
            b.yNorm += b.vy * dt;
            if (b.xNorm < 0.14f) {
                b.xNorm = 0.14f;
                b.vx = Math.abs(b.vx);
            } else if (b.xNorm > 0.86f) {
                b.xNorm = 0.86f;
                b.vx = -Math.abs(b.vx);
            }
            if (b.yNorm < 0.16f) {
                b.yNorm = 0.16f;
                b.vy = Math.abs(b.vy);
            } else if (b.yNorm > 0.84f) {
                b.yNorm = 0.84f;
                b.vy = -Math.abs(b.vy);
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (mode == Mode.GRID_MATRIX) {
            drawGridMatrix(canvas, w, h);
        } else if (mode == Mode.MOVING_BUBBLES) {
            drawMovingBubbles(canvas, w, h);
        } else if (mode == Mode.CHOICE_CARDS) {
            drawChoiceCards(canvas, w, h);
        }
    }

    private void drawGridMatrix(Canvas canvas, float w, float h) {
        float pad = 16f * uiScale;
        float gap = 12f * uiScale;
        float availW = w - pad * 2 - gap * (gridCols - 1);
        float availH = h - pad * 2 - gap * (gridRows - 1);
        float cellSize = Math.max(48f, Math.min(availW / gridCols, availH / gridRows));

        float totalGridW = cellSize * gridCols + gap * (gridCols - 1);
        float totalGridH = cellSize * gridRows + gap * (gridRows - 1);
        float startX = (w - totalGridW) / 2f;
        float startY = (h - totalGridH) / 2f;

        for (int r = 0; r < gridRows; r++) {
            for (int c = 0; c < gridCols; c++) {
                int idx = r * gridCols + c;
                float left = startX + c * (cellSize + gap);
                float top = startY + r * (cellSize + gap);
                RectF rect = new RectF(left, top, left + cellSize, top + cellSize);

                int fill = bgCardColor;
                int border = strokeColor;
                if (revealedWrongCells.contains(idx)) {
                    fill = 0xFFFF4D79;
                    border = 0xFFFF85A2;
                } else if (revealedCorrectCells.contains(idx)) {
                    fill = 0xFF10B981;
                    border = 0xFF6EE7B7;
                } else if (highlightedCells.contains(idx)) {
                    fill = secondaryColor;
                    border = 0xFFFFFBEB;
                }

                paint.setStyle(Paint.Style.FILL);
                paint.setColor(fill);
                canvas.drawRoundRect(rect, 22f * uiScale, 22f * uiScale, paint);

                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(3f * uiScale);
                paint.setColor(border);
                canvas.drawRoundRect(rect, 22f * uiScale, 22f * uiScale, paint);

                String lbl = (idx < cellLabels.length && cellLabels[idx] != null) ? cellLabels[idx] : "";
                if (!lbl.isEmpty()) {
                    textPaint.setColor(highlightedCells.contains(idx) || revealedCorrectCells.contains(idx) ? 0xFF080D1A : textColor);
                    textPaint.setTextSize(Math.min(cellSize * 0.36f, 34f * uiScale));
                    float textY = rect.centerY() - ((textPaint.descent() + textPaint.ascent()) / 2f);
                    canvas.drawText(lbl, rect.centerX(), textY, textPaint);
                }
            }
        }
    }

    private void drawMovingBubbles(Canvas canvas, float w, float h) {
        float radius = Math.max(34f, Math.min(w, h) * 0.11f) * uiScale;
        for (int i = 0; i < bubbles.size() && i < bubbleHitRects.length; i++) {
            MovingBubble b = bubbles.get(i);
            float cx = b.xNorm * w;
            float cy = b.yNorm * h;
            bubbleHitRects[i] = new RectF(cx - radius * 1.15f, cy - radius * 1.15f, cx + radius * 1.15f, cy + radius * 1.15f);

            int fill = b.tapped ? 0xFF10B981 : (b.wrongFlash ? 0xFFFF4D79 : b.color);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(fill);
            canvas.drawCircle(cx, cy, radius, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3.5f * uiScale);
            paint.setColor(b.tapped ? 0xFFFFFFFF : strokeColor);
            canvas.drawCircle(cx, cy, radius, paint);

            if (b.label != null && !b.label.isEmpty()) {
                textPaint.setColor(0xFF080D1A);
                textPaint.setTextSize(radius * 0.62f);
                float ty = cy - ((textPaint.descent() + textPaint.ascent()) / 2f);
                canvas.drawText(b.label, cx, ty, textPaint);
            }
        }
    }

    private void drawChoiceCards(Canvas canvas, float w, float h) {
        int count = cards.size();
        if (count == 0) return;

        int cols = 2;
        int rows = (int) Math.ceil(count / 2.0);
        float pad = 14f * uiScale;
        float gap = 12f * uiScale;
        float cardW = (w - pad * 2 - gap * (cols - 1)) / cols;
        float cardH = Math.max(88f, (h - pad * 2 - gap * (rows - 1)) / rows);

        for (int i = 0; i < count && i < cardHitRects.length; i++) {
            ChoiceCard c = cards.get(i);
            int r = i / cols;
            int col = i % cols;
            float left = pad + col * (cardW + gap);
            float top = pad + r * (cardH + gap);
            RectF rect = new RectF(left, top, left + cardW, top + cardH);
            cardHitRects[i] = rect;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(bgCardColor);
            canvas.drawRoundRect(rect, 22f * uiScale, 22f * uiScale, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2.5f * uiScale);
            paint.setColor(c.badgeColor != 0 ? c.badgeColor : strokeColor);
            canvas.drawRoundRect(rect, 22f * uiScale, 22f * uiScale, paint);

            // Visual shape token inside card
            float badgeR = Math.min(cardW, cardH) * 0.16f;
            float badgeCy = top + cardH * 0.30f;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(c.badgeColor != 0 ? c.badgeColor : accentColor);

            if (c.shapeType == 0) {
                canvas.drawCircle(rect.centerX(), badgeCy, badgeR, paint);
            } else if (c.shapeType == 1) {
                android.graphics.Path diamond = new android.graphics.Path();
                diamond.moveTo(rect.centerX(), badgeCy - badgeR * 1.15f);
                diamond.lineTo(rect.centerX() + badgeR * 1.15f, badgeCy);
                diamond.lineTo(rect.centerX(), badgeCy + badgeR * 1.15f);
                diamond.lineTo(rect.centerX() - badgeR * 1.15f, badgeCy);
                diamond.close();
                canvas.drawPath(diamond, paint);
            } else if (c.shapeType == 2) {
                canvas.drawRoundRect(new RectF(rect.centerX() - badgeR, badgeCy - badgeR,
                        rect.centerX() + badgeR, badgeCy + badgeR), 8f, 8f, paint);
            } else if (c.shapeType == 3) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(5f * uiScale);
                canvas.drawCircle(rect.centerX(), badgeCy, badgeR, paint);
            }

            textPaint.setColor(c.badgeColor != 0 ? c.badgeColor : textColor);
            textPaint.setTextSize(Math.min(cardW * 0.14f, 24f * uiScale));
            float titleY = top + cardH * 0.66f;
            canvas.drawText(c.title, rect.centerX(), titleY, textPaint);

            if (c.subtitle != null && !c.subtitle.isEmpty()) {
                subPaint.setColor(0xFF94A3B8);
                subPaint.setTextSize(Math.min(cardW * 0.095f, 15f * uiScale));
                canvas.drawText(c.subtitle, rect.centerX(), top + cardH * 0.85f, subPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() != MotionEvent.ACTION_DOWN) return true;
        float x = event.getX();
        float y = event.getY();

        if (mode == Mode.GRID_MATRIX) {
            float w = getWidth();
            float h = getHeight();
            float pad = 16f * uiScale;
            float gap = 12f * uiScale;
            float availW = w - pad * 2 - gap * (gridCols - 1);
            float availH = h - pad * 2 - gap * (gridRows - 1);
            float cellSize = Math.max(48f, Math.min(availW / gridCols, availH / gridRows));
            float totalGridW = cellSize * gridCols + gap * (gridCols - 1);
            float totalGridH = cellSize * gridRows + gap * (gridRows - 1);
            float startX = (w - totalGridW) / 2f;
            float startY = (h - totalGridH) / 2f;

            for (int r = 0; r < gridRows; r++) {
                for (int c = 0; c < gridCols; c++) {
                    int idx = r * gridCols + c;
                    float left = startX + c * (cellSize + gap);
                    float top = startY + r * (cellSize + gap);
                    if (x >= left && x <= left + cellSize && y >= top && y <= top + cellSize) {
                        if (listener != null) listener.onTileTapped(idx);
                        return true;
                    }
                }
            }
        } else if (mode == Mode.MOVING_BUBBLES) {
            for (int i = bubbles.size() - 1; i >= 0; i--) {
                RectF r = bubbleHitRects[i];
                if (r != null && r.contains(x, y)) {
                    MovingBubble b = bubbles.get(i);
                    if (listener != null) listener.onBubbleTapped(b.id, b.isTarget);
                    return true;
                }
            }
        } else if (mode == Mode.CHOICE_CARDS) {
            for (int i = 0; i < cards.size() && i < cardHitRects.length; i++) {
                RectF r = cardHitRects[i];
                if (r != null && r.contains(x, y)) {
                    if (listener != null) listener.onChoiceCardTapped(i);
                    return true;
                }
            }
        }
        return true;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopMotion();
    }
}
