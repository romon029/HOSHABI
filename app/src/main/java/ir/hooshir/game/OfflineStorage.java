package ir.hooshir.game;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class OfflineStorage extends SQLiteOpenHelper {

    public static final int MAX_LEVEL = 20;
    private static final String DB_NAME = "hooshir_v4_lumosity.db";
    private static final int DB_VERSION = 1;
    private static final String PREFS_NAME = "hooshir_v4_panel_prefs";

    private static final String[] ALL_GAME_KEYS = {
        "n_back_farsi",
        "kashi_hafezeh",
        "stroop_farsi",
        "ghanoon_saz",
        "hesab_zehn",
        "ham_khanevadeh",
        "nahamahang",
        "vazn_ghafiyeh",
        "olgoo_shomar",
        "sorat_gozini"
    };

    private static final String[] SKILL_KEYS = {
        "working_memory",
        "visual_memory",
        "selective_attention",
        "cognitive_flexibility",
        "problem_solving",
        "language_skill"
    };

    private final Context appContext;

    public OfflineStorage(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.appContext = context.getApplicationContext();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE sessions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "game_key TEXT," +
                "skill_name TEXT," +
                "score INTEGER," +
                "accuracy REAL," +
                "level_reached INTEGER," +
                "played_date TEXT)");

        db.execSQL("CREATE TABLE game_state (" +
                "game_key TEXT PRIMARY KEY," +
                "current_level INTEGER," +
                "best_score INTEGER)");

        for (String k : ALL_GAME_KEYS) {
            ContentValues cv = new ContentValues();
            cv.put("game_key", k);
            cv.put("current_level", 1);
            cv.put("best_score", 0);
            db.insert("game_state", null, cv);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS sessions");
        db.execSQL("DROP TABLE IF EXISTS game_state");
        onCreate(db);
    }

    public static String localizeSkillName(String skillKey, String lang) {
        boolean en = "en".equals(lang);
        switch (skillKey) {
            case "working_memory":
                return en ? "Working Memory" : "حافظه کاری";
            case "visual_memory":
                return en ? "Memory Matrix" : "ماتریس حافظه";
            case "selective_attention":
                return en ? "Attention & Focus" : "توجه و تمرکز";
            case "cognitive_flexibility":
                return en ? "Flexibility" : "انعطاف شناختی";
            case "problem_solving":
                return en ? "Problem Solving" : "حل مسئله";
            default:
                return en ? "Word & Verbal" : "زبان و واژگان";
        }
    }

    public int getDailyGoal() {
        SharedPreferences sp = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.getInt("daily_goal", 3);
    }

    public int incrementDailyGoal() {
        SharedPreferences sp = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int next = sp.getInt("daily_goal", 3) + 1;
        if (next > 8) next = 2;
        sp.edit().putInt("daily_goal", next).apply();
        return next;
    }

    public int getTodaySessionsCount() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM sessions WHERE played_date=?", new String[]{today});
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public int getTotalSessionsCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM sessions", null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public double getAverageAccuracyPercent() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT AVG(accuracy) FROM sessions", null);
        double avg = 0.0;
        if (c.moveToFirst() && !c.isNull(0)) {
            avg = c.getDouble(0) * 100.0;
        }
        c.close();
        return avg;
    }

    public int getCurrentLevel(String gameKey) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT current_level FROM game_state WHERE game_key=?", new String[]{gameKey});
        int level = 1;
        if (c.moveToFirst()) {
            level = c.getInt(0);
        }
        c.close();
        return Math.max(1, Math.min(MAX_LEVEL, level));
    }

    public int getBestScore(String gameKey) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT best_score FROM game_state WHERE game_key=?", new String[]{gameKey});
        int best = 0;
        if (c.moveToFirst()) {
            best = c.getInt(0);
        }
        c.close();
        return best;
    }

    public int recordSessionAndAdaptLevel(String gameKey, String skillKey, int score, double accuracy, int levelUsed) {
        SQLiteDatabase db = getWritableDatabase();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

        ContentValues session = new ContentValues();
        session.put("game_key", gameKey);
        session.put("skill_name", skillKey);
        session.put("score", score);
        session.put("accuracy", accuracy);
        session.put("level_reached", levelUsed);
        session.put("played_date", today);
        db.insert("sessions", null, session);

        int nextLevel = levelUsed;
        if (accuracy >= 0.78) {
            nextLevel = Math.min(MAX_LEVEL, levelUsed + 1);
        } else if (accuracy < 0.45 && levelUsed > 1) {
            nextLevel = levelUsed - 1;
        }

        int prevBest = getBestScore(gameKey);
        int newBest = Math.max(prevBest, score);

        ContentValues state = new ContentValues();
        state.put("current_level", nextLevel);
        state.put("best_score", newBest);
        int updated = db.update("game_state", state, "game_key=?", new String[]{gameKey});
        if (updated == 0) {
            state.put("game_key", gameKey);
            db.insert("game_state", null, state);
        }

        return nextLevel;
    }

    public int getTotalScore() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COALESCE(SUM(score), 0) FROM sessions", null);
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close();
        return total;
    }

    public int getStreakDays() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT DISTINCT played_date FROM sessions ORDER BY played_date DESC", null);
        int streak = 0;
        long dayMs = 24L * 60L * 60L * 1000L;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        long expectedDay = System.currentTimeMillis();

        while (c.moveToNext()) {
            String dStr = c.getString(0);
            try {
                Date d = sdf.parse(dStr);
                if (d != null) {
                    String expStr = sdf.format(new Date(expectedDay));
                    String prevExpStr = sdf.format(new Date(expectedDay - dayMs));
                    if (streak == 0 && (dStr.equals(expStr) || dStr.equals(prevExpStr))) {
                        streak = 1;
                        expectedDay = d.getTime() - dayMs;
                    } else if (streak > 0 && dStr.equals(sdf.format(new Date(expectedDay)))) {
                        streak++;
                        expectedDay -= dayMs;
                    } else {
                        break;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        c.close();
        return streak;
    }

    public Map<String, Integer> getSkillScoresByKey() {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (String s : SKILL_KEYS) map.put(s, 0);

        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT skill_name, COALESCE(SUM(score), 0) FROM sessions GROUP BY skill_name", null);
        while (c.moveToNext()) {
            String k = c.getString(0);
            if (map.containsKey(k)) {
                map.put(k, c.getInt(1));
            }
        }
        c.close();
        return map;
    }

    public String getWeakestSkillKey() {
        Map<String, Integer> map = getSkillScoresByKey();
        String weakest = SKILL_KEYS[0];
        int minScore = Integer.MAX_VALUE;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            if (e.getValue() < minScore) {
                minScore = e.getValue();
                weakest = e.getKey();
            }
        }
        return weakest;
    }

    public int[] getLast7DaysScores(String[] outLabels, String lang) {
        int[] scores = new int[7];
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String[] faShort = {"ی", "د", "س", "چ", "پ", "ج", "ش"};
        String[] enShort = {"S", "M", "T", "W", "T", "F", "S"};
        SQLiteDatabase db = getReadableDatabase();

        for (int i = 0; i < 7; i++) {
            int offsetDays = 6 - i;
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, -offsetDays);
            String dateKey = sdf.format(cal.getTime());
            if (outLabels != null && outLabels.length == 7) {
                int dow = cal.get(Calendar.DAY_OF_WEEK) - 1;
                outLabels[i] = "en".equals(lang) ? enShort[dow] : faShort[dow];
            }
            Cursor c = db.rawQuery("SELECT COALESCE(SUM(score), 0) FROM sessions WHERE played_date=?", new String[]{dateKey});
            if (c.moveToFirst()) {
                scores[i] = c.getInt(0);
            }
            c.close();
        }
        return scores;
    }

    public String exportBackupJson(Context context) throws Exception {
        SQLiteDatabase db = getReadableDatabase();
        JSONObject root = new JSONObject();

        JSONArray statesArr = new JSONArray();
        Cursor gs = db.rawQuery("SELECT game_key, current_level, best_score FROM game_state", null);
        while (gs.moveToNext()) {
            JSONObject obj = new JSONObject();
            obj.put("game_key", gs.getString(0));
            obj.put("current_level", gs.getInt(1));
            obj.put("best_score", gs.getInt(2));
            statesArr.put(obj);
        }
        gs.close();

        JSONArray sessionsArr = new JSONArray();
        Cursor s = db.rawQuery("SELECT game_key, skill_name, score, accuracy, level_reached, played_date FROM sessions", null);
        while (s.moveToNext()) {
            JSONObject obj = new JSONObject();
            obj.put("game_key", s.getString(0));
            obj.put("skill_name", s.getString(1));
            obj.put("score", s.getInt(2));
            obj.put("accuracy", s.getDouble(3));
            obj.put("level_reached", s.getInt(4));
            obj.put("played_date", s.getString(5));
            sessionsArr.put(obj);
        }
        s.close();

        root.put("game_state", statesArr);
        root.put("sessions", sessionsArr);

        File backupFile = new File(context.getExternalFilesDir(null), "hooshir_v4_backup.json");
        if (backupFile.getParentFile() != null && !backupFile.getParentFile().exists()) {
            backupFile.getParentFile().mkdirs();
        }
        try (FileOutputStream fos = new FileOutputStream(backupFile)) {
            fos.write(root.toString(2).getBytes(StandardCharsets.UTF_8));
        }
        return backupFile.getAbsolutePath();
    }

    public boolean restoreBackupJson(Context context) throws Exception {
        File backupFile = new File(context.getExternalFilesDir(null), "hooshir_v4_backup.json");
        if (!backupFile.exists()) return false;

        byte[] bytes = new byte[(int) backupFile.length()];
        try (FileInputStream fis = new FileInputStream(backupFile)) {
            int read = fis.read(bytes);
            if (read <= 0) return false;
        }
        String jsonStr = new String(bytes, StandardCharsets.UTF_8);
        JSONObject root = new JSONObject(jsonStr);

        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("game_state", null, null);
            db.delete("sessions", null, null);

            JSONArray statesArr = root.optJSONArray("game_state");
            if (statesArr != null) {
                for (int i = 0; i < statesArr.length(); i++) {
                    JSONObject o = statesArr.getJSONObject(i);
                    ContentValues cv = new ContentValues();
                    cv.put("game_key", o.getString("game_key"));
                    cv.put("current_level", Math.min(MAX_LEVEL, Math.max(1, o.getInt("current_level"))));
                    cv.put("best_score", o.getInt("best_score"));
                    db.insert("game_state", null, cv);
                }
            }

            JSONArray sessionsArr = root.optJSONArray("sessions");
            if (sessionsArr != null) {
                for (int i = 0; i < sessionsArr.length(); i++) {
                    JSONObject o = sessionsArr.getJSONObject(i);
                    ContentValues cv = new ContentValues();
                    cv.put("game_key", o.getString("game_key"));
                    cv.put("skill_name", o.getString("skill_name"));
                    cv.put("score", o.getInt("score"));
                    cv.put("accuracy", o.getDouble("accuracy"));
                    cv.put("level_reached", o.getInt("level_reached"));
                    cv.put("played_date", o.getString("played_date"));
                    db.insert("sessions", null, cv);
                }
            }
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }
}
