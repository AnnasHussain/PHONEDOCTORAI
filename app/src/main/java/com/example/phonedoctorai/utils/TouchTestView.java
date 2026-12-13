package com.example.phonedoctorai.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

public class TouchTestView extends View {

    private Paint gridPaint;
    private Paint filledPaint;
    private int rows = 12;
    private int cols = 8;
    private boolean[][] grid;
    private int fingerCount = 0;

    public interface OnTouchEventListener {
        void onFingerCountChanged(int count);
    }

    private OnTouchEventListener listener;

    public TouchTestView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        gridPaint = new Paint();
        gridPaint.setColor(Color.DKGRAY);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(2);

        filledPaint = new Paint();
        filledPaint.setColor(Color.parseColor("#10B981")); // Emerald Green
        filledPaint.setStyle(Paint.Style.FILL);

        grid = new boolean[rows][cols];
    }

    public void setOnTouchEventListener(OnTouchEventListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float cellWidth = (float) getWidth() / cols;
        float cellHeight = (float) getHeight() / rows;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                float left = c * cellWidth;
                float top = r * cellHeight;
                float right = left + cellWidth;
                float bottom = top + cellHeight;

                if (grid[r][c]) {
                    canvas.drawRect(left, top, right, bottom, filledPaint);
                }
                canvas.drawRect(left, top, right, bottom, gridPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        fingerCount = event.getPointerCount();
        if (listener != null) {
            listener.onFingerCountChanged(fingerCount);
        }

        int action = event.getActionMasked();
        
        if (action == MotionEvent.ACTION_DOWN) {
            performClick();
        }

        float cellWidth = (float) getWidth() / cols;
        float cellHeight = (float) getHeight() / rows;

        if (action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            for (int i = 0; i < event.getPointerCount(); i++) {
                // Include historical points for ACTION_MOVE
                if (action == MotionEvent.ACTION_MOVE) {
                    int historySize = event.getHistorySize();
                    for (int h = 0; h < historySize; h++) {
                        markCell(event.getHistoricalX(i, h), event.getHistoricalY(i, h), cellWidth, cellHeight);
                    }
                }
                markCell(event.getX(i), event.getY(i), cellWidth, cellHeight);
            }
            invalidate();
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP || action == MotionEvent.ACTION_CANCEL) {
            if (event.getPointerCount() == 1 && action == MotionEvent.ACTION_UP) {
                fingerCount = 0;
            } else {
                fingerCount = event.getPointerCount() - 1;
            }
            if (listener != null) {
                listener.onFingerCountChanged(fingerCount);
            }
        }

        return true;
    }

    private void markCell(float x, float y, float cellWidth, float cellHeight) {
        if (x < 0 || y < 0 || x >= getWidth() || y >= getHeight() || cellWidth <= 0 || cellHeight <= 0) {
            return;
        }
        int c = (int) Math.floor(x / cellWidth);
        int r = (int) Math.floor(y / cellHeight);

        if (r >= 0 && r < rows && c >= 0 && c < cols) {
            grid[r][c] = true;
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    public void reset() {
        grid = new boolean[rows][cols];
        fingerCount = 0;
        invalidate();
    }
}
