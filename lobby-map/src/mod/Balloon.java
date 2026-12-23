package mod;

import lobby.*;
import static mod.TransitKit.*;

/** 热气球：东北山腰的起飞台与西南海岸的着陆草地。 */
public final class Balloon {
    /**
     * 建议航线（吊篮底部中心的世界坐标），首尾为两处系留气球的吊篮。
     * 起飞后贴山腰升至 y≈160，经节庆草坪北侧、主楼南侧与广场东侧飞向海湾，再沿海岸降落。
     */
    public static final double[][] ROUTE = {{192.5, 114.5, -113.5}, {192.5, 134, -113.5}, {178, 150, -109}, {152, 158, -103}, {120, 162, -97}, {88, 163, -84}, {60, 163, -62}, {42, 162, -34}, {42, 160, 2}, {38, 156, 42}, {20, 153, 86}, {-20, 151, 118}, {-72, 148, 136}, {-126, 142, 148}, {-178, 126, 150}, {-208.5, 89.5, 147.5}};
    static final String PATH = "~cobblestone*2|stone_bricks*3|andesite*2|mossy_cobblestone";

    public static void build(G g, Terrain t) {
        TransitKit.g = g; port(); landing(); StringBuilder b = new StringBuilder("；建议航线"); for (double[] q : ROUTE) b.append(String.format(java.util.Locale.ROOT, " (%.1f,%.1f,%.1f)", q[0], q[1], q[2]));
        Meta.add("balloon", "热气球起点", 187.5, 114, -113.5, -90, "吊篮底部中心 (192.5, 114.5, -113.5)，球心高 y=130，球体直径 17" + b); Meta.add("balloon", "热气球终点", -208.5, 89, 142.5, 0, "吊篮底部中心 (-208.5, 89.5, 147.5)，球心高 y=105，球体直径 17，着陆圈半径 9");
    }
    static void lane(double x1, double z1, double x2, double z2, double w, String m) { int n = (int) Math.ceil(Math.hypot(x2 - x1, z2 - z1) * 2); for (int i = 0; i <= n; i++) { double cx = x1 + (x2 - x1) * i / n, cz = z1 + (z2 - z1) * i / n; for (int x = (int) (cx - w - 1); x <= cx + w + 1; x++) for (int z = (int) (cz - w - 1); z <= cz + w + 1; z++) if (Math.hypot(x - cx, z - cz) <= w && !road(x, z) && (g.occ(x, z) & G.BUILD) == 0) { g.set(x, g.hi(x, z), z, m); g.mark(x, z, G.KEEP); } } }

    // ---------- 起点 ----------
    static void port() {
        int dx = 192, dz = -114, y = 112; for (int x = 171; x <= 205; x++) for (int z = -135; z <= -101; z++) if (Math.hypot(x - 188, z + 118) <= 17 && !road(x, z)) g.mark(x, z, G.KEEP);
        // 圆形石木平台：石圈、木面、八向罗盘嵌条
        for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) { double d = Math.hypot(x, z); if (d > 10.5) continue; int wx = dx + x, wz = dz + z; g.set(wx, y, wz, "stone_bricks"); g.mark(wx, wz, G.BUILD); boolean star = x == 0 || z == 0 || Math.abs(x) == Math.abs(z) && d < 5.4; g.set(wx, y + 1, wz, d > 9.4 ? "smooth_sandstone_slab" : d > 8.3 ? "cut_sandstone" : d > 6.6 && d <= 7.6 ? "polished_andesite" : star && d < 6.7 ? "stripped_dark_oak_wood" : "~spruce_planks*4|stripped_spruce_wood"); }
        for (int i = 0; i < 12; i++) { double a = Math.PI * (i + .5) / 6; int x = dx + (int) Math.round(8.8 * Math.cos(a)), z = dz + (int) Math.round(8.8 * Math.sin(a)); if (i >= 5 && i <= 8) continue; g.set(x, y + 2, z, "cut_sandstone"); g.set(x, y + 3, z, LAMP); }
        TransitBalloon.balloon(dx, y + 2, dz, 8.3, 9, "west", "blue_wool", "red_wool", "orange_wool", "yellow_wool", "white_wool", "red_wool", "orange_wool", "yellow_wool", "white_wool", "red_wool", "orange_wool", "yellow_wool", "white_wool"); TransitBalloon.moor(dx, y + 2, dz, 6);
        TransitBalloon.lying(198, y + 1, -131, "lime_wool", "white_wool", "cyan_wool", "white_wool", "lime_wool", "white_wool", "cyan_wool", "white_wool");
        // 道路末端小广场、售票亭与候乘围栏
        TransitBalloon.kiosk(Pen.site(g, 177, y, -122, "east"), "red", "white", "热气球售票", "晴日开放", "每篮四位"); lane(185, -122, 185, -118, 3.4, PATH); lane(181.5, -122, 185, -121, 2.4, PATH);
        Pen q = new Pen(g, 0, 0, 0); for (int x = 174; x <= 181; x++) for (int z = -118; z <= -109; z++) { if (Math.hypot(x - dx, z - dz) <= 10.5) continue; g.set(x, y, z, "~spruce_planks*3|stripped_spruce_wood"); g.mark(x, z, G.BUILD); boolean edge = x == 174 || z == -118 || z == -109 || x == 181, gap = x == 181 && (z >= -117 && z <= -115 || z >= -112 && z <= -110), mid = z == -114 && x >= 177; if ((edge || mid) && !gap) { boolean post = (x + z & 3) == 0; g.set(x, y + 1, z, post ? "stripped_spruce_log" : "spruce_fence"); if (post) g.set(x, y + 2, z, x == 174 && (z & 7) == 0 || mid ? LAMP : "spruce_slab[type=bottom]"); } }
        Kit.bench(q, 175, y + 1, -115, 3, "east", "spruce"); for (int x = 174; x <= 180; x += 6) for (int z = -118; z <= -109; z += 9) g.set(x, y + 1, z, "stripped_spruce_log"); plate(Pen.site(g, 181, y, -118, "east"), 0, 1, 1, "候乘区", "请依次入场"); g.set(181, y + 1, -118, "stripped_spruce_log");
        guide(Pen.site(g, 189, y, -121, "west"), 0, 1, 0, new String[]{"", "热气球起点", "登篮处"}, new String[]{"", "山丘盘道", "下山至山丘站"}); Kit.lamp(q, 189, y + 1, -125, 0); Kit.lamp(q, 181, y + 1, -126, 0); TransitBalloon.sock(204, y, -119);
        TransitBalloon.rim(188, -118, 16.9, y, 3, "spruce_fence"); Kit.bench(q, 185, y + 1, -104, 4, "south", "spruce"); Kit.bench(q, 176, y + 1, -106, 2, "south", "spruce"); for (int[] c : new int[][]{{182, -105}, {191, -103}}) { g.set(c[0], y + 1, c[1], "polished_andesite"); g.set(c[0], y + 2, c[1], "flowering_azalea_leaves"); g.mark(c[0], c[1], G.BUILD); }
    }

    // ---------- 终点 ----------
    static void landing() {
        int cx = -209, cz = 147, y = 88; for (int x = -223; x <= -189; x++) for (int z = 125; z <= 160; z++) if (Math.hypot(x + 206, z - 142) <= 16.5 && !road(x, z)) { g.set(x, g.hi(x, z), z, "grass_block"); g.mark(x, z, G.KEEP); }
        for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) { double d = Math.hypot(x, z); int wx = cx + x, wz = cz + z; if (d > 10.4 || road(wx, wz)) continue; if (g.hi(wx, wz) != y) grade(wx, wz, y, "grass_block"); double a = Math.atan2(z, x) / Math.PI * 4; boolean lit = Math.abs(a - Math.round(a)) * Math.PI / 4 * d < .55; g.set(wx, y, wz, d <= 2.9 ? "smooth_stone" : d > 4.3 && d <= 5.4 ? "white_concrete" : d > 8.3 && d <= 9.4 ? lit ? "ochre_froglight" : "orange_concrete" : "grass_block"); g.mark(wx, wz, G.BUILD); }
        TransitBalloon.balloon(cx, y + 1, cz, 8.3, 9, "north", "orange_wool", "cyan_wool", "white_wool", "light_blue_wool", "lime_wool", "cyan_wool", "white_wool", "light_blue_wool", "lime_wool", "cyan_wool", "white_wool", "light_blue_wool", "lime_wool"); TransitBalloon.moor(cx, y + 1, cz, 6);
        cabin(Pen.site(g, -212, y, 133, "east")); picnic(y); Pen q = new Pen(g, 0, 0, 0); lane(-206, 138, -211, 133, 1.6, "~smooth_sandstone*3|cut_sandstone|stone_bricks"); guide(Pen.site(g, -207, y, 131, "east"), 0, 1, 0, new String[]{"", "热气球终点", "着陆草地"}, new String[]{"", "滨海大道", "海湾酒店"}); for (int[] c : new int[][]{{-199, 144}, {-196, 137}, {-219, 140}}) Kit.lamp(q, c[0], y + 1, c[1], 0); TransitBalloon.sock(-219, y, 155);
    }
    /** 接待小木屋：山墙朝路，屋内设登记台与留言簿。 */
    static void cabin(Pen p) {
        p.markRect(-4, -6, 4, 2, G.BUILD); p.fill(-3, 0, -5, 3, 0, 1, "stone_bricks"); p.fill(-1, 0, 1, 1, 0, 2, "~smooth_sandstone*3|cut_sandstone|stone_bricks"); p.clear(-4, 1, -6, 4, 10, 2); p.fill(-2, 0, -4, 2, 0, -1, "~birch_planks*3|stripped_birch_wood"); p.walls(-3, 1, -5, 3, 4, 0, "spruce_planks"); p.walls(-3, 1, -5, 3, 1, 0, "cobblestone"); Kit.quoins(p, -3, -5, 3, 0, 1, 4, "stripped_spruce_log"); Kit.gable(p, -3, -5, 3, 0, 5, Kit.CLAY, false, 1, "spruce_planks");
        p.fill(0, 1, 0, 0, 3, 0, "air"); p.set(-1, 1, 0, "stripped_spruce_log"); p.set(1, 1, 0, "stripped_spruce_log"); p.fill(-1, 2, 0, -1, 3, 0, "stripped_spruce_log"); p.fill(1, 2, 0, 1, 3, 0, "stripped_spruce_log"); p.set(0, 6, 0, "glass_pane"); for (int s = -1; s <= 1; s += 2) { p.fill(2 * s, 2, 0, 2 * s, 3, 0, "glass_pane"); Kit.flowerBox(p, 2 * s, 1, 0, 1, "spruce"); Pen f = s < 0 ? p.at(-3, 0, -3).turn(1) : p.at(3, 0, -3).turn(3); f.fill(0, 2, 0, 1, 3, 0, "glass_pane"); f.set(0, 1, 1, "spruce_trapdoor[facing=south,half=top]"); f.set(1, 1, 1, "spruce_trapdoor[facing=south,half=top]"); }
        plate(p, 0, 4, 1, "", "热气球接待屋"); p.set(-2, 1, -3, "barrel[facing=up]"); p.set(-1, 1, -3, "spruce_slab[type=top]"); p.set(-2, 2, -3, LAMP); p.set(-2, 1, -4, "barrel[facing=east]"); p.set(2, 1, -4, "lectern[facing=south]"); Txt.shelf(p, 0, 2, -4, "south", "spruce", "map", "spyglass", "feather"); Txt.shelf(p, 0, 3, -4, "south", "spruce", "leather", "string", "paper"); p.set(2, 1, -1, "spruce_stairs[facing=east]"); p.set(2, 1, -2, "spruce_stairs[facing=east]"); p.set(0, 5, -3, "stripped_spruce_log[axis=x]"); for (int x = -2; x <= 2; x++) p.set(x, 5, -3, "stripped_spruce_log[axis=x]"); p.set(0, 4, -3, LAMP + "[hanging=true]"); p.set(1, 2, -4, "potted_azure_bluet"); p.set(1, 1, -4, "barrel[facing=up]");
    }
    /** 野餐角：伞下木桌、格子野餐毯与围火圆木。 */
    static void picnic(int y) {
        Pen p = new Pen(g, 0, y, 0); String[] c = {"light_blue", "orange"}; int i = 0; for (int[] q : new int[][]{{-195, 150}, {-197, 156}}) { int x = q[0], z = q[1]; for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) g.mark(x + a, z + b, G.BUILD); Kit.parasol(p, x, 1, z, 3, 2, "white", c[i++]); for (int[] d : D4) p.set(x + d[0], 1, z + d[1], "spruce_slab[type=top]"); for (int[] d : new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) p.set(x + d[0], 1, z + d[1], "spruce_slab[type=top]"); p.set(x + 2, 1, z, "spruce_stairs[facing=east]"); p.set(x - 2, 1, z, "spruce_stairs[facing=west]"); p.set(x, 1, z + 2, "spruce_stairs[facing=south]"); p.set(x, 1, z - 2, "spruce_stairs[facing=north]"); p.set(x + 1, 2, z + 1, i == 1 ? "cake" : LAMP); p.set(x - 1, 2, z, i == 1 ? LAMP : "potted_oxeye_daisy"); }
        for (int x = -203; x <= -200; x++) for (int z = 153; z <= 155; z++) { p.set(x, 1, z, ((x + z & 1) == 0 ? "red" : "white") + "_carpet"); g.mark(x, z, G.BUILD); } p.set(-203, 1, 153, "barrel[facing=up]"); p.set(-203, 2, 153, "potted_poppy");
        p.set(-191, 0, 145, "stone_bricks"); p.set(-191, 1, 145, "campfire[lit=true]"); for (int[] d : D4) p.set(-191 + d[0] * 2, 1, 145 + d[1] * 2, "stripped_oak_log[axis=" + (d[0] != 0 ? "z" : "x") + "]"); for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) g.mark(-191 + a, 145 + b, G.BUILD);
    }
}
