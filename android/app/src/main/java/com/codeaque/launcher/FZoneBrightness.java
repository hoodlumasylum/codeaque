package com.codeaque.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

/**
 * 0.10.90 F-Zone brightness control: a sun and a vertical level bar in the left side gap of the picker.
 * Touch: drag up/down on it. Controller: focus it, then d-pad up/down (or left/right) changes the level.
 */
public class FZoneBrightness extends View {
    public interface Listener { void onLevel(float level, boolean done); }
    static final float MIN = 0.05f, STEP = 0.05f;
    private float level = 1f;
    private Listener listener;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final float dp;

    public FZoneBrightness(Context c) {
        super(c);
        dp = getResources().getDisplayMetrics().density;
        setFocusable(true);
        setClickable(true);
        setContentDescription("Screen brightness");
    }

    void setListener(Listener l) { listener = l; }
    float level() { return level; }
    void setLevel(float v) { level = clamp(v); invalidate(); }

    static float clamp(float v) { return Math.max(MIN, Math.min(1f, v)); }

    private float barTop() { return 46 * dp; }
    private float barBottom() { return getHeight() - 14 * dp; }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        boolean f = isFocused();
        // dark rounded panel
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xB30D0E11);
        r.set(2 * dp, 2 * dp, w - 2 * dp, h - 2 * dp);
        c.drawRoundRect(r, 18 * dp, 18 * dp, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth((f ? 3f : 1.5f) * dp);
        p.setColor(f ? 0xFFFFE7B0 : 0x99C9A86A);
        c.drawRoundRect(r, 18 * dp, 18 * dp, p);
        // sun
        float cx = w / 2f, cy = 24 * dp, rad = 7 * dp;
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFFFD36B);
        c.drawCircle(cx, cy, rad, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2 * dp);
        p.setStrokeCap(Paint.Cap.ROUND);
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4;
            c.drawLine(cx + (float) Math.cos(a) * (rad + 3 * dp), cy + (float) Math.sin(a) * (rad + 3 * dp),
                    cx + (float) Math.cos(a) * (rad + 7 * dp), cy + (float) Math.sin(a) * (rad + 7 * dp), p);
        }
        // vertical level bar
        float bw = 10 * dp, top = barTop(), bot = barBottom();
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x55FFFFFF);
        r.set(cx - bw / 2, top, cx + bw / 2, bot);
        c.drawRoundRect(r, bw / 2, bw / 2, p);
        float frac = (level - MIN) / (1f - MIN);
        float fillTop = bot - (bot - top) * frac;
        p.setColor(0xFFFFD36B);
        r.set(cx - bw / 2, fillTop, cx + bw / 2, bot);
        c.drawRoundRect(r, bw / 2, bw / 2, p);
        c.drawCircle(cx, fillTop, 8 * dp, p);
    }

    private void fromTouch(float y, boolean done) {
        float top = barTop(), bot = barBottom();
        float frac = 1f - (y - top) / Math.max(1f, bot - top);
        setLevel(MIN + Math.max(0f, Math.min(1f, frac)) * (1f - MIN));
        if (listener != null) listener.onLevel(level, done);
    }

    private void step(float d) {
        setLevel(level + d);
        if (listener != null) listener.onLevel(level, true);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                requestFocus();
                fromTouch(e.getY(), false);
                return true;
            case MotionEvent.ACTION_MOVE:
                fromTouch(e.getY(), false);
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                fromTouch(e.getY(), true);
                return true;
        }
        return super.onTouchEvent(e);
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (isFocused()) {
            if (keyCode == KeyEvent.KEYCODE_DPAD_UP || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) { step(STEP); return true; }
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) { step(-STEP); return true; }
        }
        return super.onKeyDown(keyCode, event);
    }
}
