package lobby;

import java.awt.*;
import java.util.*;
import static lobby.Ink.*;

/**
 * 主题：每个去处、每家店各有一套图标、颜色与字体，凡是出现它的地方（门头、方向牌、挂牌、海岛地图、海报）都从这里取用。
 * tone 为板面由暗到亮的四档颜色，ink 为字与图标的颜色，a、c 为两种点缀色。
 */
record Theme(String name, String icon, Color[] tone, Color ink, Color a, Color c, String font, double size) {
    static final String HEI = "FZLTTHK--GBK1-0", YUAN = "STYuanti-SC-Bold", SONG = "STSongti-SC-Black", KAI = "STKaitiSC-Black", WEI = "WeibeiSC-Bold", BAO = "STBaoliSC-Regular", XING = "STXingkaiSC-Bold", SHOU = "HannotateSC-W7", BI = "HanziPenSC-W5", WA = "DFWaWaSC-W5";
    static final Map<String, Theme> ALL = new LinkedHashMap<>();
    static void add(String name, Color[] tone, Color ink, Color a, Color c, String font, double size) { ALL.put(name, new Theme(name, name, tone, ink, a, c, font, size)); }
    /** 六座车站共用“列车”一套。 */
    static Theme of(String name) { Theme t = ALL.get(name.endsWith("站") ? "列车" : name); if (t == null) throw new IllegalArgumentException("没有这个主题：" + name); return t; }
    static boolean rail(String name) { return name.endsWith("站") || name.equals("列车"); }
    Color dark() { return tone[0]; }
    Color base() { return tone[2]; }
    /** 圆章的细边与圆环：总是外深内浅，字用深色的主题改以字色为边。 */
    boolean deep() { return ink.getRed() + ink.getGreen() + ink.getBlue() < 300; }
    Color edge() { return deep() ? ink : dark(); }
    Color ring() { return deep() ? IVORY : ink; }
    /** 底色偏亮时，字与图标用深色。 */
    boolean light() { return base().getRed() * .3 + base().getGreen() * .59 + base().getBlue() * .11 > 150; }
    static {
        // 交通
        add("列车", tones(293, 250, 250, 251), IVORY, SAND, RED, HEI, 1); add("热气球", tones(150, 151, 152, 153), IVORY, map(56, 2), BARK, YUAN, 1); add("摩天轮", tones(460, 200, 201, 201), IVORY, SAND, AQUA, YUAN, 1);
        // 街区
        add("主楼", tones(560, 561, 561, 562), IVORY, SAND, BRASS, SONG, 1); add("集市小镇", tones(370, 371, 372, 373), IVORY, SAND, map(1, 3), KAI, 1.06); add("港湾", tones(250, 251, 252, 252), IVORY, SAND, SAND, WEI, 1.08); add("沙滩", tones(20, 21, 22, 23), NAVY, RED, RED, YUAN, 1); add("森林", tones(270, 271, 271, 272), IVORY, map(34, 3), SAND, WEI, 1.08); add("山坡街", tones(280, 281, 282, 283), IVORY, SAND, SAND, KAI, 1.06); add("节庆草坪", tones(240, 241, 241, 242), IVORY, SAND, PINK, SHOU, 1.02);
        // 景点与玩法
        add("灯塔", tones(520, 521, 522, 523), IVORY, SAND, map(52, 2), HEI, 1); add("树篱迷宫", tones(580, 581, 581, 582), IVORY, PINK, SAND, WEI, 1.08); add("射箭场", tones(340, 341, 341, 342), IVORY, RED, SAND, WEI, 1.08); add("瀑布跑酷", tones(230, 231, 231, 232), IVORY, AQUA, SAND, HEI, 1); add("水上滑梯", tones(310, 311, 311, 312), IVORY, SAND, RED, YUAN, 1); add("投掷场", tones(520, 522, 523, 523), IVORY, SAND, SAND, HEI, 1); add("排球场", tones(151, 152, 153, 153), IVORY, SAND, SAND, HEI, 1); add("划船赛道", tones(170, 171, 171, 172), IVORY, RED, SAND, HEI, 1); add("跳水台", tones(170, 170, 170, 171), IVORY, AQUA, SAND, HEI, 1); add("植物温室", tones(610, 611, 611, 612), IVORY, map(1, 3), SAND, SONG, 1); add("森林营地", tones(480, 482, 260, 261), IVORY, ORANGE, SAND, BI, 1.05);
        // 店铺
        add("海湾酒店", tones(560, 561, 561, 562), SAND, IVORY, IVORY, SONG, 1); add("花店", tones(200, 201, 202, 203), IVORY, SAND, map(1, 3), XING, 1.12); add("咖啡馆", tones(480, 482, 483, 260), IVORY, SAND, ORANGE, BI, 1.05); add("书店", tones(560, 560, 560, 561), SAND, RED, RED, SONG, 1); add("玩具店", tones(521, 522, 523, 523), IVORY, SAND, map(17, 2), WA, 1.12); add("客栈", tones(480, 481, 482, 483), SAND, IVORY, IVORY, BAO, 1.12); add("音乐厅", tones(540, 541, 542, 543), SAND, IVORY, IVORY, SONG, 1); add("画廊", tones(290, 290, 291, 291), IVORY, SAND, SAND, SONG, 1); add("游戏厅", tones(290, 290, 290, 240), AQUA, PINK, SAND, HEI, 1);
        add("冰淇淋店", tones(201, 202, 203, 203), IVORY, SAND, map(52, 3), YUAN, 1); add("海鲜餐厅", tones(250, 251, 252, 253), IVORY, SAND, RED, KAI, 1.06); add("渔市", tones(230, 231, 232, 233), IVORY, SAND, RED, BI, 1.05); add("海滩酒吧", tones(150, 151, 152, 153), IVORY, SAND, RED, SHOU, 1.02); add("池畔酒吧", tones(310, 311, 312, 313), IVORY, SAND, ORANGE, YUAN, 1); add("水磨坊", tones(340, 341, 342, 343), IVORY, SKY, SAND, WEI, 1.08); add("酒庄", tones(540, 541, 541, 542), IVORY, map(24, 2), map(1, 3), BAO, 1.12);
        // 主楼厅室
        add("玩法大厅", tones(560, 561, 561, 562), IVORY, SAND, SAND, SONG, 1); add("荣誉馆", tones(560, 561, 561, 562), SAND, IVORY, IVORY, SONG, 1); add("海岛沙盘", tones(560, 561, 561, 562), IVORY, SAND, SAND, SONG, 1); add("跑酷榜", tones(560, 561, 561, 562), IVORY, SAND, SAND, SONG, 1); add("竞速榜", tones(560, 561, 561, 562), IVORY, SAND, SAND, SONG, 1);
        // 冬日版
        add("冬日市集", tones(560, 580, 580, 581), IVORY, SAND, RED, SHOU, 1.02); add("冰雪城堡", tones(170, 171, 172, 172), IVORY, map(5, 3), SAND, YUAN, 1); add("冰船赛道", tones(170, 171, 171, 172), IVORY, RED, SAND, HEI, 1); add("雪球场", tones(170, 171, 172, 172), IVORY, SAND, SAND, HEI, 1); add("冰雪滑梯", tones(230, 231, 231, 232), IVORY, map(5, 3), SAND, YUAN, 1);
        // 全岛
        add("度假岛", tones(560, 561, 561, 562), IVORY, SAND, SAND, SONG, 1);
    }

    // ---------- 公用构件 ----------
    /** 圆章：全岛图标的统一外形。外圈深色细边、一道浅色圆环、主题底色、图标；r 为半径。列车用救生圈代替圆环。 */
    static void badge(Ink k, Theme t, double x, double y, double r) {
        k.fill(disc(x, y, r), t.edge()); if (t.name.equals("列车")) { k.buoy(x, y, r, r * .27).fill(disc(x, y, r * .72), t.base()); Icon.draw(k, t, x, y, r * 1.32, true); return; }
        k.fill(disc(x, y, r * .955), t.ring()).fill(disc(x, y, r * .875), t.base()); Icon.draw(k, t, x, y, r * 1.62, true);
    }
    Shape type(String s, double px) { return Ink.type(font, s, px * size, 0); }
}
