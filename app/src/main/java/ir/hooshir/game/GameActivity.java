package ir.hooshir.game;

import android.content.Context;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class GameActivity extends AppCompatActivity implements LumosityArenaView.OnArenaActionListener {

    private OfflineStorage storage;
    private String gameKey;
    private String gameTitle;
    private String skillKey;
    private boolean zenMode;
    private boolean soundHaptic;
    private boolean isDailyMix;
    private int currentLevel;

    private String lang;
    private boolean darkMode;
    private int fontIdx;
    private int themeIdx;
    private ThemeAndStyleManager.GameThemePalette palette;
    private Typeface activeTypeface;
    private float uiScale;

    private int score = 0;
    private int streakCombo = 0;
    private int totalAnswered = 0;
    private int correctAnswered = 0;
    private int currentCorrectIndex = -1;

    // Matrix / Tile memory state
    private final Set<Integer> matrixTargetSet = new HashSet<>();
    private final Set<Integer> matrixFoundSet = new HashSet<>();
    private final List<Integer> sequenceOrder = new ArrayList<>();
    private int sequenceStepIdx = 0;

    // N-Back state
    private final List<Integer> nBackHistory = new ArrayList<>();
    private boolean nBackCurrentMatch = false;

    // Moving target / speed state
    private int requiredBubblesToClear = 0;
    private int clearedBubblesCount = 0;

    private boolean inputLocked = false;

    private LinearLayout gameRootLayout, cardPrompt, bottomActionRow;
    private FrameLayout arenaHost;
    private LumosityArenaView arenaView;
    private TextView tvGameTitle, tvLevelBadge, tvTimer, tvScore, tvRuleHint, tvPrompt, tvFeedback;
    private Button btnFinishEarly, btnActionPrimary, btnActionSecondary;
    private CountDownTimer timer;
    private final Random rnd = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(ThemeAndStyleManager.applyLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        lang = ThemeAndStyleManager.getLang(this);
        darkMode = ThemeAndStyleManager.isDarkMode(this);
        fontIdx = ThemeAndStyleManager.getFontIndex(this);
        themeIdx = ThemeAndStyleManager.getThemeIndex(this);
        palette = ThemeAndStyleManager.getPalette(themeIdx, darkMode);
        activeTypeface = ThemeAndStyleManager.getTypeface(fontIdx);
        uiScale = ThemeAndStyleManager.getResponsiveScale(this);

        gameRootLayout = findViewById(R.id.gameRootLayout);
        gameRootLayout.setLayoutDirection(ThemeAndStyleManager.getLayoutDirection(this));
        int padPx = ThemeAndStyleManager.dpToPx(this, ThemeAndStyleManager.getHorizontalPaddingDp(this));
        gameRootLayout.setPadding(padPx, padPx, padPx, padPx);

        storage = new OfflineStorage(this);
        gameKey = getIntent().getStringExtra("game_key");
        gameTitle = getIntent().getStringExtra("game_title");
        skillKey = getIntent().getStringExtra("skill_key");
        zenMode = getIntent().getBooleanExtra("zen_mode", false);
        soundHaptic = getIntent().getBooleanExtra("sound_haptic", true);
        isDailyMix = getIntent().getBooleanExtra("daily_mix", false);

        boolean en = "en".equals(lang);
        if (gameKey == null) gameKey = "kashi_hafezeh";
        if (gameTitle == null) gameTitle = en ? "Brain Arena" : "آرنای ذهن";
        if (skillKey == null) skillKey = "visual_memory";

        currentLevel = storage.getCurrentLevel(gameKey);

        cardPrompt = findViewById(R.id.cardPrompt);
        arenaHost = findViewById(R.id.arenaHost);
        bottomActionRow = findViewById(R.id.bottomActionRow);
        tvGameTitle = findViewById(R.id.tvGameTitle);
        tvLevelBadge = findViewById(R.id.tvLevelBadge);
        tvTimer = findViewById(R.id.tvTimer);
        tvScore = findViewById(R.id.tvScore);
        tvRuleHint = findViewById(R.id.tvRuleHint);
        tvPrompt = findViewById(R.id.tvPrompt);
        tvFeedback = findViewById(R.id.tvFeedback);
        btnFinishEarly = findViewById(R.id.btnFinishEarly);
        btnActionPrimary = findViewById(R.id.btnActionPrimary);
        btnActionSecondary = findViewById(R.id.btnActionSecondary);

        arenaView = new LumosityArenaView(this);
        arenaView.setListener(this);
        arenaHost.removeAllViews();
        arenaHost.addView(arenaView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        applyGamePaletteAndFont();

        String dailySuffix = isDailyMix ? (en ? " • Daily" : " • روزانه") : "";
        tvGameTitle.setText(gameTitle + dailySuffix);
        tvLevelBadge.setText(en
                ? ("LV " + currentLevel + "/" + OfflineStorage.MAX_LEVEL)
                : ("سطح " + currentLevel + "/" + OfflineStorage.MAX_LEVEL));
        btnFinishEarly.setText(en ? "Finish" : "پایان");
        updateScoreUi();

        btnFinishEarly.setOnClickListener(v -> finishAndSaveSession());

        startRound();

        if (zenMode) {
            tvTimer.setText(en ? "ZEN MODE" : "حالت آرام");
        } else {
            long durationMs = isDailyMix ? 35000L : 50000L;
            timer = new CountDownTimer(durationMs, 1000L) {
                @Override
                public void onTick(long millisUntilFinished) {
                    long sec = millisUntilFinished / 1000L;
                    tvTimer.setText(en ? (sec + "s") : (sec + " ثانیه"));
                }

                @Override
                public void onFinish() {
                    tvTimer.setText(en ? "0s" : "۰ ثانیه");
                    finishAndSaveSession();
                }
            }.start();
        }
    }

    private void applyGamePaletteAndFont() {
        gameRootLayout.setBackgroundColor(palette.bgColor);
        cardPrompt.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 20f, this));
        arenaHost.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.bgColor, palette.strokeColor, 20f, this));
        tvLevelBadge.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.secondaryAccent, 14f, this));
        btnFinishEarly.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 14f, this));

        arenaView.applyStyle(palette.cardColor, palette.strokeColor, palette.accentColor,
                palette.secondaryAccent, palette.textPrimary, activeTypeface, uiScale);

        tvGameTitle.setTextColor(palette.textPrimary);
        tvLevelBadge.setTextColor(palette.secondaryAccent);
        tvTimer.setTextColor(palette.accentColor);
        tvScore.setTextColor(palette.textPrimary);
        tvRuleHint.setTextColor(palette.secondaryAccent);
        tvPrompt.setTextColor(palette.textPrimary);
        btnFinishEarly.setTextColor(palette.textSecondary);

        TextView[] allTexts = {tvGameTitle, tvLevelBadge, tvTimer, tvScore, tvRuleHint, tvPrompt, tvFeedback};
        for (TextView tv : allTexts) {
            tv.setTypeface(activeTypeface);
        }
        btnFinishEarly.setTypeface(activeTypeface);
        btnActionPrimary.setTypeface(activeTypeface);
        btnActionSecondary.setTypeface(activeTypeface);

        tvGameTitle.setTextSize(17f * uiScale);
        tvLevelBadge.setTextSize(12f * uiScale);
        tvTimer.setTextSize(14f * uiScale);
        tvScore.setTextSize(14f * uiScale);
        tvRuleHint.setTextSize(12.5f * uiScale);
        tvPrompt.setTextSize(20f * uiScale);
        tvFeedback.setTextSize(13f * uiScale);
        btnFinishEarly.setTextSize(13f * uiScale);
        btnActionPrimary.setTextSize(15f * uiScale);
        btnActionSecondary.setTextSize(15f * uiScale);
    }

    private void updateScoreUi() {
        boolean en = "en".equals(lang);
        String comboStr = streakCombo >= 2 ? ("  🔥" + streakCombo + "x") : "";
        tvScore.setText((en ? ("PTS " + score) : ("امتیاز " + score)) + comboStr);
    }

    private void startRound() {
        handler.removeCallbacksAndMessages(null);
        tvFeedback.setText("");
        inputLocked = false;
        bottomActionRow.setVisibility(android.view.View.GONE);

        if ("kashi_hafezeh".equals(gameKey)) {
            setupMemoryMatrix();
        } else if ("n_back_farsi".equals(gameKey)) {
            setupNBackMatrix();
        } else if ("stroop_farsi".equals(gameKey)) {
            setupMovingBubbles(false);
        } else if ("sorat_gozini".equals(gameKey)) {
            setupMovingBubbles(true);
        } else {
            setupCardPuzzleRound();
        }
        ThemeAndStyleManager.animatePopIn(arenaHost, 40);
    }

    // 1. Memory Matrix (Lumosity Memory Matrix style: glowing tiles in a dynamic grid!)
    private void setupMemoryMatrix() {
        boolean en = "en".equals(lang);
        int gridSize = currentLevel >= 12 ? 4 : 3;
        int targetCount = Math.min(6, 2 + (currentLevel + 2) / 4);

        matrixTargetSet.clear();
        matrixFoundSet.clear();
        while (matrixTargetSet.size() < targetCount) {
            matrixTargetSet.add(rnd.nextInt(gridSize * gridSize));
        }

        arenaView.setGridMode(gridSize, gridSize, null);
        arenaView.setHighlightedCells(new ArrayList<>(matrixTargetSet));
        inputLocked = true;

        tvRuleHint.setText(en ? "MEMORY MATRIX" : "ماتریس حافظه دیداری");
        tvPrompt.setText(en ? ("Memorize " + targetCount + " glowing tiles") : ("الگوی " + targetCount + " کاشی را به خاطر بسپارید"));

        long showMs = Math.max(900L, 1650L - currentLevel * 30L);
        handler.postDelayed(() -> {
            arenaView.setHighlightedCells(null);
            inputLocked = false;
            tvPrompt.setText(en ? ("Tap the " + targetCount + " tiles!") : ("آن " + targetCount + " کاشی را انتخاب کنید!"));
        }, showMs);
    }

    // 2. N-Back Grid & Sequence (Lumosity-style pulsing cells + Match / No Match controls)
    private void setupNBackMatrix() {
        boolean en = "en".equals(lang);
        int gridSize = 3;
        int nStep = currentLevel >= 10 ? 2 : 1;
        int cellIdx = rnd.nextInt(gridSize * gridSize);
        nBackCurrentMatch = false;

        if (sequenceOrder.size() >= nStep) {
            if (rnd.nextBoolean()) {
                cellIdx = sequenceOrder.get(sequenceOrder.size() - nStep);
                nBackCurrentMatch = true;
            } else {
                int prev = sequenceOrder.get(sequenceOrder.size() - nStep);
                if (cellIdx == prev) cellIdx = (cellIdx + 1) % (gridSize * gridSize);
                nBackCurrentMatch = false;
            }
        }
        sequenceOrder.add(cellIdx);

        String[] labels = new String[gridSize * gridSize];
        for (int i = 0; i < labels.length; i++) labels[i] = "";
        labels[cellIdx] = String.valueOf(sequenceOrder.size());

        arenaView.setGridMode(gridSize, gridSize, labels);
        List<Integer> hi = new ArrayList<>();
        hi.add(cellIdx);
        arenaView.setHighlightedCells(hi);

        tvRuleHint.setText(en ? (nStep + "-BACK SPATIAL MEMORY") : ("حافظه مکانی " + nStep + "-Back"));
        tvPrompt.setText(en
                ? ("Same tile as " + nStep + " step(s) ago?")
                : ("همان کاشی " + nStep + " گام قبل است؟"));

        bottomActionRow.setVisibility(android.view.View.VISIBLE);
        btnActionPrimary.setText(en ? "MATCH" : "تطابق دارد");
        btnActionSecondary.setText(en ? "DIFFERENT" : "متفاوت است");

        btnActionPrimary.setBackground(ThemeAndStyleManager.makeButtonDrawable(palette.accentColor, 14f, this));
        btnActionPrimary.setTextColor(darkMode ? 0xFF080D1A : 0xFFFFFFFF);
        btnActionSecondary.setBackground(ThemeAndStyleManager.makeCardDrawable(palette.cardColor, palette.strokeColor, 14f, this));
        btnActionSecondary.setTextColor(palette.textPrimary);

        btnActionPrimary.setOnClickListener(v -> completeTurn(nBackCurrentMatch));
        btnActionSecondary.setOnClickListener(v -> completeTurn(!nBackCurrentMatch));
    }

    // 3. Dynamic Moving Bubbles (Parity Hunter & Speed Selection)
    private void setupMovingBubbles(boolean largestMode) {
        boolean en = "en".equals(lang);
        List<LumosityArenaView.MovingBubble> list = new ArrayList<>();
        int count = Math.min(7, 4 + currentLevel / 5);

        if (largestMode) {
            int maxVal = 15 + currentLevel * 4 + rnd.nextInt(30) + 10;
            requiredBubblesToClear = 1;
            clearedBubblesCount = 0;

            List<Integer> vals = new ArrayList<>();
            vals.add(maxVal);
            while (vals.size() < count) {
                int cand = Math.max(1, maxVal - (rnd.nextInt(20) + 1));
                if (!vals.contains(cand)) vals.add(cand);
            }
            Collections.shuffle(vals, rnd);

            tvRuleHint.setText(en ? "SPEED HUNT" : "شکار سریع دیداری");
            tvPrompt.setText(en ? "Tap the LARGEST moving orb!" : "بزرگ‌ترین گوی متحرک را بزنید!");

            int[] paletteColors = {0xFF00E5B8, 0xFFFFB020, 0xFF7C6BFF, 0xFF38BDF8};
            for (int i = 0; i < vals.size(); i++) {
                int val = vals.get(i);
                boolean isTarget = (val == maxVal);
                float speed = 0.14f + currentLevel * 0.008f;
                float vx = (rnd.nextBoolean() ? 1 : -1) * (speed * (0.6f + rnd.nextFloat() * 0.7f));
                float vy = (rnd.nextBoolean() ? 1 : -1) * (speed * (0.6f + rnd.nextFloat() * 0.7f));
                float x = 0.2f + rnd.nextFloat() * 0.6f;
                float y = 0.22f + rnd.nextFloat() * 0.56f;
                list.add(new LumosityArenaView.MovingBubble(i, x, y, vx, vy, isTarget,
                        paletteColors[i % paletteColors.length], String.valueOf(val)));
            }
        } else {
            boolean evenRule = rnd.nextBoolean();
            int targetCount = 2;
            requiredBubblesToClear = targetCount;
            clearedBubblesCount = 0;

            List<Integer> nums = new ArrayList<>();
            while (nums.size() < targetCount) {
                int cand = rnd.nextInt(80) + 10;
                if (evenRule ? (cand % 2 == 0) : (cand % 2 != 0)) {
                    if (!nums.contains(cand)) nums.add(cand);
                }
            }
            while (nums.size() < count) {
                int cand = rnd.nextInt(80) + 10;
                if (evenRule ? (cand % 2 != 0) : (cand % 2 == 0)) {
                    if (!nums.contains(cand)) nums.add(cand);
                }
            }
            Collections.shuffle(nums, rnd);

            tvRuleHint.setText(en ? "SELECTIVE ATTENTION" : "توجه انتخابی پویا");
            tvPrompt.setText(en
                    ? ("Tap BOTH " + (evenRule ? "EVEN" : "ODD") + " orbs!")
                    : ("هر ۲ گویِ «" + (evenRule ? "زوج" : "فرد") + "» را بزنید!"));

            int[] paletteColors = {0xFF00E5B8, 0xFFFFB020, 0xFF7C6BFF, 0xFFFF4D79};
            for (int i = 0; i < nums.size(); i++) {
                int val = nums.get(i);
                boolean isTarget = evenRule ? (val % 2 == 0) : (val % 2 != 0);
                float speed = 0.13f + currentLevel * 0.007f;
                float vx = (rnd.nextBoolean() ? 1 : -1) * (speed * (0.6f + rnd.nextFloat() * 0.7f));
                float vy = (rnd.nextBoolean() ? 1 : -1) * (speed * (0.6f + rnd.nextFloat() * 0.7f));
                float x = 0.2f + rnd.nextFloat() * 0.6f;
                float y = 0.22f + rnd.nextFloat() * 0.56f;
                list.add(new LumosityArenaView.MovingBubble(i, x, y, vx, vy, isTarget,
                        paletteColors[i % paletteColors.length], String.valueOf(val)));
            }
        }

        arenaView.setMovingBubblesMode(list, true);
    }

    // 4. Visual Choice Cards (Lumosity-style tactile cards with geometric badges & colors)
    private void setupCardPuzzleRound() {
        PersianPuzzleBank.Question q;
        if ("nahamahang".equals(gameKey)) {
            q = PersianPuzzleBank.generateNahamahang(rnd, lang);
        } else if ("vazn_ghafiyeh".equals(gameKey)) {
            q = PersianPuzzleBank.generateVaznGhafiyeh(rnd, lang);
        } else if ("olgoo_shomar".equals(gameKey)) {
            q = PersianPuzzleBank.generateOlgooShomar(rnd, currentLevel, lang);
        } else if ("hesab_zehn".equals(gameKey)) {
            q = PersianPuzzleBank.generateHesabZehn(rnd, currentLevel, lang);
        } else if ("ghanoon_saz".equals(gameKey)) {
            boolean matchByColor = (totalAnswered / 2) % 2 == 0;
            q = PersianPuzzleBank.generateGhanoonSaz(rnd, matchByColor, lang);
        } else {
            q = PersianPuzzleBank.generateHamKhanevadeh(rnd, lang);
        }

        tvRuleHint.setText(q.hint);
        tvPrompt.setText(q.prompt);
        currentCorrectIndex = q.correctIndex;

        List<LumosityArenaView.ChoiceCard> cards = new ArrayList<>();
        int[] cardAccents = {0xFF00E5B8, 0xFFFFB020, 0xFF7C6BFF, 0xFFFF4D79};
        for (int i = 0; i < q.options.size(); i++) {
            String opt = q.options.get(i);
            int color = "ghanoon_saz".equals(gameKey)
                    ? PersianPuzzleBank.getColorHexByName(opt)
                    : cardAccents[i % cardAccents.length];
            String sub = "en".equals(lang) ? "TAP CARD" : "انتخاب کارت";
            cards.add(new LumosityArenaView.ChoiceCard(opt, sub, color, i % 4));
        }
        arenaView.setChoiceCardsMode(cards);
    }

    @Override
    public void onTileTapped(int index) {
        if (inputLocked || !"kashi_hafezeh".equals(gameKey)) return;
        boolean en = "en".equals(lang);

        if (matrixTargetSet.contains(index)) {
            if (!matrixFoundSet.contains(index)) {
                matrixFoundSet.add(index);
                arenaView.markCellResult(index, true);
                if (matrixFoundSet.size() == matrixTargetSet.size()) {
                    completeTurn(true);
                }
            }
        } else {
            arenaView.markCellResult(index, false);
            for (int t : matrixTargetSet) arenaView.markCellResult(t, true);
            tvFeedback.setText(en ? "Missed tile!" : "کاشی اشتباه بود!");
            completeTurn(false);
        }
    }

    @Override
    public void onBubbleTapped(int id, boolean isTarget) {
        if (inputLocked) return;
        if (isTarget) {
            clearedBubblesCount++;
            playFeedback(true);
            if (clearedBubblesCount >= requiredBubblesToClear) {
                arenaView.stopMotion();
                completeTurn(true);
            }
        } else {
            arenaView.stopMotion();
            completeTurn(false);
        }
    }

    @Override
    public void onChoiceCardTapped(int index) {
        if (inputLocked) return;
        completeTurn(index == currentCorrectIndex);
    }

    private void completeTurn(boolean isCorrect) {
        if (inputLocked) return;
        inputLocked = true;
        totalAnswered++;
        boolean en = "en".equals(lang);

        if (isCorrect) {
            correctAnswered++;
            streakCombo++;
            int bonus = Math.min(25, streakCombo * 3);
            score += 20 + (currentLevel * 4) + bonus;
            tvFeedback.setText(en ? ("NICE! +" + (20 + currentLevel * 4 + bonus)) : ("عالی! +" + (20 + currentLevel * 4 + bonus)));
            tvFeedback.setTextColor(0xFF10B981);
            playFeedback(true);
        } else {
            streakCombo = 0;
            score = Math.max(0, score - 5);
            tvFeedback.setText(en ? "TRY AGAIN" : "دقت کنید!");
            tvFeedback.setTextColor(0xFFFF4D79);
            playFeedback(false);
        }
        updateScoreUi();

        handler.postDelayed(this::startRound, 520);
    }

    private void playFeedback(boolean success) {
        if (!soundHaptic) return;
        try {
            Vibrator vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vib != null && vib.hasVibrator()) {
                vib.vibrate(VibrationEffect.createOneShot(
                        success ? 35 : 95,
                        VibrationEffect.DEFAULT_AMPLITUDE
                ));
            }
            ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_MUSIC, 55);
            tg.startTone(success ? ToneGenerator.TONE_PROP_ACK : ToneGenerator.TONE_PROP_NACK, 110);
        } catch (Exception ignored) {
        }
    }

    private void finishAndSaveSession() {
        arenaView.stopMotion();
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        handler.removeCallbacksAndMessages(null);

        double accuracy = totalAnswered > 0 ? ((double) correctAnswered / totalAnswered) : 0.0;
        int nextLevel = storage.recordSessionAndAdaptLevel(gameKey, skillKey, score, accuracy, currentLevel);
        boolean en = "en".equals(lang);

        String msg = en
                ? ("Session saved! Score: " + score + " • Next LV: " + nextLevel)
                : ("ثبت شد! امتیاز: " + score + " • سطح بعدی: " + nextLevel);
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        arenaView.stopMotion();
        if (timer != null) timer.cancel();
        handler.removeCallbacksAndMessages(null);
    }
}
