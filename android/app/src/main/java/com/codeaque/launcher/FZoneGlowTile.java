package com.codeaque.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * 0.10.88 F-Zone icon tile: Code's cropped logo art, a small gold label, a gold outline, and a light
 * sweep that travels round the outline with a soft outer glow that pulses. One shared clock drives
 * all tiles (about 30 fps) and drawing only touches a cached Path, so it stays light on the K56.
 */
public class FZoneGlowTile extends FrameLayout {
    static final int GOLD = 0xFFC9A86A, BRIGHT = 0xFFFFE7B0;
    private final float radius, stroke, dp;
    private final Paint base = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sweep = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path border = new Path();
    private final Path segment = new Path();
    private final PathMeasure measure = new PathMeasure();
    private float length;
    private float phase;     // 0..1 position of the sweep
    private float pulse;     // 0..1 glow strength

    public FZoneGlowTile(Context c, int iconRes, String label) {
        super(c);
        dp = getResources().getDisplayMetrics().density;
        radius = 18 * dp;
        stroke = 2f * dp;
        setWillNotDraw(false);
        setClipToPadding(false);
        setFocusable(true);
        setClickable(true);
        base.setStyle(Paint.Style.FILL);
        base.setColor(0xB30D0E11);
        outline.setStyle(Paint.Style.STROKE);
        outline.setStrokeWidth(1.5f * dp);
        outline.setColor(0x99C9A86A);
        glow.setStyle(Paint.Style.STROKE);
        glow.setStrokeCap(Paint.Cap.ROUND);
        glow.setColor(GOLD);
        sweep.setStyle(Paint.Style.STROKE);
        sweep.setStrokeCap(Paint.Cap.ROUND);
        sweep.setColor(BRIGHT);

        android.widget.LinearLayout col = new android.widget.LinearLayout(c);
        col.setOrientation(android.widget.LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        int pad = Math.round(10 * dp);
        col.setPadding(pad, pad, pad, Math.round(6 * dp));
        ImageView icon = new ImageView(c);
        Drawable d = c.getDrawable(iconRes);
        icon.setImageDrawable(d);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        col.addView(icon, new android.widget.LinearLayout.LayoutParams(-1, 0, 1));
        TextView t = new TextView(c);
        t.setText(label);
        t.setTextColor(0xFFECE9E2);
        t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        t.setLetterSpacing(0.08f);
        t.setGravity(Gravity.CENTER);
        t.setShadowLayer(3 * dp, 0, dp, Color.BLACK);
        android.widget.LinearLayout.LayoutParams tl = new android.widget.LinearLayout.LayoutParams(-1, -2);
        tl.topMargin = Math.round(4 * dp);
        col.addView(t, tl);
        addView(col, new LayoutParams(-1, -1));
    }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        float in = 6 * dp;   // room for the outer glow
        rect.set(in, in, w - in, h - in);
        border.reset();
        border.addRoundRect(rect, radius, radius, Path.Direction.CW);
        measure.setPath(border, false);
        length = measure.getLength();
    }

    /** Called by the shared clock. */
    void tick(float phase, float pulse) {
        this.phase = phase;
        this.pulse = pulse;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (length > 0) canvas.drawRoundRect(rect, radius, radius, base);   // behind the icon and label
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (length <= 0) return;
        canvas.drawRoundRect(rect, radius, radius, outline);
        // Soft outer glow of the whole outline, gently pulsing.
        glow.setStrokeWidth(stroke * (2.2f + 1.6f * pulse));
        glow.setAlpha((int) (40 + 50 * pulse));
        canvas.drawPath(border, glow);
        // Light sweep travelling round the outline (two passes: glow, then bright core).
        float seg = length * 0.16f;
        float start = phase * length;
        segment.reset();
        float end = start + seg;
        if (end <= length) measure.getSegment(start, end, segment, true);
        else { measure.getSegment(start, length, segment, true); measure.getSegment(0, end - length, segment, true); }
        glow.setStrokeWidth(stroke * 4f);
        glow.setAlpha((int) (70 + 40 * pulse));
        canvas.drawPath(segment, glow);
        sweep.setStrokeWidth(stroke * 1.3f);
        canvas.drawPath(segment, sweep);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                animate().scaleX(0.92f).scaleY(0.92f).setDuration(80).start();
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                animate().scaleX(1f).scaleY(1f).setDuration(140).start();
                break;
        }
        return super.onTouchEvent(e);
    }
}
