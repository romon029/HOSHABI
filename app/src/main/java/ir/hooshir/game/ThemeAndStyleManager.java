package ir.hooshir.game;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import java.util.Locale;

public class ThemeAndStyleManager {

    private static final String PREFS = "hooshir_v4_lumosity_prefs";
    private static final String KEY_LANG = "lang";
    private static final String KEY_DARK = "dark_mode";
    private static final String KEY_FONT = "font_idx";
    private static final String KEY_THEME = "theme_idx";

    public static class GameThemePalette {
        public final String nameFa;
        public final String nameEn;
        public final int bgColor;
        public final int cardColor;
        public final int strokeColor;
        public final int accentColor;
        public final int secondaryAccent;
        public final int textPrimary;
        public final int textSecondary;

        public GameThemePalette(String nameFa, String nameEn, int bgColor, int cardColor,
                                int strokeColor, int accentColor, int secondaryAccent,
                                int textPrimary, int textSecondary) {
            this.nameFa = nameFa;
            this.nameEn = nameEn;
            this.bgColor = bgColor;
            this.cardColor = cardColor;
            this.strokeColor = strokeColor;
            this.accentColor = accentColor;
            this.secondaryAccent = secondaryAccent;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
        }
    }

    public static final String[] FONT_NAMES_FA = {
        "سنس مدرن (Sans-Serif)",
        "کلاسیک سریف (Serif)",
        "فشرده مدرن (Condensed)",
        "ماشین‌تحریر (Monospace)",
        "خوش‌خط و رسمی (Serif Bold)"
    };

    public static final String[] FONT_NAMES_EN = {
        "Modern Sans",
        "Classic Serif",
        "Condensed Pro",
        "Mono Code",
        "Editorial Serif"
    };

    public static GameThemePalette getPalette(int themeIdx, boolean darkMode) {
        int idx = ((themeIdx % 5) + 5) % 5;
        if (darkMode) {
            switch (idx) {
                case 0:
                    return new GameThemePalette("استودیو لومو فیروزه‌ای", "Lumo Teal Studio",
                            0xFF080D1A, 0xFF111B33, 0xFF22335C, 0xFF00E5B8, 0xFFFFB020, 0xFFF8FAFC, 0xFF94A3B8);
                case 1:
                    return new GameThemePalette("کهکشان نیلی", "Cosmic Indigo",
                            0xFF0B0D24, 0xFF161A42, 0xFF2B3275, 0xFF7C6BFF, 0xFF38BDF8, 0xFFF8FAFC, 0xFFA5B4FC);
                case 2:
                    return new GameThemePalette("جنگل زمردی", "Emerald Lab",
                            0xFF071A14, 0xFF0F2E24, 0xFF1B4D3E, 0xFF10B981, 0xFFFBBF24, 0xFFECFDF5, 0xFF86EFAC);
                case 3:
                    return new GameThemePalette("طلای کهربایی", "Amber Pulse",
                            0xFF17100A, 0xFF291D12, 0xFF47321F, 0xFFFFB020, 0xFFFF4D79, 0xFFFFFBEB, 0xFFFCD34D);
                default:
                    return new GameThemePalette("نئون یاقوتی", "Ruby Neon",
                            0xFF160B12, 0xFF291421, 0xFF4A233B, 0xFFFF4D79, 0xFF00E5B8, 0xFFFFF1F2, 0xFFFDA4AF);
            }
        } else {
            switch (idx) {
                case 0:
                    return new GameThemePalette("استودیو لومو فیروزه‌ای", "Lumo Teal Studio",
                            0xFFF2F6FC, 0xFFFFFFFF, 0xFFCBD5E1, 0xFF009E82, 0xFFE59400, 0xFF0F172A, 0xFF475569);
                case 1:
                    return new GameThemePalette("کهکشان نیلی", "Cosmic Indigo",
                            0xFFEEF2FF, 0xFFFFFFFF, 0xFFC7D2FE, 0xFF4F46E5, 0xFF0284C7, 0xFF1E1B4B, 0xFF4338CA);
                case 2:
                    return new GameThemePalette("جنگل زمردی", "Emerald Lab",
                            0xFFECFDF5, 0xFFFFFFFF, 0xFFA7F3D0, 0xFF059669, 0xFFD97706, 0xFF064E3B, 0xFF047857);
                case 3:
                    return new GameThemePalette("طلای کهربایی", "Amber Pulse",
                            0xFFFFFBEB, 0xFFFFFFFF, 0xFFFDE68A, 0xFFD97706, 0xFFE11D48, 0xFF451A03, 0xFF92400E);
                default:
                    return new GameThemePalette("نئون یاقوتی", "Ruby Neon",
                            0xFFFFF1F2, 0xFFFFFFFF, 0xFFFECDD3, 0xFFE11D48, 0xFF009E82, 0xFF4C0519, 0xFF9F1239);
            }
        }
    }

    public static Typeface getTypeface(int fontIdx) {
        int idx = ((fontIdx % 5) + 5) % 5;
        switch (idx) {
            case 0:
                return Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL);
            case 1:
                return Typeface.create(Typeface.SERIF, Typeface.NORMAL);
            case 2:
                return Typeface.create("sans-serif-condensed", Typeface.NORMAL);
            case 3:
                return Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL);
            default:
                return Typeface.create(Typeface.SERIF, Typeface.BOLD);
        }
    }

    public static String getLang(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY_LANG, "fa");
    }

    public static void setLang(Context ctx, String lang) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_LANG, lang).apply();
    }

    public static boolean isDarkMode(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_DARK, true);
    }

    public static void setDarkMode(Context ctx, boolean dark) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_DARK, dark).apply();
    }

    public static int getFontIndex(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getInt(KEY_FONT, 0);
    }

    public static void cycleFontIndex(Context ctx) {
        int next = (getFontIndex(ctx) + 1) % 5;
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_FONT, next).apply();
    }

    public static int getThemeIndex(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getInt(KEY_THEME, 0);
    }

    public static void cycleThemeIndex(Context ctx) {
        int next = (getThemeIndex(ctx) + 1) % 5;
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_THEME, next).apply();
    }

    public static Context applyLocale(Context base) {
        String lang = getLang(base);
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Configuration cfg = new Configuration(base.getResources().getConfiguration());
        cfg.setLocale(locale);
        cfg.setLayoutDirection(locale);
        return base.createConfigurationContext(cfg);
    }

    public static int getLayoutDirection(Context ctx) {
        return "en".equals(getLang(ctx)) ? View.LAYOUT_DIRECTION_LTR : View.LAYOUT_DIRECTION_RTL;
    }

    public static GradientDrawable makeCardDrawable(int fillColor, int strokeColor, float radiusDp, Context ctx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setStroke(dpToPx(ctx, 1.5f), strokeColor);
        gd.setCornerRadius(dpToPx(ctx, radiusDp));
        return gd;
    }

    public static GradientDrawable makeButtonDrawable(int fillColor, float radiusDp, Context ctx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(dpToPx(ctx, radiusDp));
        return gd;
    }

    public static void animatePopIn(View v, long delayMs) {
        v.setAlpha(0f);
        v.setScaleX(0.92f);
        v.setScaleY(0.92f);
        v.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(delayMs)
                .setDuration(260)
                .setInterpolator(new OvershootInterpolator(1.1f))
                .start();
    }

    public static int dpToPx(Context ctx, float dp) {
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        return Math.max(1, Math.round(dp * dm.density));
    }

    public static float getResponsiveScale(Activity act) {
        DisplayMetrics dm = act.getResources().getDisplayMetrics();
        float widthDp = dm.widthPixels / dm.density;
        if (widthDp >= 720f) return 1.25f;
        if (widthDp >= 600f) return 1.15f;
        if (widthDp <= 340f) return 0.90f;
        return 1.0f;
    }

    public static int getHorizontalPaddingDp(Activity act) {
        DisplayMetrics dm = act.getResources().getDisplayMetrics();
        float widthDp = dm.widthPixels / dm.density;
        if (widthDp >= 600f) return 28;
        if (widthDp <= 340f) return 12;
        return 16;
    }
}
