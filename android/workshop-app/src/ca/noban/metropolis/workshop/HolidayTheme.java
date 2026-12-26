package ca.noban.metropolis.workshop;

import android.graphics.Color;

import java.util.Calendar;
import java.util.Date;

/**
 * 节日限定主题：按日期自动匹配节日，每个节日有独立主色、图标、问候语。
 * 仅在节日期间开放；农历节日使用 2025-2034 年公历对照表（含春节/元宵/端午/七夕/中元/中秋/重阳/腊八/小年/除夕）。
 */
public class HolidayTheme {
    public static class Festival {
        public final String id, name, emoji, greeting, periodText;
        public final int hue, sat;
        private int kind; // 0 solar range, 1 lunar offset, 2 nth weekday, 3 solar fixed range
        private int m1, d1, m2, d2;
        private int lunarEvent, offA, offB;
        private int weekN, dow, wOffA, wOffB;

        private Festival(String id, String name, String emoji, String greeting, String periodText, int hue, int sat) {
            this.id = id; this.name = name; this.emoji = emoji; this.greeting = greeting; this.periodText = periodText;
            this.hue = hue; this.sat = sat;
            this.kind = 0; this.m1 = 0; this.d1 = 0; this.m2 = 0; this.d2 = 0;
            this.lunarEvent = 0; this.offA = 0; this.offB = 0;
            this.weekN = 0; this.dow = 0; this.wOffA = 0; this.wOffB = 0;
        }

        public int accent(boolean dark) {
            return Color.HSVToColor(new float[]{((hue % 360) + 360) % 360, Math.max(0, Math.min(100, sat)) / 100f, dark ? 0.95f : 0.76f});
        }

        public boolean matches(Calendar c) {
            if (kind == 0) return inRange(c, m1, d1, m2, d2);
            if (kind == 3) return inRange(c, m1, d1, m2, d2); // 清明 / 冬至近似日期
            if (kind == 1) {
                Calendar center = lunarCenter(lunarEvent, c.get(Calendar.YEAR));
                if (center == null) return false;
                return withinDays(c, center, offA, offB);
            }
            if (kind == 2) {
                Calendar center = nthWeekday(c.get(Calendar.YEAR), m1, weekN, dow);
                if (center == null) return false;
                return withinDays(c, center, wOffA, wOffB);
            }
            return false;
        }
    }

    private static Festival solar(String id, String name, String emoji, String greeting, String period, int hue, int sat, int m1, int d1, int m2, int d2) {
        Festival f = new Festival(id, name, emoji, greeting, period, hue, sat);
        f.kind = 0; f.m1 = m1; f.d1 = d1; f.m2 = m2; f.d2 = d2;
        return f;
    }

    private static Festival lunar(String id, String name, String emoji, String greeting, String period, int hue, int sat, int event, int a, int b) {
        Festival f = new Festival(id, name, emoji, greeting, period, hue, sat);
        f.kind = 1; f.lunarEvent = event; f.offA = a; f.offB = b;
        return f;
    }

    private static Festival weekday(String id, String name, String emoji, String greeting, String period, int hue, int sat, int month, int nth, int dow, int a, int b) {
        Festival f = new Festival(id, name, emoji, greeting, period, hue, sat);
        f.kind = 2; f.m1 = month; f.weekN = nth; f.dow = dow; f.wOffA = a; f.wOffB = b;
        return f;
    }


    private static final int EV_CNY = 0, EV_LANTERN = 1, EV_DRAGON = 2, EV_QIXI = 3, EV_ZHONGYUAN = 4, EV_MIDAUTUMN = 5, EV_CHONGYANG = 6;
    // 每年：CNY, 元宵, 端午, 七夕, 中元, 中秋, 重阳（公历月/日）
    private static final int[][] LUNAR = {
            {2025, 1,29, 2,12, 5,31, 8,29, 9,6, 10,6, 10,29},
            {2026, 2,17, 3,3, 6,19, 8,19, 8,27, 9,25, 10,18},
            {2027, 2,6, 2,20, 6,9, 8,8, 8,16, 9,15, 10,8},
            {2028, 1,26, 2,9, 5,28, 8,26, 9,3, 10,3, 10,26},
            {2029, 2,13, 2,27, 6,16, 8,16, 8,24, 9,22, 10,16},
            {2030, 2,3, 2,17, 6,5, 8,5, 8,13, 9,12, 10,5},
            {2031, 1,22, 2,6, 6,24, 8,24, 9,1, 10,1, 10,24},
            {2032, 2,10, 2,25, 6,12, 8,12, 8,20, 9,19, 10,12},
            {2033, 1,31, 2,14, 6,1, 8,1, 8,9, 9,8, 10,1},
            {2034, 2,18, 3,5, 6,20, 8,20, 8,28, 9,27, 10,20}
    };

    private static Calendar lunarCenter(int event, int year) {
        if (event == 7 || event == 8 || event == 9) { // 腊八 / 小年 / 除夕：基于当年 CNY 反推
            Calendar cny = cnyCalendar(year);
            if (cny == null) return null;
            Calendar out = (Calendar) cny.clone();
            if (event == 7) out.add(Calendar.DAY_OF_MONTH, -22);      // 腊八 ≈ 除夕前 22 天
            else if (event == 8) out.add(Calendar.DAY_OF_MONTH, -7);  // 小年 ≈ 除夕前 7 天
            else out.add(Calendar.DAY_OF_MONTH, -1);                  // 除夕
            return out;
        }
        for (int[] r : LUNAR) {
            if (r[0] != year) continue;
            int base = 1 + event * 2;
            return dateOf(year, r[base], r[base + 1]);
        }
        return null;
    }

    private static Calendar cnyCalendar(int year) {
        for (int[] r : LUNAR) if (r[0] == year) return dateOf(year, r[1], r[2]);
        return null;
    }

    private static Calendar dateOf(int y, int m, int d) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.YEAR, y); c.set(Calendar.MONTH, m - 1); c.set(Calendar.DAY_OF_MONTH, d);
        c.set(Calendar.HOUR_OF_DAY, 12); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    private static Calendar nthWeekday(int year, int month, int nth, int dow) {
        Calendar c = dateOf(year, month, 1);
        int count = 0;
        for (int d = 1; d <= 31; d++) {
            c.set(Calendar.DAY_OF_MONTH, d);
            if (c.get(Calendar.MONTH) != month - 1) break;
            if (c.get(Calendar.DAY_OF_WEEK) == dow) {
                count++;
                if (nth > 0 && count == nth) return (Calendar) c.clone();
            }
        }
        return null;
    }

    private static boolean withinDays(Calendar c, Calendar center, int a, int b) {
        long day = dayNumber(c);
        long cen = dayNumber(center);
        return day >= cen + a && day <= cen + b;
    }

    private static long dayNumber(Calendar c) {
        return c.getTimeInMillis() / 86400000L;
    }

    private static boolean inRange(Calendar c, int m1, int d1, int m2, int d2) {
        int m = c.get(Calendar.MONTH) + 1, d = c.get(Calendar.DAY_OF_MONTH);
        int v = m * 100 + d, a = m1 * 100 + d1, b = m2 * 100 + d2;
        if (a <= b) return v >= a && v <= b;
        return v >= a || v <= b; // 跨年（如 12/31 - 1/2）
    }

    private static final Festival[] ALL = new Festival[]{
            // 元旦 / 春节档
            solar("newyear", "元旦", "🎉", "新年快乐，万象更新", "12月31日 - 1月2日", 222, 62, 12, 31, 1, 2),
            lunar("laba", "腊八节", "🥣", "喝碗腊八粥，年味渐浓", "农历腊月初八", 28, 48, 7, 0, 0),
            lunar("xiaonian", "小年", "🧧", "小年到，扫尘祭灶迎新年", "农历腊月廿三", 4, 62, 8, 0, 0),
            lunar("chuxi", "除夕", "🏮", "除夕团圆，守岁迎春", "农历除夕", 2, 68, 9, 0, 0),
            lunar("spring", "春节", "🧨", "新春大吉，万事如意", "农历正月初一至初七", 3, 66, EV_CNY, 0, 7),
            lunar("lantern", "元宵节", "🏮", "月圆人圆，元宵喜乐", "农历正月十五", 18, 58, EV_LANTERN, -1, 1),
            solar("valentine", "情人节", "💗", "愿有情人终成眷属", "2月14日", 342, 58, 2, 13, 2, 15),
            solar("womens", "妇女节", "🌷", "致敬每一位了不起的她", "3月8日", 328, 42, 3, 7, 3, 9),
            solar("arbor", "植树节", "🌱", "种一棵树，添一片绿", "3月12日", 128, 42, 3, 12, 3, 12),
            solar("aprilfool", "愚人节", "🎭", "今天也要开心地开个玩笑", "4月1日", 48, 58, 4, 1, 4, 1),
            solar("qingming", "清明节", "🌿", "慎终追远，踏青迎春", "4月3日 - 4月6日", 142, 34, 4, 3, 4, 6),
            solar("labor", "劳动节", "🔧", "劳动最光荣，假期好好休息", "5月1日 - 5月5日", 8, 64, 5, 1, 5, 5),
            solar("youth", "青年节", "🔥", "永远年轻，永远热泪盈眶", "5月4日", 204, 58, 5, 4, 5, 4),
            weekday("mothers", "母亲节", "💐", "妈妈辛苦了，节日快乐", "5月第二个星期日", 330, 46, 5, 2, Calendar.SUNDAY, -1, 1),
            solar("children", "儿童节", "🎈", "永远保持童心", "6月1日", 198, 56, 5, 31, 6, 2),
            lunar("dragon", "端午节", "🐉", "端午安康，粽叶飘香", "农历五月初五", 152, 48, EV_DRAGON, -1, 1),
            weekday("fathers", "父亲节", "👔", "老爸辛苦了，节日快乐", "6月第三个星期日", 212, 46, 6, 3, Calendar.SUNDAY, -1, 1),
            solar("party", "建党节", "🚩", "不忘初心，砥砺前行", "7月1日", 2, 66, 7, 1, 7, 1),
            lunar("qixi", "七夕", "💞", "星河为证，七夕快乐", "农历七月初七", 320, 54, EV_QIXI, -1, 1),
            solar("army", "建军节", "🎖", "致敬最可爱的人", "8月1日", 44, 52, 8, 1, 8, 1),
            lunar("zhongyuan", "中元节", "🕯", "寄一份思念，愿平安顺遂", "农历七月十五", 258, 32, EV_ZHONGYUAN, 0, 0),
            solar("teachers", "教师节", "📚", "师恩难忘，教师节快乐", "9月10日", 36, 52, 9, 10, 9, 10),
            lunar("midautumn", "中秋节", "🌕", "月圆人团圆，中秋快乐", "农历八月十五", 40, 58, EV_MIDAUTUMN, -1, 1),
            solar("national", "国庆节", "🇨🇳", "祝祖国繁荣昌盛，国庆快乐", "10月1日 - 10月7日", 356, 66, 10, 1, 10, 7),
            lunar("chongyang", "重阳节", "🍂", "岁岁重阳，愿长辈安康", "农历九月初九", 28, 42, EV_CHONGYANG, -1, 1),
            solar("halloeve", "万圣夜", "👻", "今晚一起扮鬼吧", "10月31日", 276, 54, 10, 31, 10, 31),
            solar("halloween", "万圣节", "🎃", "不给糖就捣蛋", "10月24日 - 11月1日", 28, 72, 10, 24, 11, 1),
            solar("singles", "光棍节", "🛒", "一个人也要好好犒劳自己", "11月11日", 190, 48, 11, 10, 11, 11),
            weekday("thanks", "感恩节", "🦃", "感恩每一份遇见", "11月第四个星期四", 24, 56, 11, 4, Calendar.THURSDAY, -1, 1),
            solar("xmasEve", "平安夜", "🔔", "平安夜，愿平安喜乐", "12月24日", 122, 46, 12, 24, 12, 24),
            solar("xmas", "圣诞节", "🎄", "圣诞快乐，愿你被温暖包围", "12月23日 - 12月26日", 356, 60, 12, 23, 12, 26),
            solar("winter", "冬至", "❄", "冬至团圆，吃碗热饺子", "12月21日 - 12月22日", 204, 42, 12, 21, 12, 22)
    };

    public static Festival[] all() { return ALL; }

    public static Festival current(Date date) {
        if (date == null) return null;
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        for (Festival f : ALL) {
            if (f.matches(c)) return f;
        }
        return null;
    }

    /** 下一个将开放的节日（若今天正在节日中则返回当前节日）。 */
    public static Festival upcoming(Date date, int[] daysOut) {
        if (date == null) return null;
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        Festival cur = current(date);
        if (cur != null) { if (daysOut != null) daysOut[0] = 0; return cur; }
        Calendar t = (Calendar) c.clone();
        for (int i = 1; i <= 400; i++) {
            t.add(Calendar.DAY_OF_YEAR, 1);
            Festival f = current(t.getTime());
            if (f != null) { if (daysOut != null) daysOut[0] = i; return f; }
        }
        return null;
    }

    /** 当前节日还剩多少天（含今天）；不在节日中返回 0。 */
    public static int remainDays(Date date) {
        Festival cur = current(date);
        if (cur == null) return 0;
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int n = 1;
        for (int i = 1; i <= 60; i++) {
            c.add(Calendar.DAY_OF_YEAR, 1);
            Festival f = current(c.getTime());
            if (f == null || !f.id.equals(cur.id)) break;
            n++;
        }
        return n;
    }

    /** 每个节日对应的装饰图形类型。 */
    public static String motif(String id) {
        if (id == null) return "confetti";
        switch (id) {
            case "xmas": case "xmasEve": case "winter": return "snow";
            case "spring": case "chuxi": case "lantern": case "laba": case "xiaonian": return "lantern";
            case "valentine": case "qixi": case "mothers": return "heart";
            case "midautumn": return "moon";
            case "halloween": case "halloeve": return "ghost";
            case "national": case "party": case "army": case "singles": return "star";
            case "children": return "balloon";
            case "womens": case "teachers": return "flower";
            case "arbor": case "qingming": case "thanks": case "chongyang": return "leaf";
            case "dragon": return "wave";
            case "newyear": return "firework";
            case "youth": case "labor": return "firework";
            default: return "confetti";
        }
    }

    /** 节日主题的第二主色，用于渐变让每个节日更有辨识度。 */
    public static int secondary(Festival f, boolean dark) {
        int h = 34, s = 42;
        if (f != null) {
            switch (f.id) {
                case "spring": case "chuxi": case "lantern": case "laba": case "xiaonian": case "national": h = 42; s = 62; break;
                case "xmas": case "xmasEve": h = 148; s = 46; break;
                case "winter": h = 196; s = 36; break;
                case "halloween": h = 278; s = 50; break;
                case "halloeve": h = 276; s = 50; break;
                case "midautumn": h = 206; s = 42; break;
                case "valentine": case "mothers": case "womens": h = 322; s = 44; break;
                case "children": h = 196; s = 50; break;
                case "teachers": h = 140; s = 38; break;
                case "arbor": h = 150; s = 44; break;
                case "qingming": h = 160; s = 30; break;
                case "newyear": h = 205; s = 56; break;
                case "dragon": h = 164; s = 44; break;
                case "qixi": h = 282; s = 48; break;
                default: h = f.hue + 38; s = Math.max(34, f.sat - 10);
            }
        }
        return Color.HSVToColor(new float[]{((h % 360) + 360) % 360, Math.max(0, Math.min(100, s)) / 100f, dark ? 0.82f : 0.62f});
    }
}
