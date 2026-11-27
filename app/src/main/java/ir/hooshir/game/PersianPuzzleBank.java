package ir.hooshir.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class PersianPuzzleBank {

    public static class Question {
        public final String prompt;
        public final String hint;
        public final List<String> options;
        public final int correctIndex;

        public Question(String prompt, String hint, List<String> options, int correctIndex) {
            this.prompt = prompt;
            this.hint = hint;
            this.options = options;
            this.correctIndex = correctIndex;
        }
    }

    private static final String[][] WORD_FAMILIES_FA = {
        {"کتاب", "کتابخانه", "کتابچه", "مکتب"},
        {"علم", "عالم", "معلوم", "تعلیم"},
        {"نور", "منور", "نورانیت", "تنویر"},
        {"سفر", "مسافر", "مسافرت", "سفره"},
        {"فکر", "تفکر", "متفکر", "فکاهی"},
        {"عقل", "عاقل", "معقول", "عقیق"},
        {"هنر", "هنرمند", "هنرستان", "نهر"},
        {"شعر", "شاعر", "اشعار", "شعور"}
    };

    private static final String[][] WORD_FAMILIES_EN = {
        {"Act", "Action", "Active", "Actor"},
        {"Play", "Player", "Playful", "Plate"},
        {"Care", "Careful", "Careless", "Carrot"},
        {"Move", "Movement", "Moving", "Movie"},
        {"Think", "Thinker", "Thinking", "Thing"},
        {"Build", "Builder", "Building", "Built"}
    };

    private static final String[][] ODD_ONE_OUT_FA = {
        {"انار", "پسته", "زعفران", "تبلت"},
        {"حافظ", "سعدی", "فردوسی", "کیبورد"},
        {"اصفهان", "شیراز", "تبریز", "اقیانوس"},
        {"تار", "سنتور", "کمانچه", "پلوپز"},
        {"بهار", "تابستان", "پاییز", "ساعت"}
    };

    private static final String[][] ODD_ONE_OUT_EN = {
        {"Apple", "Banana", "Mango", "Laptop"},
        {"Piano", "Violin", "Flute", "Toaster"},
        {"Mars", "Venus", "Jupiter", "Umbrella"},
        {"Summer", "Winter", "Autumn", "Clock"}
    };

    private static final String[][] RHYME_GROUPS_FA = {
        {"بهار", "یار", "تار", "دیوار"},
        {"شب", "لب", "تب", "باد"},
        {"دل", "گل", "پل", "سنگ"},
        {"ماه", "راه", "گاه", "آب"},
        {"باد", "یاد", "شاد", "ابر"}
    };

    private static final String[][] RHYME_GROUPS_EN = {
        {"Light", "Night", "Sight", "River"},
        {"Star", "Car", "Far", "Tree"},
        {"Blue", "True", "Glue", "Stone"},
        {"Rain", "Train", "Brain", "Cloud"}
    };

    private static final String[] COLOR_NAMES_FA = {"قرمز", "آبی", "سبز", "زرد"};
    private static final String[] COLOR_NAMES_EN = {"Red", "Blue", "Green", "Yellow"};
    private static final int[] COLOR_HEX = {0xFFFF4D79, 0xFF38BDF8, 0xFF00E5B8, 0xFFFFB020};

    public static Question generateHamKhanevadeh(Random rnd, String lang) {
        boolean en = "en".equals(lang);
        String[][] bank = en ? WORD_FAMILIES_EN : WORD_FAMILIES_FA;
        int idx = rnd.nextInt(bank.length);
        String[] family = bank[idx];
        String distractor = family[3];

        List<String> opts = new ArrayList<>();
        opts.add(family[rnd.nextInt(3)]);
        opts.add(distractor);

        while (opts.size() < 4) {
            int otherIdx = rnd.nextInt(bank.length);
            if (otherIdx != idx) {
                String candidate = bank[otherIdx][rnd.nextInt(4)];
                if (!opts.contains(candidate)) opts.add(candidate);
            }
        }
        Collections.shuffle(opts, rnd);
        String prompt = en
                ? "Odd one out for «" + distractor + "»"
                : "ناهماهنگ با «" + distractor + "»";
        String hint = en ? "Word Family" : "هم‌خانواده واژگان";
        return new Question(prompt, hint, opts, opts.indexOf(distractor));
    }

    public static Question generateNahamahang(Random rnd, String lang) {
        boolean en = "en".equals(lang);
        String[][] bank = en ? ODD_ONE_OUT_EN : ODD_ONE_OUT_FA;
        String[] group = bank[rnd.nextInt(bank.length)];
        String odd = group[3];
        List<String> opts = new ArrayList<>(Arrays.asList(group[0], group[1], group[2], odd));
        Collections.shuffle(opts, rnd);
        String prompt = en ? "Which card breaks the group?" : "کدام کارت از گروه خارج است؟";
        String hint = en ? "Category Match" : "تشخیص دسته‌بندی";
        return new Question(prompt, hint, opts, opts.indexOf(odd));
    }

    public static Question generateVaznGhafiyeh(Random rnd, String lang) {
        boolean en = "en".equals(lang);
        String[][] bank = en ? RHYME_GROUPS_EN : RHYME_GROUPS_FA;
        int groupIdx = rnd.nextInt(bank.length);
        String[] rg = bank[groupIdx];
        String targetRhyming = rg[rnd.nextInt(3)];
        String nonRhyming = rg[3];

        List<String> opts = new ArrayList<>();
        opts.add(targetRhyming);
        opts.add(nonRhyming);
        while (opts.size() < 4) {
            int other = rnd.nextInt(bank.length);
            if (other != groupIdx) {
                String cand = bank[other][rnd.nextInt(3)];
                if (!opts.contains(cand)) opts.add(cand);
            }
        }
        Collections.shuffle(opts, rnd);
        String prompt = en
                ? "Rhymes with «" + rg[0] + "»"
                : "هم‌قافیه با «" + rg[0] + "»";
        String hint = en ? "Rhyme & Sound" : "قافیه‌سنج آوایی";
        return new Question(prompt, hint, opts, opts.indexOf(targetRhyming));
    }

    public static Question generateOlgooShomar(Random rnd, int level, String lang) {
        boolean en = "en".equals(lang);
        int start = rnd.nextInt(10) + 1;
        int step = 2 + (level / 3);
        boolean geometric = level >= 8 && rnd.nextBoolean();

        int a1 = start;
        int a2 = geometric ? a1 * 2 : a1 + step;
        int a3 = geometric ? a2 * 2 : a2 + step;
        int ans = geometric ? a3 * 2 : a3 + step;

        String prompt = a1 + "  →  " + a2 + "  →  " + a3 + "  →  ?";
        List<String> opts = new ArrayList<>();
        opts.add(String.valueOf(ans));
        while (opts.size() < 4) {
            int delta = rnd.nextInt(9) - 4;
            int cand = Math.max(1, ans + (delta == 0 ? 3 : delta));
            String s = String.valueOf(cand);
            if (!opts.contains(s)) opts.add(s);
        }
        Collections.shuffle(opts, rnd);
        return new Question(prompt, en ? "Pattern Sequence" : "الگوشمار منطقی", opts, opts.indexOf(String.valueOf(ans)));
    }

    public static Question generateHesabZehn(Random rnd, int level, String lang) {
        boolean en = "en".equals(lang);
        int maxNum = 12 + level * 5;
        int a = rnd.nextInt(maxNum) + 2;
        int b = rnd.nextInt(maxNum) + 2;
        boolean multiply = level >= 6 && rnd.nextInt(3) == 0;
        int ans;
        String prompt;

        if (multiply) {
            int x = rnd.nextInt(6 + level / 2) + 2;
            int y = rnd.nextInt(8) + 2;
            ans = x * y;
            prompt = x + " × " + y + " = ?";
        } else if (rnd.nextBoolean()) {
            ans = a + b;
            prompt = a + " + " + b + " = ?";
        } else {
            int big = Math.max(a, b);
            int small = Math.min(a, b);
            ans = Math.max(1, big - small);
            prompt = big + " - " + small + " = ?";
        }

        List<String> opts = new ArrayList<>();
        opts.add(String.valueOf(ans));
        while (opts.size() < 4) {
            int delta = rnd.nextInt(9) - 4;
            int cand = Math.max(0, ans + (delta == 0 ? 2 : delta));
            String s = String.valueOf(cand);
            if (!opts.contains(s)) opts.add(s);
        }
        Collections.shuffle(opts, rnd);
        return new Question(prompt, en ? "Speed Math" : "حساب ذهنی سریع", opts, opts.indexOf(String.valueOf(ans)));
    }

    public static Question generateGhanoonSaz(Random rnd, boolean matchByColor, String lang) {
        boolean en = "en".equals(lang);
        String[] names = en ? COLOR_NAMES_EN : COLOR_NAMES_FA;
        int wordColorIdx = rnd.nextInt(names.length);
        int inkColorIdx = rnd.nextInt(names.length);
        String prompt = names[wordColorIdx];
        String hint = en
                ? (matchByColor ? "RULE: INK COLOR" : "RULE: WORD MEANING")
                : (matchByColor ? "قانون: رنگ نوشتار" : "قانون: معنی واژه");
        int targetIdx = matchByColor ? inkColorIdx : wordColorIdx;
        String targetName = names[targetIdx];

        List<String> opts = new ArrayList<>(Arrays.asList(names));
        Collections.shuffle(opts, rnd);
        return new Question(prompt, hint, opts, opts.indexOf(targetName));
    }

    public static int getColorHexByName(String name) {
        for (int i = 0; i < COLOR_NAMES_FA.length; i++) {
            if (COLOR_NAMES_FA[i].equals(name) || COLOR_NAMES_EN[i].equalsIgnoreCase(name)) {
                return COLOR_HEX[i];
            }
        }
        return 0xFF00E5B8;
    }
}
