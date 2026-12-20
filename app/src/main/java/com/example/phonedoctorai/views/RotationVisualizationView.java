package com.example.phonedoctorai.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;

public class RotationVisualizationView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private float pitch = 0f;
    private float roll = 0f;
    private float yaw = 0f;

    public RotationVisualizationView(Context context) {
        super(context);
        init();
    }

    public RotationVisualizationView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint.setStrokeWidth(5f);
        paint.setStyle(Paint.Style.STROKE);
    }

    public void updateRotation(float pitch, float roll, float yaw) {
        this.pitch = pitch;
        this.roll = roll;
        this.yaw = yaw;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        int cx = w / 2;
        int cy = h / 2;
        int size = Math.min(w, h) / 3;

        canvas.save();
        canvas.translate(cx, cy);
        
        // Simple 3D box projection representation
        // Rotate canvas to match orientation
        canvas.rotate((float) Math.toDegrees(yaw));
        
        // Draw Artificial Horizon
        paint.setColor(Color.LTGRAY);
        paint.setStrokeWidth(2f);
        canvas.drawLine(-w, 0, w, 0, paint);
        
        // Draw "Phone" representation
        canvas.rotate((float) Math.toDegrees(roll));
        
        float pitchOffset = (float) Math.toDegrees(pitch) * 2;
        
        // Background box
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x33000000);
        canvas.drawRect(-size, -size * 1.5f + pitchOffset, size, size * 1.5f + pitchOffset, paint);
        
        // Border
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(8f);
        paint.setColor(Color.BLUE);
        canvas.drawRect(-size, -size * 1.5f + pitchOffset, size, size * 1.5f + pitchOffset, paint);
        
        // Top indicator
        paint.setColor(Color.RED);
        canvas.drawLine(-size/2, -size * 1.5f + 10 + pitchOffset, size/2, -size * 1.5f + 10 + pitchOffset, paint);

        canvas.restore();
    }
}
