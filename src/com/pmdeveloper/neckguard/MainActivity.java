package com.pmdeveloper.neckguard;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.hardware.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity implements SensorEventListener {
    private static final String PRIVACY_URL = "https://gist.github.com/motza007";

    private SatinTheme theme;
    private ProEntitlementManager billing;
    private AdMobRewardedManager admob;
    private SensorManager sensorMgr;
    private Sensor gravSensor, accelSensor;
    private Vibrator vibrator;
    private boolean thai;

    private NeckViews.AuroraView aurora;
    private NeckViews.SpineArcView spineArc;
    private NeckViews.SevenDayStripView weekStrip;
    private TextView loadBigTv, zoneTv, eyeTimerTv, badgeTv, footerTv;
    private LinearLayout shieldBtn;

    private boolean shieldActive = false;
    private int totalTicks = 0, goodTicks = 0, badStreakTicks = 0;
    private int eyeSecondsLeft = 1200; // 20:00
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private Dialog unlockDialog;

    private final Runnable eyeTickRunnable = new Runnable() {
        @Override public void run() {
            if (shieldActive) {
                eyeSecondsLeft--;
                if (eyeSecondsLeft <= 0) {
                    eyeSecondsLeft = 1200;
                    nudgeVibration(180);
                    Toast.makeText(MainActivity.this, t("ครบ 20 นาทีแล้ว! พักสายตามองไกล 20 วินาที", "20-20-20 Eye Break! Look 20ft away for 20s"), Toast.LENGTH_LONG).show();
                }
                refreshEyeTimer();
            }
            timerHandler.postDelayed(this, 1000L);
        }
    };

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) getWindow().setDecorFitsSystemWindows(false);
        thai = AppLang.isThai(this);
        theme = new SatinTheme(AppLang.isDark(this));
        sensorMgr = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorMgr != null) {
            gravSensor = sensorMgr.getDefaultSensor(Sensor.TYPE_GRAVITY);
            accelSensor = sensorMgr.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);

        admob = new AdMobRewardedManager(this);
        admob.initAndRequestConsent(this);
        billing = new ProEntitlementManager(this, (pro, price, msg) -> runOnUiThread(() -> {
            if (pro) dismissUnlockDialog();
            if (msg != null && !msg.isEmpty()) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            refreshHeader();
        }));
        buildUi();
        timerHandler.postDelayed(eyeTickRunnable, 1000L);
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        timerHandler.removeCallbacksAndMessages(null);
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        aurora = new NeckViews.AuroraView(this, theme);
        root.addView(aurora, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        int p = dp(14);
        wrap.setPadding(p, dp(36), p, dp(22));
        root.addView(wrap, new FrameLayout.LayoutParams(-1, -1));

        // Top Bar
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_app_logo_3d);
        top.addView(logo, new LinearLayout.LayoutParams(dp(34), dp(34)));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(10), 0, 0, 0);
        TextView titleTv = new TextView(this);
        titleTv.setText("NeckGuard");
        titleTv.setTextColor(theme.ink); titleTv.setTextSize(19f);
        titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        badgeTv = new TextView(this);
        badgeTv.setTextColor(theme.muted); badgeTv.setTextSize(11.5f);
        titles.addView(titleTv); titles.addView(badgeTv);
        top.addView(titles, new LinearLayout.LayoutParams(0, -2, 1f));

        ImageButton menuBtn = new ImageButton(this);
        menuBtn.setImageResource(R.drawable.ic_menu);
        menuBtn.setColorFilter(theme.ink);
        menuBtn.setBackground(theme.pillDrawable(this, false));
        menuBtn.setMinimumWidth(dp(48)); menuBtn.setMinimumHeight(dp(48));
        menuBtn.setOnClickListener(v -> showMenuSheet());
        top.addView(menuBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
        wrap.addView(top);

        // Hero Spine Load Gauge Card
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setBackground(theme.cardDrawable(this, 22f));
        hero.setPadding(dp(14), dp(14), dp(14), dp(12));
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(-1, 0, 1f); hLp.topMargin = dp(10);
        wrap.addView(hero, hLp);

        loadBigTv = new TextView(this);
        loadBigTv.setText("5.0 kg");
        loadBigTv.setTextColor(theme.accentStart); loadBigTv.setTextSize(34f);
        loadBigTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        loadBigTv.setGravity(Gravity.CENTER);
        hero.addView(loadBigTv);

        zoneTv = new TextView(this);
        zoneTv.setText(t("คอยังตรงดี (12°)", "Neutral Upright Spine (12°)"));
        zoneTv.setTextColor(theme.muted); zoneTv.setTextSize(13f);
        zoneTv.setGravity(Gravity.CENTER);
        hero.addView(zoneTv);

        spineArc = new NeckViews.SpineArcView(this, theme);
        LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(-1, 0, 1f); aLp.topMargin = dp(6);
        hero.addView(spineArc, aLp);

        eyeTimerTv = new TextView(this);
        eyeTimerTv.setTextColor(theme.ink); eyeTimerTv.setTextSize(13f); eyeTimerTv.setGravity(Gravity.CENTER);
        eyeTimerTv.setPadding(0, dp(4), 0, dp(6));
        hero.addView(eyeTimerTv);
        refreshEyeTimer();

        // Compact 7-Day Posture Score Card
        LinearLayout stripCard = new LinearLayout(this);
        stripCard.setOrientation(LinearLayout.VERTICAL);
        stripCard.setBackground(theme.cardDrawable(this, 18f));
        stripCard.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(-1, dp(106)); sLp.topMargin = dp(8);
        wrap.addView(stripCard, sLp);

        TextView stripTitle = new TextView(this);
        stripTitle.setText(t("คะแนนท่าคอ 7 วันล่าสุด (%)", "7-Day Posture Score (%)"));
        stripTitle.setTextColor(theme.muted); stripTitle.setTextSize(11.5f);
        stripCard.addView(stripTitle);

        weekStrip = new NeckViews.SevenDayStripView(this, theme);
        stripCard.addView(weekStrip, new LinearLayout.LayoutParams(-1, -1));

        // Action Bar
        LinearLayout btns = new LinearLayout(this); btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(-1, -2); bLp.topMargin = dp(8);

        shieldBtn = theme.buildSatinButton(this, R.drawable.ic_shield, t("เริ่มโหมดสั่นเตือนก้มคอ", "Start Haptic Shield"), true);
        shieldBtn.setOnClickListener(v -> toggleShield());
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, dp(48), 1.3f); lp1.rightMargin = dp(6);
        btns.addView(shieldBtn, lp1);

        LinearLayout resetBtn = theme.buildSatinButton(this, R.drawable.ic_timer, t("รีเซ็ต 20-20-20", "Reset 20m"), false);
        resetBtn.setOnClickListener(v -> { eyeSecondsLeft = 1200; refreshEyeTimer(); });
        btns.addView(resetBtn, new LinearLayout.LayoutParams(0, dp(48), 0.9f));
        wrap.addView(btns, bLp);

        footerTv = new TextView(this);
        footerTv.setTextColor(theme.muted); footerTv.setTextSize(11.5f); footerTv.setGravity(Gravity.CENTER);
        footerTv.setPadding(0, dp(6), 0, 0);
        wrap.addView(footerTv);

        setContentView(root);
        refreshHeader();
    }

    private void toggleShield() {
        if (!shieldActive && !billing.hasProAccess()) { showUnlockDialog(); return; }
        shieldActive = !shieldActive;
        ((TextView) shieldBtn.getChildAt(1)).setText(shieldActive ? t("หยุดเตือนชั่วคราว", "Pause Shield") : t("เริ่มโหมดสั่นเตือนก้มคอ", "Start Haptic Shield"));
        refreshEyeTimer();
    }

    private void nudgeVibration(long ms) {
        try {
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } catch (Throwable ignored) {}
    }

    @Override protected void onResume() {
        super.onResume();
        if (sensorMgr != null) {
            Sensor s = gravSensor != null ? gravSensor : accelSensor;
            if (s != null) sensorMgr.registerListener(this, s, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override protected void onPause() {
        super.onPause();
        if (sensorMgr != null) sensorMgr.unregisterListener(this);
    }

    @Override public void onSensorChanged(SensorEvent e) {
        PostureCore.PostureReading r = PostureCore.evaluate(e.values[0], e.values[1], e.values[2]);
        totalTicks++;
        if ("GOOD".equals(r.zone)) { goodTicks++; badStreakTicks = 0; }
        else if ("ALERT".equals(r.zone)) {
            badStreakTicks++;
            if (shieldActive && badStreakTicks >= 18) {
                badStreakTicks = 0;
                nudgeVibration(90);
            }
        }
        int score = PostureCore.computeDailyScore(goodTicks, totalTicks);
        weekStrip.setTodayScore(score);

        int col = "GOOD".equals(r.zone) ? theme.accentStart : ("WARN".equals(r.zone) ? 0xFFF59E0B : 0xFFEF4444);
        loadBigTv.setTextColor(col);
        loadBigTv.setText(String.format(Locale.US, "%.1f kg", r.cervicalLoadKg));
        String zLabel = "GOOD".equals(r.zone) ? t("ท่าคอดีมาก", "Neutral Good")
            : ("WARN".equals(r.zone) ? t("เริ่มก้ม — ยกจอมือถือขึ้น", "Slight Lean — Raise Phone")
            : t("ก้มมากเกินไป! เสี่ยงปวดคอ", "Heavy Text-Neck Load!"));
        zoneTv.setText(String.format(Locale.US, "%s  •  %.0f°", zLabel, r.forwardFlexionDeg));
        spineArc.update(r.forwardFlexionDeg, r.cervicalLoadKg, r.zone);
    }

    @Override public void onAccuracyChanged(Sensor s, int a) {}

    private void refreshEyeTimer() {
        int m = eyeSecondsLeft / 60, s = eyeSecondsLeft % 60;
        String state = shieldActive ? t("กำลังป้องกัน", "Active") : t("พร้อมทำงาน", "Ready");
        eyeTimerTv.setText(String.format(Locale.US, t("พักสายตา 20-20-20: %02d:%02d (%s)", "20-20-20 Eye Break: %02d:%02d (%s)"), m, s, state));
    }

    private void refreshHeader() {
        boolean pro = billing.hasProAccess();
        String tier = billing.isPro() ? t("Pro ถาวร", "Pro Lifetime") : (pro ? t("ปลดล็อก 24 ชม.", "24h Pass") : t("รุ่นฟรี", "Free"));
        badgeTv.setText(tier + "  •  " + t("ดูแลคอ & สายตาออฟไลน์", "Text-Neck & Eye Guard"));
        footerTv.setText(t("แตะ ≡ เพื่อสลับภาษา EN/TH โหมดมืด หรืออัปเกรด Pro", "Tap ≡ Menu for EN/TH, Theme or Pro"));
    }

    private void dismissUnlockDialog() { if (unlockDialog != null && unlockDialog.isShowing()) unlockDialog.dismiss(); unlockDialog = null; }

    private void showUnlockDialog() {
        dismissUnlockDialog();
        Dialog d = new Dialog(this); d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(theme.cardDrawable(this, 22f)); box.setPadding(dp(20), dp(18), dp(20), dp(18));
        TextView h = new TextView(this); h.setText(t("เปิดโหมดสั่นเตือน & พักสายตา", "Unlock Haptic Posture Shield"));
        h.setTextColor(theme.ink); h.setTextSize(17.5f); h.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        TextView sub = new TextView(this); sub.setText(t("ดูโฆษณาเพื่อใช้ฟรี 24 ชม. หรืออัปเกรดถาวร ", "Watch short ad for 24h unlock or lifetime Pro ") + billing.getPriceLabel(thai));
        sub.setTextColor(theme.muted); sub.setTextSize(13f); sub.setPadding(0, dp(8), 0, dp(14));

        LinearLayout adBtn = theme.buildSatinButton(this, R.drawable.ic_play, t("ดูโฆษณา ปลดล็อก 24 ชม.", "Watch Ad • 24h Pass"), true);
        adBtn.setOnClickListener(v -> admob.showRewarded(this, new AdMobRewardedManager.RewardCallback() {
            @Override public void onRewardGranted() { billing.grant24hPass(); runOnUiThread(() -> { dismissUnlockDialog(); refreshHeader(); toggleShield(); }); }
            @Override public void onAdUnavailable() { runOnUiThread(() -> Toast.makeText(MainActivity.this, t("โฆษณายังไม่พร้อม", "Ad not ready yet"), Toast.LENGTH_SHORT).show()); }
        }));
        LinearLayout proBtn = theme.buildSatinButton(this, R.drawable.ic_crown, t("อัปเกรด Pro ถาวร ", "Upgrade Pro ") + billing.getPriceLabel(thai), false);
        proBtn.setOnClickListener(v -> { dismissUnlockDialog(); billing.launchPurchaseFlow(this, thai); });
        LinearLayout closeBtn = theme.buildSatinButton(this, R.drawable.ic_close, t("ปิด", "Close"), false);
        closeBtn.setOnClickListener(v -> dismissUnlockDialog());
        box.addView(h); box.addView(sub);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(48)); lp.bottomMargin = dp(8);
        box.addView(adBtn, lp); box.addView(proBtn, lp); box.addView(closeBtn, new LinearLayout.LayoutParams(-1, dp(48)));
        d.setContentView(box);
        if (d.getWindow() != null) d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        unlockDialog = d; d.show();
    }

    private void showMenuSheet() {
        Dialog d = new Dialog(this); d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(theme.cardDrawable(this, 22f)); box.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout langBtn = theme.buildSatinButton(this, R.drawable.ic_language, t("สลับเป็น English", "Switch to ไทย"), false);
        langBtn.setOnClickListener(v -> { d.dismiss(); AppLang.toggleLang(this); recreate(); });
        LinearLayout darkBtn = theme.buildSatinButton(this, R.drawable.ic_theme_moon, t("สลับโหมด สว่าง / มืด", "Toggle Light / Dark"), false);
        darkBtn.setOnClickListener(v -> { d.dismiss(); AppLang.toggleDark(this); recreate(); });
        LinearLayout proBtn = theme.buildSatinButton(this, R.drawable.ic_crown, t("อัปเกรด NeckGuard Pro ", "Upgrade Pro ") + billing.getPriceLabel(thai), true);
        proBtn.setOnClickListener(v -> { d.dismiss(); billing.launchPurchaseFlow(this, thai); });
        LinearLayout restBtn = theme.buildSatinButton(this, R.drawable.ic_check, t("กู้คืนการซื้อ Pro", "Restore Purchase"), false);
        restBtn.setOnClickListener(v -> { d.dismiss(); billing.restorePurchases(true); });
        LinearLayout privBtn = theme.buildSatinButton(this, R.drawable.ic_shield, t("นโยบายความเป็นส่วนตัว", "Privacy Policy"), false);
        privBtn.setOnClickListener(v -> { d.dismiss(); startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))); });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(48)); lp.bottomMargin = dp(8);
        box.addView(langBtn, lp); box.addView(darkBtn, lp); box.addView(proBtn, lp); box.addView(restBtn, lp);
        box.addView(privBtn, new LinearLayout.LayoutParams(-1, dp(48)));
        d.setContentView(box);
        if (d.getWindow() != null) d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        d.show();
    }

    private int dp(float v) { return SatinTheme.dp(this, v); }
    private String t(String th, String en) { return AppLang.t(thai, th, en); }
}
