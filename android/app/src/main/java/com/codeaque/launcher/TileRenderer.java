package com.codeaque.launcher;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

/**
 * 0.10.105 draws one top-bar game tile (big rounded square icon, gold border, title underneath) into a small bitmap.
 * Not thread-safe: the splash uses one instance on the UI thread and the icon loader owns another.
 * icon == null gives the styled "loading" tile (no title; the caller draws the title live).
 */
final class TileRenderer {
    final Paint tilePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF rr = new RectF();
    final Matrix m = new Matrix();

    TileRenderer() {
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setColor(0xFFF1CE7A);
        labelPaint.setColor(Color.WHITE);
        labelPaint.setTypeface(Typeface.DEFAULT_BOLD);
        labelPaint.setShadowLayer(4f, 0f, 2f, 0xFF000000);
        labelPaint.setTextAlign(Paint.Align.CENTER);
    }

    static int tileW(float s) { return Math.round(KidsSplashActivity.TOP_SPACING * s); }
    static int tileH(float s) { return Math.round((KidsSplashActivity.TOP_ICON + 34f) * s); }

    Bitmap render(Bitmap icon, String name, float s) {
        int iconPx = Math.max(1, Math.round(KidsSplashActivity.TOP_ICON * s));
        int w = tileW(s), h = tileH(s);
        float r = 28f * s;
        borderPaint.setStrokeWidth(3.5f * s);
        Bitmap t = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(t);
        float x0 = (w - iconPx) / 2f;
        rr.set(x0, 2f * s, x0 + iconPx, 2f * s + iconPx);
        if (icon != null) {
            Bitmap src = icon;
            if (icon.getWidth() > iconPx * 3 / 2) src = Bitmap.createScaledBitmap(icon, iconPx, iconPx, true);
            BitmapShader sh = new BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            m.reset();
            m.setScale(iconPx / (float) src.getWidth(), iconPx / (float) src.getHeight());
            m.postTranslate(rr.left, rr.top);
            sh.setLocalMatrix(m);
            tilePaint.setShader(sh);
            c.drawRoundRect(rr, r, r, tilePaint);
            tilePaint.setShader(null);
            if (src != icon) src.recycle();
        } else {
            fill.setShader(new LinearGradient(0, rr.top, 0, rr.bottom, 0xFF4B3380, 0xFF1D1436, Shader.TileMode.CLAMP));
            c.drawRoundRect(rr, r, r, fill);
            fill.setShader(null);
            fill.setColor(0x55F1CE7A);
            Path tri = new Path();
            float cx = rr.centerX(), cy = rr.centerY(), u = iconPx * 0.17f;
            tri.moveTo(cx - u * 0.8f, cy - u);
            tri.lineTo(cx + u * 1.1f, cy);
            tri.lineTo(cx - u * 0.8f, cy + u);
            tri.close();
            c.drawPath(tri, fill);
        }
        c.drawRoundRect(rr, r, r, borderPaint);
        if (name != null) title(c, name, w / 2f, rr.bottom + 25f * s, s);
        return t;
    }

    /** Title centred at cx on baseline y, shrunk to fit one tile width. */
    void title(Canvas c, String name, float cx, float y, float s) {
        float ts = 21f * s;
        labelPaint.setTextSize(ts);
        float maxW = (KidsSplashActivity.TOP_SPACING - 8f) * s, tw = labelPaint.measureText(name);
        if (tw > maxW) labelPaint.setTextSize(ts * maxW / tw);
        c.drawText(name, cx, y, labelPaint);
    }
}
