package com.pmdeveloper.neckguard;

import android.content.Context;
import android.graphics.*;
import android.view.View;

public final class NeckViews {
    private NeckViews() {}

    public static final class AuroraView extends View {
        private final Paint p1 = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint p2 = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint p3 = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int cBg, c1, c2, c3;
        public AuroraView(Context ctx, SatinTheme th) { super(ctx); applyTheme(th); }
        public void applyTheme(SatinTheme th) { cBg = th.surfaceBg; c1 = th.orb1; c2 = th.orb2; c3 = th.orb3; invalidate(); }
        @Override protected void onDraw(Canvas c) {
            c.drawColor(cBg);
            float w = getWidth(), h = getHeight(); if (w <= 0 || h <= 0) return;
            p1.setShader(new RadialGradient(w * 0.14f, h * 0.12f, w * 0.65f, c1, 0, Shader.TileMode.CLAMP));
            p2.setShader(new RadialGradient(w * 0.88f, h * 0.36f, w * 0.62f, c2, 0, Shader.TileMode.CLAMP));
            p3.setShader(new RadialGradient(w * 0.48f, h * 0.88f, w * 0.56f, c3, 0, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h, p1); c.drawRect(0, 0, w, h, p2); c.drawRect(0, 0, w, h, p3);
        }
    }

    public static final class SpineArcView extends View {
        private double flexionDeg = 12.0;
        private double loadKg = 9.5;
        private String zone = "GOOD";
        private boolean dark = false;
        private int accent = 0xFF16A34A;
        private final Paint pStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pFill = new Paint(Paint.ANTI_ALIAS_FLAG);

        public SpineArcView(Context ctx, SatinTheme th) {
            super(ctx); this.dark = th.dark; this.accent = th.accentStart;
        }
        public void update(double flexionDeg, double loadKg, String zone) {
            this.flexionDeg = flexionDeg; this.loadKg = loadKg; this.zone = zone; invalidate();
        }
        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(); if (w <= 0 || h <= 0) return;
            float d = getResources().getDisplayMetrics().density;
            float cx = w * 0.5f, cy = h * 0.62f;
            float r = Math.min(w * 0.38f, h * 0.48f);

            int zoneCol = "GOOD".equals(zone) ? accent : ("WARN".equals(zone) ? 0xFFF59E0B : 0xFFEF4444);
            RectF oval = new RectF(cx - r, cy - r, cx + r, cy + r);
            pStroke.setStyle(Paint.Style.STROKE);
            pStroke.setStrokeCap(Paint.Cap.ROUND);
            pStroke.setStrokeWidth(16f * d);
            pStroke.setColor(dark ? 0x26FFFFFF : 0x1A000000);
            c.drawArc(oval, 165f, 210f, false, pStroke);

            float frac = (float) Math.max(0.04, Math.min(1.0, flexionDeg / 65.0));
            pStroke.setColor(zoneCol);
            c.drawArc(oval, 165f, 210f * frac, false, pStroke);

            // Minimal silhouette head/spine vector needle inside arc
            double rad = Math.toRadians(-90.0 + flexionDeg);
            float baseX = cx, baseY = cy + r * 0.35f;
            float headX = baseX + (float) Math.sin(Math.toRadians(flexionDeg)) * (r * 0.62f);
            float headY = baseY - (float) Math.cos(Math.toRadians(flexionDeg)) * (r * 0.62f);
            pStroke.setStrokeWidth(5f * d);
            c.drawLine(baseX, baseY, headX, headY, pStroke);
            pFill.setStyle(Paint.Style.FILL);
            pFill.setColor(zoneCol);
            c.drawCircle(headX, headY, 13f * d, pFill);
        }
    }

    public static final class SevenDayStripView extends View {
        private final int[] scores = {88, 91, 84, 79, 93, 95, 92};
        private int accent = 0xFF16A34A;
        private boolean dark = false;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pTxt = new Paint(Paint.ANTI_ALIAS_FLAG);

        public SevenDayStripView(Context ctx, SatinTheme th) { super(ctx); accent = th.accentStart; dark = th.dark; }
        public void setTodayScore(int s) { scores[6] = s; invalidate(); }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(); if (w <= 0 || h <= 0) return;
            float d = getResources().getDisplayMetrics().density;
            float colW = w / 7f;
            String[] lbl = {"M", "T", "W", "T", "F", "S", "Now"};
            pTxt.setTextSize(10.5f * d); pTxt.setTextAlign(Paint.Align.CENTER);
            pTxt.setColor(dark ? 0xFFB0B3C2 : 0xFF646674);
            for (int i = 0; i < 7; i++) {
                float x0 = i * colW + 8f * d, x1 = (i + 1) * colW - 8f * d;
                float barMaxH = h - 22f * d;
                float bh = Math.max(6f * d, barMaxH * (scores[i] / 100f));
                p.setColor(scores[i] >= 85 ? accent : (scores[i] >= 70 ? 0xFFF59E0B : 0xFFEF4444));
                c.drawRoundRect(x0, barMaxH - bh, x1, barMaxH, 6f * d, 6f * d, p);
                c.drawText(lbl[i], (x0 + x1) * 0.5f, h - 4f * d, pTxt);
            }
        }
    }
}
