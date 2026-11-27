package ir.hooshir.game;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String[][] GAMES = {
        {"kashi_hafezeh", "ماتریس حافظه نورانی", "Memory Matrix", "visual_memory",
         "به خاطر سپردن شبکه کاشی‌های درخشان", "Memorize glowing matrix tiles"},
        {"n_back_farsi", "حافظه فضایی N-Back", "Spatial N-Back", "working_memory",
         "تشخیص تطابق مکانی با ۱ یا ۲ گام قبل", "Spot matching tile 1 or 2 steps back"},
        {"stroop_farsi", "شکار گوی‌های متحرک", "Orb Hunter", "selective_attention",
         "شکار گوی‌های زوج یا فرد در حال حرکت", "Tap moving even or odd orbs fast"},
        {"sorat_gozini", "سرعت‌سنج گوی‌ها", "Peak Speed", "selective_attention",
         "یافتن سریع بزرگ‌ترین گوی زیر حرکت", "Tap the highest value orb quickly"},
        {"ghanoon_saz", "قانون‌ساز رنگ و واژه", "Rule Switcher", "cognitive_flexibility",
         "تغییر لحظه‌ای قانون بین رنگ و معنی", "Switch rules between color and word"},
        {"hesab_zehn", "حساب ذهنی سریع", "Speed Math", "problem_solving",
         "محاسبات سریع جمع، تفریق و ضرب", "Fast adaptive mental arithmetic"},
        {"olgoo_shomar", "الگوشمار منطقی", "Pattern Sequence", "problem_solving",
         "کشف زنجیره اعداد حسابی و هندسی", "Solve number chain progressions"},
        {"ham_khanevadeh", "هم‌خانواده واژگان", "Word Family", "language_skill",
         "تشخیص کارت ناهماهنگ از خانواده واژه", "Pick card outside word family"},
        {"nahamahang", "ناهماهنگ‌یاب مفهومی", "Odd One Out", "language_skill",
         "تشخیص سریع گزینه نامرتبط در گروه", "Find the card that breaks the group"},
        {"vazn_ghafiyeh", "قافیه‌سنج آوایی", "Rhyme Match", "language_skill",
         "تطبیق هم‌قافیه و حافظه شنیداری-واژگانی", "Match rhyming word cards"}
    };

    private OfflineStorage storage;
    private ScrollView rootScroll;
    private LinearLayout mainContent, cardHero, cardCustomization, cardUserPanel, cardChart, cardModes, cardSkills, gamesContainer;
    private TextView tvAppTitle, tvStatsSummary, tvStyleHeader, tvUserPanelTitle, tvUserPanelMetrics,
            tvSmartCoachTip, tvChartTitle, tvSkillsTitle, tvSkillBreakdown, tvGamesHeader;
    private Button btnToggleLang, btnToggleDayNight, btnCycleFont, btnCycleTheme,
            btnDailyGoalPlus, btnWeakestFocus, btnDailyMix, btnBackup, btnRestore;
    private Switch switchZenMode, switchSoundHaptic;
    private WeeklyChartView weeklyChartView;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(ThemeAndStyleManager.applyLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        storage = new OfflineStorage(this);

        rootScroll = findViewById(R.id.rootScroll);
        mainContent = findViewById(R.id.mainContent);
        cardHero = findViewById(R.id.cardHero);
        cardCustomization = findViewById(R.id.cardCustomization);
        cardUserPanel = findViewById(R.id.cardUserPanel);
        cardChart = findViewById(R.id.cardChart);
        cardModes = findViewById(R.id.cardModes);
        cardSkills = findViewById(R.id.cardSkills);
        gamesContainer = findViewById(R.id.gamesContainer);

        tvAppTitle = findViewById(R.id.tvAppTitle);
        tvStatsSummary = findViewById(R.id.tvStatsSummary);
        tvStyleHeader = findViewById(R.id.tvStyleHeader);
        tvUserPanelTitle = findViewById(R.id.tvUserPanelTitle);
        tvUserPanelMetrics = findViewById(R.id.tvUserPanelMetrics);
        tvSmartCoachTip = findViewById(R.id.tvSmartCoachTip);
        tvChartTitle = findViewById(R.id.tvChartTitle);
        tvSkillsTitle = findViewById(R.id.tvSkillsTitle);
        tvSkillBreakdown = findViewById(R.id.tvSkillBreakdown);
        tvGamesHeader = findViewById(R.id.tvGamesHeader);

        btnToggleLang = findViewById(R.id.btnToggleLang);
        btnToggleDayNight = findViewById(R.id.btnToggleDayNight);
        btnCycleFont = findViewById(R.id.btnCycleFont);
        btnCycleTheme = findViewById(R.id.btnCycleTheme);
        btnDailyGoalPlus = findViewById(R.id.btnDailyGoalPlus);
        btnWeakestFocus = findViewById(R.id.btnWeakestFocus);
        btnDailyMix = findViewById(R.id.btnDailyMix);
        btnBackup = findViewById(R.id.btnBackup);
        btnRestore = findViewById(R.id.btnRestore);

        switchZenMode = findViewById(R.id.switchZenMode);
        switchSoundHaptic = findViewById(R.id.switchSoundHaptic);
        weeklyChartView = findViewById(R.id.weeklyChartView);

        btnToggleLang.setOnClickListener(v -> {
            String nextLang = "en".equals(ThemeAndStyleManager.getLang(this)) ? "fa" : "en";
            ThemeAndStyleManager.setLang(this, nextLang);
            recreate();
        });

        btnToggleDayNight.setOnClickListener(v -> {
            boolean nextDark = !ThemeAndStyleManager.isDarkMode(this);
            ThemeAndStyleManager.setDarkMode(this, nextDark);
            refreshDashboard();
        });

        btnCycleFont.setOnClickListener(v -> {
            ThemeAndStyleManager.cycleFontIndex(this);
            refreshDashboard();
        });

        btnCycleTheme.setOnClickListener(v -> {
            ThemeAndStyleManager.cycleThemeIndex(this);
            refreshDashboard();
        });

        btnDailyGoalPlus.setOnClickListener(v -> {
            boolean en = "en".equals(ThemeAndStyleManager.getLang(this));
            int updatedGoal = storage.incrementDailyGoal();
            refreshDashboard();
            Toast.makeText(this,
                    en ? ("Daily goal: " + updatedGoal) : ("هدف روزانه: " + updatedGoal + " جلسه"),
                    Toast.LENGTH_SHORT).show();
        });

        btnWeakestFocus.setOnClickListener(v -> {
            String lang = ThemeAndStyleManager.getLang(this);
            String weakestSkill = storage.getWeakestSkillKey();
            String[] targetGame = findGameBySkill(weakestSkill);
            launchGame(targetGame[0], "en".equals(lang) ? targetGame[2] : targetGame[1], targetGame[3], false);
        });

        btnDailyMix.setOnClickListener(v -> {
            String lang = ThemeAndStyleManager.getLang(this);
            launchGame(GAMES[0][0], "en".equals(lang) ? GAMES[0][2] : GAMES[0][1], GAMES[0][3], true);
        });

        btnBackup.setOnClickListener(v -> {
            boolean en = "en".equals(ThemeAndStyleManager.getLang(this));
            try {
                String path = storage.exportBackupJson(this);
                Toast.makeText(this, (en ? "Backup saved:\n" : "بکاپ ذخیره شد:\n") + path, Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, en ? "Backup error" : "خطا در بکاپ", Toast.LENGTH_SHORT).show();
            }
        });

        btnRestore.setOnClickListener(v -> {
            boolean en = "en".equals(ThemeAndStyleManager.getLang(this));
            try {
                boolean ok = storage.restoreBackupJson(this);
                if (ok) {
                    refreshDashboard();
                    Toast.makeText(this, en ? "Restored" : "بازیابی انجام شد", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, en ? "No backup found" : "بکاپ پیدا نشد", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, en ? "Restore error" : "خطا در بازیابی", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private String[] findGameBySkill(String skillKey) {
        for (String[] g : GAMES) {
            if (g[3].equals(skillKey)) return g;
        }
        return GAMES[0];
    }

    private String computeRankTitle(int brainIndex, boolean en) {
        if (en) {
            if (brainIndex >= 145) return "Mind Grandmaster";
            if (brainIndex >= 125) return "Cognitive Explorer";
            if (brainIndex >= 110) return "Steady Trainer";
            return "Fresh Starter";
        } else {
            if (brainIndex >= 145) return "استاد ذهن برین";
            if (brainIndex >= 125) return "کاوشگر پیشرفته";
            if (brainIndex >= 110) return "تمرین‌گر منظم";
            return "تازه‌کار باانگیزه";
        }
    }

    private void refreshDashboard() {
        String lang = ThemeAndStyleManager.getLang(this);
        boolean en = "en".equals(lang);
        boolean darkMode = ThemeAndStyleManager.isDarkMode(this);
        int fontIdx = ThemeAndStyleManager.getFontIndex(this);
        int themeIdx = ThemeAndStyleManager.getThemeIndex(this);

        ThemeAndStyleManager.GameThemePalette palette = ThemeAndStyleManager.getPalette(themeIdx, darkMode);
        Typeface tf = ThemeAndStyleManager.getTypeface(fontIdx);
        float scale = ThemeAndStyleManager.getResponsiveScale(this);
        int padPx = ThemeAndStyleManager.dpToPx(this, ThemeAndStyleManager.getHorizontalPaddingDp(this));

        rootScroll.setLayoutDirection(ThemeAndStyleManager.getLayoutDirection(this));
        rootScroll.setBackgroundColor(palette.bgColor);
        mainContent.setPadding(padPx, padPx, padPx, padPx);

        cardHero.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.accentColor, 22f, this));
        LinearLayout[] cards = {cardCustomization, cardUserPanel, cardChart, cardModes, cardSkills};
        for (LinearLayout c : cards) {
            c.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 20f, this));
        }

        TextView[] primaryTexts = {tvAppTitle, tvStyleHeader, tvUserPanelTitle, tvChartTitle, tvSkillsTitle, tvGamesHeader};
        for (TextView tv : primaryTexts) {
            tv.setTextColor(palette.textPrimary);
            tv.setTypeface(tf);
        }

        TextView[] secondaryTexts = {tvUserPanelMetrics, tvSkillBreakdown};
        for (TextView tv : secondaryTexts) {
            tv.setTextColor(palette.textSecondary);
            tv.setTypeface(tf);
            tv.setTextSize(13f * scale);
        }

        tvStatsSummary.setTextColor(palette.secondaryAccent);
        tvStatsSummary.setTypeface(tf);
        tvStatsSummary.setTextSize(14f * scale);

        tvSmartCoachTip.setTextColor(palette.accentColor);
        tvSmartCoachTip.setTypeface(tf);
        tvSmartCoachTip.setTextSize(13f * scale);

        tvAppTitle.setTextSize(23f * scale);
        tvStyleHeader.setTextSize(14.5f * scale);
        tvUserPanelTitle.setTextSize(15f * scale);
        tvChartTitle.setTextSize(15f * scale);
        tvSkillsTitle.setTextSize(15f * scale);
        tvGamesHeader.setTextSize(17.5f * scale);

        switchZenMode.setTextColor(palette.textPrimary);
        switchZenMode.setTypeface(tf);
        switchZenMode.setTextSize(13.5f * scale);

        switchSoundHaptic.setTextColor(palette.textPrimary);
        switchSoundHaptic.setTypeface(tf);
        switchSoundHaptic.setTextSize(13.5f * scale);

        btnToggleLang.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 14f, this));
        btnToggleLang.setTextColor(palette.textPrimary);
        btnToggleLang.setTypeface(tf);
        btnToggleLang.setTextSize(12f * scale);
        btnToggleLang.setText(en ? "FA / EN" : "فارسی / EN");

        btnToggleDayNight.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 14f, this));
        btnToggleDayNight.setTextColor(palette.textPrimary);
        btnToggleDayNight.setTypeface(tf);
        btnToggleDayNight.setTextSize(12f * scale);
        btnToggleDayNight.setText(darkMode ? (en ? "Dark" : "شب") : (en ? "Light" : "روز"));

        String fontLabel = en ? ThemeAndStyleManager.FONT_NAMES_EN[fontIdx] : ThemeAndStyleManager.FONT_NAMES_FA[fontIdx];
        btnCycleFont.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 14f, this));
        btnCycleFont.setTextColor(palette.textPrimary);
        btnCycleFont.setTypeface(tf);
        btnCycleFont.setTextSize(11.5f * scale);
        btnCycleFont.setText((en ? "Font: " : "فونت: ") + fontLabel);

        String themeLabel = en ? palette.nameEn : palette.nameFa;
        btnCycleTheme.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 14f, this));
        btnCycleTheme.setTextColor(palette.secondaryAccent);
        btnCycleTheme.setTypeface(tf);
        btnCycleTheme.setTextSize(11.5f * scale);
        btnCycleTheme.setText((en ? "Theme: " : "تم: ") + themeLabel);

        btnDailyGoalPlus.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 14f, this));
        btnDailyGoalPlus.setTextColor(palette.textPrimary);
        btnDailyGoalPlus.setTypeface(tf);
        btnDailyGoalPlus.setTextSize(12f * scale);
        btnDailyGoalPlus.setText(en ? "+1 Goal" : "+۱ هدف");

        btnWeakestFocus.setBackground(ThemeAndStyleManager.makeButtonDrawable(palette.secondaryAccent, 14f, this));
        btnWeakestFocus.setTextColor(darkMode ? 0xFF080D1A : 0xFFFFFFFF);
        btnWeakestFocus.setTypeface(tf);
        btnWeakestFocus.setTextSize(12f * scale);
        btnWeakestFocus.setText(en ? "Focus Boost" : "تقویت مهارت ضعیف");

        btnDailyMix.setBackground(ThemeAndStyleManager.makeButtonDrawable(palette.accentColor, 16f, this));
        btnDailyMix.setTextColor(darkMode ? 0xFF080D1A : 0xFFFFFFFF);
        btnDailyMix.setTypeface(tf);
        btnDailyMix.setTextSize(14.5f * scale);
        btnDailyMix.setText(en ? "PLAY DAILY WORKOUT" : "شروع تمرین روزانه");

        btnBackup.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 14f, this));
        btnBackup.setTextColor(palette.textPrimary);
        btnBackup.setTypeface(tf);
        btnBackup.setTextSize(12f * scale);
        btnBackup.setText(en ? "Backup" : "بکاپ");

        btnRestore.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 14f, this));
        btnRestore.setTextColor(palette.textPrimary);
        btnRestore.setTypeface(tf);
        btnRestore.setTextSize(12f * scale);
        btnRestore.setText(en ? "Restore" : "بازیابی");

        tvAppTitle.setText(en ? "HooshIR Mind Studio" : "استودیو ذهن هوش‌ایر");
        tvStyleHeader.setText(en ? "Studio Style" : "شخصی‌سازی استودیو");
        tvUserPanelTitle.setText(en ? "Cognitive Index & Goals" : "شاخص ذهنی و اهداف");
        tvChartTitle.setText(en ? "7-Day Momentum" : "روند ۷ روز اخیر");
        tvSkillsTitle.setText(en ? "Brain Domains" : "حوزه‌های شناختی");
        tvGamesHeader.setText(en ? "Interactive Brain Games" : "بازی‌های تعاملی هوش‌ایر");

        switchZenMode.setText(en ? "Zen Mode" : "حالت آرام");
        switchSoundHaptic.setText(en ? "Sound & Haptics" : "صدا و لرزش");

        int streak = storage.getStreakDays();
        int totalScore = storage.getTotalScore();
        int brainIndex = 100 + (totalScore / 45);
        int todayDone = storage.getTodaySessionsCount();
        int dailyGoal = storage.getDailyGoal();
        int totalSessions = storage.getTotalSessionsCount();
        double avgAcc = storage.getAverageAccuracyPercent();
        String weakestKey = storage.getWeakestSkillKey();
        String weakestLocalized = OfflineStorage.localizeSkillName(weakestKey, lang);
        String rankTitle = computeRankTitle(brainIndex, en);

        tvStatsSummary.setText(en
                ? ("LPI " + brainIndex + "  •  " + streak + "d Streak  •  " + totalScore + " PTS")
                : ("شاخص ذهنی " + brainIndex + "  •  زنجیره " + streak + " روز  •  " + totalScore + " امتیاز"));

        String panelText = en
                ? ("Rank: " + rankTitle + "\n" +
                   "Today: " + todayDone + "/" + dailyGoal + " sessions\n" +
                   "Accuracy: " + String.format(java.util.Locale.US, "%.1f%%", avgAcc) + "\n" +
                   "Sessions: " + totalSessions + "\n" +
                   "Focus: " + weakestLocalized)
                : ("رتبه: " + rankTitle + "\n" +
                   "امروز: " + todayDone + " از " + dailyGoal + " جلسه\n" +
                   "دقت: " + String.format(java.util.Locale.US, "%.1f%%", avgAcc) + "\n" +
                   "کل جلسات: " + totalSessions + "\n" +
                   "تمرکز پیشنهادی: " + weakestLocalized);
        tvUserPanelMetrics.setText(panelText);

        tvSmartCoachTip.setText(en
                ? ("Next up: " + weakestLocalized)
                : ("پیشنهاد امروز: " + weakestLocalized));

        String[] dayLabels = new String[7];
        int[] weeklyScores = storage.getLast7DaysScores(dayLabels, lang);
        weeklyChartView.applyStyle(palette, tf, scale);
        weeklyChartView.setWeeklyData(weeklyScores, dayLabels);

        Map<String, Integer> skills = storage.getSkillScoresByKey();
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : skills.entrySet()) {
            String sName = OfflineStorage.localizeSkillName(entry.getKey(), lang);
            sb.append("◆ ").append(sName).append(": ").append(entry.getValue())
              .append(en ? " pts\n" : " امتیاز\n");
        }
        tvSkillBreakdown.setText(sb.toString().trim());

        gamesContainer.removeAllViews();
        int[] cardColors = {palette.accentColor, palette.secondaryAccent, 0xFF7C6BFF, 0xFFFF4D79, 0xFF38BDF8};
        int idx = 0;

        for (String[] g : GAMES) {
            final String key = g[0];
            final String title = en ? g[2] : g[1];
            final String sKey = g[3];
            final String desc = en ? g[5] : g[4];
            final String skillLabel = OfflineStorage.localizeSkillName(sKey, lang);
            final int badgeColor = cardColors[idx % cardColors.length];

            int level = storage.getCurrentLevel(key);
            int best = storage.getBestScore(key);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 20f, this));
            int cPad = ThemeAndStyleManager.dpToPx(this, 16f);
            card.setPadding(cPad, cPad, cPad, cPad);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, ThemeAndStyleManager.dpToPx(this, 12f));
            card.setLayoutParams(lp);

            TextView tvBadge = new TextView(this);
            tvBadge.setText(skillLabel.toUpperCase() + "  •  LV " + level + "/" + OfflineStorage.MAX_LEVEL);
            tvBadge.setTextColor(badgeColor);
            tvBadge.setTypeface(tf);
            tvBadge.setTextSize(11.5f * scale);

            TextView tvTitle = new TextView(this);
            tvTitle.setText(title);
            tvTitle.setTextColor(palette.textPrimary);
            tvTitle.setTypeface(tf);
            tvTitle.setTextSize(17.5f * scale);
            tvTitle.setPadding(0, ThemeAndStyleManager.dpToPx(this, 3f), 0, 0);

            TextView tvDesc = new TextView(this);
            tvDesc.setText(desc + (best > 0 ? (en ? ("  •  Best: " + best) : ("  •  رکورد: " + best)) : ""));
            tvDesc.setTextColor(palette.textSecondary);
            tvDesc.setTypeface(tf);
            tvDesc.setTextSize(12.5f * scale);
            tvDesc.setPadding(0, ThemeAndStyleManager.dpToPx(this, 4f), 0, ThemeAndStyleManager.dpToPx(this, 12f));

            Button btnPlay = new Button(this);
            btnPlay.setText(en ? "PLAY" : "شروع بازی");
            btnPlay.setTextColor(darkMode ? 0xFF080D1A : 0xFFFFFFFF);
            btnPlay.setTypeface(tf);
            btnPlay.setTextSize(14f * scale);
            btnPlay.setBackground(ThemeAndStyleManager.makeButtonDrawable(badgeColor, 14f, this));
            btnPlay.setOnClickListener(v -> launchGame(key, title, sKey, false));

            card.addView(tvBadge);
            card.addView(tvTitle);
            card.addView(tvDesc);
            card.addView(btnPlay);
            gamesContainer.addView(card);

            ThemeAndStyleManager.animatePopIn(card, Math.min(350L, idx * 35L));
            idx++;
        }
    }

    private void launchGame(String key, String title, String sKey, boolean dailyMix) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra("game_key", key);
        intent.putExtra("game_title", title);
        intent.putExtra("skill_key", sKey);
        intent.putExtra("zen_mode", switchZenMode.isChecked());
        intent.putExtra("sound_haptic", switchSoundHaptic.isChecked());
        intent.putExtra("daily_mix", dailyMix);
        startActivity(intent);
    }
}
