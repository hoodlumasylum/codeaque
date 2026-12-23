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
        if (iconRes != 0) {
            Drawable d = c.getDrawable(iconRes);
            icon.setImageDrawable(d);
        }
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        col.addView(icon, new android.widget.LinearLayout.LayoutParams(-1, 0, 1));
        TextView t = new TextView(c);
        t.setText(label);
        t.setTextColor(0xFFECE9E2);
        t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15);
        // 0.10.122: long game titles wrap onto at most 2 lines and shrink to fit instead of clipping.
        t.setMaxLines(2);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            t.setAutoSizeTextTypeUniformWithConfiguration(9, 15, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
        }
        t.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        t.setLetterSpacing(0.08f);
        t.setGravity(Gravity.CENTER);
        t.setShadowLayer(3 * dp, 0, dp, Color.BLACK);
        android.widget.LinearLayout.LayoutParams tl = new android.widget.LinearLayout.LayoutParams(-1, -2);
        tl.topMargin = Math.round(4 * dp);
        col.addView(t, tl);
        addView(col, new LayoutParams(-1, -1));
    }

    // ---------- 0.10.90 "GTA 6 - COMING SOON" tile: drawn text logo (no art of Code's is used), dimmed ----------
    private boolean comingSoon;
    private final Paint six = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeText = new Paint(Paint.ANTI_ALIAS_FLAG);

    public FZoneGlowTile(Context c, String bigText, String label, boolean comingSoon) {
        this(c, 0, label);
        this.comingSoon = comingSoon;
        six.setColor(0xFFD9C08A);
        six.setTextAlign(Paint.Align.CENTER);
        six.setTypeface(android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.BOLD));
        six.setShadowLayer(6 * dp, 0, 2 * dp, Color.BLACK);
        badge.setColor(0xFFE0B050);
        badgeText.setColor(0xFF14110A);
        badgeText.setTextAlign(Paint.Align.CENTER);
        badgeText.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        badgeText.setLetterSpacing(0.12f);
        this.bigText = bigText;
        setAlpha(0.78f);   // locked / dimmed look
    }
    private String bigText = "";

    private void drawComingSoon(Canvas canvas) {
        float w = rect.width(), h = rect.height();
        // big "GTA 6"
        six.setTextSize(Math.min(w * 0.30f, h * 0.34f));
        Paint.FontMetrics fm = six.getFontMetrics();
        float cy = rect.top + h * 0.40f - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(bigText, rect.centerX(), cy, six);
        // gold "COMING SOON" badge
        badgeText.setTextSize(Math.min(w * 0.085f, h * 0.075f));
        String b = "COMING SOON";
        float tw = badgeText.measureText(b);
        Paint.FontMetrics bm = badgeText.getFontMetrics();
        float bh = (bm.descent - bm.ascent);
        float by = rect.top + h * 0.68f;
        RectF br = new RectF(rect.centerX() - tw / 2 - 10 * dp, by - bh / 2 - 3 * dp, rect.centerX() + tw / 2 + 10 * dp, by + bh / 2 + 3 * dp);
        canvas.drawRoundRect(br, 8 * dp, 8 * dp, badge);
        canvas.drawText(b, rect.centerX(), by - (bm.ascent + bm.descent) / 2f, badgeText);
    }

    /** 0.10.118: game name in the middle of a K56 PSP / GeForce NOW tile (these tiles had no visible name). */
    private void drawTitle(Canvas canvas) {
        float w = rect.width(), h = rect.height();
        six.setColor(0xFFFFF1CC);
        String[] words = bigText.split(" ");
        java.util.List<String> lines = new java.util.ArrayList<>();
        if (words.length >= 2 && bigText.length() > 9) {
            // balance into two lines
            int best = 1; float bd = Float.MAX_VALUE;
            for (int k = 1; k < words.length; k++) {
                String a = String.join(" ", java.util.Arrays.copyOfRange(words, 0, k));
                String b = String.join(" ", java.util.Arrays.copyOfRange(words, k, words.length));
                float d = Math.abs(a.length() - b.length());
                if (d < bd) { bd = d; best = k; }
            }
            lines.add(String.join(" ", java.util.Arrays.copyOfRange(words, 0, best)));
            lines.add(String.join(" ", java.util.Arrays.copyOfRange(words, best, words.length)));
        } else lines.add(bigText);
        float size = Math.min(w * 0.20f, h * 0.17f);
        six.setTextSize(size);
        float maxW = w * 0.86f, widest = 0;
        for (String l : lines) widest = Math.max(widest, six.measureText(l));
        if (widest > maxW) { size *= maxW / widest; six.setTextSize(size); }
        Paint.FontMetrics fm = six.getFontMetrics();
        float lh = (fm.descent - fm.ascent) * 1.02f;
        float cy = rect.top + h * 0.40f;
        float y0 = cy - lh * (lines.size() - 1) / 2f - (fm.ascent + fm.descent) / 2f;
        for (int i = 0; i < lines.size(); i++) canvas.drawText(lines.get(i), rect.centerX(), y0 + i * lh, six);
    }

    // 0.10.90 age lock: small red "18+" badge in the top-right corner of the tile.
    private boolean ageBadge;
    private final Paint ageFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ageText = new Paint(Paint.ANTI_ALIAS_FLAG);
    void setAgeBadge(boolean on) {
        ageBadge = on;
        ageFill.setColor(0xFFD32F2F);
        ageText.setColor(Color.WHITE);
        ageText.setTextAlign(Paint.Align.CENTER);
        ageText.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        invalidate();
    }
    private void drawAgeBadge(Canvas canvas) {
        float h = 26 * dp, w = 46 * dp;
        float right = rect.right - 8 * dp, top = rect.top + 8 * dp;
        RectF b = new RectF(right - w, top, right, top + h);
        canvas.drawRoundRect(b, h / 2, h / 2, ageFill);
        ageText.setTextSize(15 * dp);
        Paint.FontMetrics fm = ageText.getFontMetrics();
        canvas.drawText("18+", b.centerX(), b.centerY() - (fm.ascent + fm.descent) / 2f, ageText);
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
        if (comingSoon) drawComingSoon(canvas);
        else if (bigText != null && !bigText.isEmpty()) drawTitle(canvas);   // 0.10.118: PSP / GeForce NOW tile names
        canvas.drawRoundRect(rect, radius, radius, outline);
        if (ageBadge) drawAgeBadge(canvas);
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
