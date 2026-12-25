package mod;

import lobby.*;
import java.util.*;

/** 中央广场：出生圆亭、罗盘地纹、花园水池、NPC 弧廊与主楼前庭。圆心为方块 (0,4)，地面 y=79。 */
public final class Plaza {
    static final int CZ = 4, Y = 79; static G g; static Pen w;
    static double rad(double x, double z) { return Math.hypot(x, z - CZ); }
    /** 方位角：0 北、90 东、-90 西、±180 南。 */
    static double ang(double x, double z) { return Math.toDegrees(Math.atan2(x, CZ - z)); }
    static double diff(double a, double b) { double d = Math.abs(a - b) % 360; return d > 180 ? 360 - d : d; }
    static int px(double a, double r) { return (int) Math.round(Math.sin(Math.toRadians(a)) * r); }
    static int pz(double a, double r) { return (int) Math.round(CZ - Math.cos(Math.toRadians(a)) * r); }

    /** 广场地坪范围；各条路的铺装从边线外开始，广场图案在路口处保持完整。 */
    static boolean floor(int x, int z) { return (Plan.PADS[0].dist(x + .5, z + .5) <= -.6 || Plan.PADS[1].dist(x + .5, z + .5) <= -.6) && z > -49 && g.hi(x, z) == Y; }
    static boolean inside(int x, int z) { return floor(x, z) && (g.occ(x, z) & G.ROAD) == 0; }

    public static void build(G gg, Terrain t) {
        g = gg; w = new Pen(g, 0, 0, 0); pave(); gardens(); rotunda(); arcade(); forecourt(); rim();
        Meta.add("spawn", "出生点", .5, 81, 4.5, 180, "圆亭中央，面朝主楼");
    }

    /** 路网自动补灯之后的收尾：两处路口各留一盏灯；东北路口的石灯立在方向牌北侧，来路上看牌不被挡。 */
    public static void after(G gg, Terrain t) { for (int[] q : new int[][]{{-39, 28, 79, 81}, {57, -36, 80, 85}}) if (G.name(g.get(q[0], q[2], q[1])).matches("cut_sandstone|chiseled_stone_bricks")) for (int y = q[2]; y <= q[3]; y++) g.set(q[0], y, q[1], G.AIR); for (int y = 84; y <= 85; y++) if (G.name(g.get(57, y, -37)).matches("lantern|dark_oak_fence")) g.set(57, y, -37, G.AIR);
        if (G.name(g.get(57, 81, -43)).equals("sandstone_wall") && g.hi(57, -46) == 79) for (int y = 80; y <= 82; y++) { g.set(57, y, -46, g.get(57, y, -43)); g.set(57, y, -43, G.AIR); } }

    // ---------- 地面 ----------
    static final String BASE = "~smooth_stone*4|polished_andesite*5|andesite*1.6", CREAM = "smooth_sandstone*3|cut_sandstone";
    static void pave() {
        for (int x = -58; x <= 58; x++) for (int z = -48; z <= 45; z++) { if (!floor(x, z)) continue; double r = rad(x, z), a = ang(x, z); String m = BASE;
            if (r < 24.6) m = "~smooth_stone*3|polished_diorite*4|calcite"; if (r < 16.4 || r >= 24.6 && r < 26.4 || Math.abs(r - 37.6) < .61) m = CREAM; if (r >= 26.4 && r < 27.8) m = "polished_deepslate"; if (r > 28.2 && r < 36.6 && Math.floorMod((int) Math.floor((a + 180) / 7.5), 2) == 0) m = "~polished_andesite*3|stone_bricks*2";
            g.set(x, Y, z, Mix.of(m).at(x, Y, z)); g.set(x, Y - 1, z, "stone"); for (int y = Y + 1; y < Y + 4; y++) if (!g.air(x, y, z)) g.set(x, y, z, G.AIR); g.mark(x, z, G.PLAZA); }
    }

    // ---------- 四象限花园 ----------
    static final double[] BEDS = {45, 135, -45, -148};
    static void gardens() {
        double[][] q = {{33, 80}, {106, 166}, {-80, -33}, {-167, -139}, {-117, -104}}; // 花园扇区（方位角范围），扇区之间为通往各出口的走道
        for (int x = -26; x <= 26; x++) for (int z = CZ - 26; z <= CZ + 26; z++) { double r = rad(x, z), a = ang(x, z); if (r < 16.4 || r > 24.6) continue; int s = -1; double edge = 9; for (int i = 0; i < q.length; i++) if (a >= q[i][0] && a <= q[i][1]) { s = i; edge = Math.min(a - q[i][0], q[i][1] - a) * Math.PI / 180 * r; } if (s < 0) continue;
            double in = Math.min(r - 16.4, 24.6 - r); boolean rim = edge < 1 || in < 1, pool = r > 17.4 && r < 19.7 && edge > 2.4;
            g.mark(x, z, G.KEEP); if (rim) { g.set(x, Y, z, "smooth_sandstone"); g.set(x, Y + 1, z, "smooth_sandstone_slab"); continue; }
            if (pool) { g.set(x, Y, z, r < 18.1 ? "smooth_sandstone_slab[waterlogged=true]" : "water"); g.set(x, Y - 1, z, G.rnd(x, 1, z, 3) < .12 ? "sea_lantern" : "~light_blue_terracotta|prismarine|dark_prismarine*.4"); g.set(x, Y - 2, z, "stone"); if (G.rnd(x, 2, z, 3) < .1) g.set(x, Y + 1, z, "lily_pad"); continue; }
            if (r < 20.7) { g.set(x, Y, z, "smooth_sandstone"); g.set(x, Y + 1, z, "smooth_sandstone_slab"); continue; }
            g.set(x, Y, z, "grass_block"); boolean back = r > 22.6; String f = back ? "~azalea_leaves*2|flowering_azalea_leaves*3" : new String[]{"~orange_tulip*3|dandelion*2|orange_tulip", "~cornflower*3|azure_bluet*2|allium", "~pink_tulip*3|oxeye_daisy*2|white_tulip", "~cornflower*2|lily_of_the_valley*2|oxeye_daisy", "~allium*2|oxeye_daisy"}[s]; g.set(x, Y + 1, z, Mix.of(f).at(x, Y + 1, z)); }
        for (double a : new double[]{46, 67, 122, 150, -46, -67, -153}) { int x = px(a, 18.5), z = pz(a, 18.5); jet(x, z, 3); }
        Flora.cherry(g, px(57, 21.6), Y, pz(57, 21.6), .8); Flora.cherry(g, px(-57, 21.6), Y, pz(-57, 21.6), .8); Flora.olive(g, px(136, 21.6), Y, pz(136, 21.6)); Flora.olive(g, px(-153, 21.6), Y, pz(-153, 21.6));
        // 外圈灯柱、长椅
        for (double a : new double[]{24, -24, 72, -72, 112, -112, 150, -150, 168, -168}) { int x = px(a, 26.4), z = pz(a, 26.4); lamp(x, z); }
        for (double a : new double[]{44, -44, 60, -60, 122, 138, -154}) seat(px(a, 25.6), pz(a, 25.6), a);
    }
    /** 涌泉：石柱顶部出水，四面跌入水池。 */
    static void jet(int x, int z, int h) { jetAt(g, x, Y, z, h); }
    static void jetAt(G g, int x, int Y, int z, int h) { for (int y = Y - 1; y < Y + h; y++) g.set(x, y, z, "quartz_pillar"); g.set(x, Y + h, z, "water"); for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { if (!G.name(g.get(x + d[0], Y, z + d[1])).equals("water")) { g.set(x + d[0], Y, z + d[1], "water"); g.set(x + d[0], Y - 1, z + d[1], "prismarine"); g.set(x + d[0], Y + 1, z + d[1], G.AIR); } g.set(x + d[0], Y + h, z + d[1], "water[level=1]"); for (int y = Y + 1; y < Y + h; y++) g.set(x + d[0], y, z + d[1], "water[level=8]"); } }
    static void lamp(int x, int z) { g.set(x, Y + 1, z, "chiseled_quartz_block"); for (int y = 2; y <= 5; y++) g.set(x, Y + y, z, y == 2 ? "sandstone_wall" : "waxed_oxidized_copper_bars"); g.set(x, Y + 6, z, "smooth_sandstone"); for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) { g.set(x + d[0], Y + 6, z + d[1], "smooth_sandstone_slab[type=top]"); g.set(x + d[0], Y + 5, z + d[1], "lantern[hanging=true]"); } g.set(x, Y + 7, z, "waxed_oxidized_lightning_rod"); g.mark(x, z, G.KEEP); }
    /** 沿圆周摆放的弧形石凳。 */
    static void seat(int x, int z, double a) { String f = Math.abs(a) < 45 ? "south" : Math.abs(a) > 135 ? "north" : a > 0 ? "west" : "east"; for (int i = -1; i <= 1; i++) { boolean ns = f.equals("south") || f.equals("north"); int xx = ns ? x + i : x, zz = ns ? z : z + i; if (g.air(xx, Y + 1, zz)) g.set(xx, Y + 1, zz, "smooth_quartz_stairs[facing=" + (f.equals("south") ? "south" : f.equals("north") ? "north" : f.equals("west") ? "west" : "east") + "]"); } }

    // ---------- 出生圆亭 ----------
    static void rotunda() {
        int f = Y + 1;
        for (int x = -14; x <= 14; x++) for (int z = CZ - 14; z <= CZ + 14; z++) { double r = rad(x, z), a = ang(x, z); if (r > 13.6) continue; g.mark(x, z, G.KEEP); if (r > 12.5) { g.set(x, f, z, "smooth_sandstone_slab"); continue; } String m = r > 11.4 ? "cut_sandstone" : r > 10.2 ? "smooth_quartz" : r > 9.2 ? "polished_andesite" : r > 8.2 ? "smooth_sandstone" : "smooth_quartz";
            for (int k = 0; k < 8; k++) { double q = diff(a, k * 45), h = r * Math.sin(Math.toRadians(q)), l = r * Math.cos(Math.toRadians(q)), len = k % 2 == 0 ? 8.1 : 5.6, wd = k % 2 == 0 ? 2.1 : 1.7; if (q > 60 || l > len) continue; if (h < wd * (1 - l / len) && (k % 2 == 0 || r > 2.2)) { boolean right = Math.sin(Math.toRadians(a - k * 45)) >= 0; m = k % 2 == 0 ? l > 5.4 ? "gold_block" : right ? "waxed_oxidized_cut_copper" : "dark_prismarine" : right ? "polished_deepslate" : "smooth_stone"; } }
            if (r < 1.2) m = r < .5 ? "sea_lantern" : "gold_block"; g.set(x, f, z, Mix.of(m).at(x, f, z)); g.set(x, Y, z, "smooth_stone"); }
        int top = f + 8; for (int k = 0; k < 12; k++) { double a = 15 + k * 30; int x = px(a, 10.4), z = pz(a, 10.4); column(x, z, f + 1, top - 1); }
        for (int x = -13; x <= 13; x++) for (int z = CZ - 13; z <= CZ + 13; z++) { double r = rad(x, z); if (r > 9 && r <= 11.6) g.set(x, top, z, r > 10.7 ? "smooth_sandstone" : "smooth_quartz"); if (r > 9.4 && r <= 11.6) g.set(x, top + 1, z, r > 10.7 ? "cut_sandstone" : "smooth_quartz"); if (r > 11.6 && r <= 12.7) g.set(x, top + 1, z, "smooth_sandstone_slab[type=top]"); if (r > 9 && r <= 12.7) g.set(x, top + 2, z, "smooth_quartz_slab"); }
        Kit.dome(w, 0, top + 2, CZ, 10.6, 8, "~waxed_oxidized_cut_copper*4|waxed_oxidized_copper*1.5", "gold_block", 8, 0); for (int x = -2; x <= 2; x++) for (int z = CZ - 2; z <= CZ + 2; z++) for (int y = top + 8; y <= top + 11; y++) if (rad(x, z) < 2.4) g.set(x, y, z, G.AIR);
        for (int x = -3; x <= 3; x++) for (int z = CZ - 3; z <= CZ + 3; z++) { double r = rad(x, z); if (r > 1.9 && r <= 3.2) { g.set(x, top + 10, z, "smooth_quartz"); } } for (int k = 0; k < 8; k++) { int x = px(k * 45, 2.6), z = pz(k * 45, 2.6); g.set(x, top + 11, z, "quartz_pillar"); g.set(x, top + 12, z, "quartz_pillar"); } for (int x = -4; x <= 4; x++) for (int z = CZ - 4; z <= CZ + 4; z++) { double r = rad(x, z); if (r <= 3.4) g.set(x, top + 13, z, "waxed_oxidized_cut_copper"); if (r <= 2.3) g.set(x, top + 14, z, "waxed_oxidized_cut_copper"); if (r <= 1.2) g.set(x, top + 15, z, "gold_block"); } g.set(0, top + 16, CZ, "gold_block"); g.set(0, top + 17, CZ, "waxed_oxidized_lightning_rod"); g.set(0, top + 12, CZ, "sea_lantern");
        for (int k = 0; k < 4; k++) for (int s = -1; s <= 1; s += 2) { double a = k * 90 + s * 30; int x = px(a, 9.6), z = pz(a, 9.6); g.set(x, top - 1, z, "iron_chain"); g.set(x, top - 2, z, "lantern[hanging=true]"); }
        // 四个方向的门楣：柱间横梁朝内整面为该去处的风景与地名
        String[] to = {"主楼", "集市小镇", "沙滩", "森林"}, in = {"south", "west", "north", "east"}; for (int k = 0; k < 4; k++) { int cx = px(k * 90, 10), cz = pz(k * 90, 10), ux = k % 2 == 0 ? 1 : 0, uz = 1 - ux, nx = -px(k * 90, 1), nz = -(pz(k * 90, 1) - CZ); w.fill(cx - 2 * ux, top - 2, cz - 2 * uz, cx + 2 * ux, top - 1, cz + 2 * uz, "smooth_quartz");
            Board.wall(w, cx + nx - 2 * ux, cz + nz - 2 * uz, cx + nx + 2 * ux, cz + nz + 2 * uz, top - 2, in[k], "门楣", to[k], 5, 2); }
    }
    static void column(int x, int z, int y0, int y1) { g.set(x, y0, z, "chiseled_quartz_block"); for (int y = y0 + 1; y < y1; y++) g.set(x, y, z, "quartz_pillar"); g.set(x, y1, z, "chiseled_quartz_block"); for (String[] d : new String[][]{{"1", "0", "west"}, {"-1", "0", "east"}, {"0", "1", "north"}, {"0", "-1", "south"}}) { int nx = x + Integer.parseInt(d[0]), nz = z + Integer.parseInt(d[1]); if (g.air(nx, y1, nz)) g.set(nx, y1, nz, "smooth_quartz_stairs[half=top,facing=" + d[2] + "]"); if (g.air(nx, y0, nz)) g.set(nx, y0, nz, "smooth_quartz_stairs[facing=" + d[2] + "]"); } }

    // ---------- NPC 弧廊 ----------
    /** 角色：名称、主色、手持物、对应去处。 */
    record Role(String name, String color, String item, String place) {}
    static final Role[] ROLES = {
        new Role("射箭教练", "red", "bow", "射箭场"), new Role("迷宫管理员", "green", "compass", "树篱迷宫"), new Role("寻宝队长", "purple", "spyglass", "全岛寻宝"), new Role("跑酷教练", "lime", "feather", "瀑布跑酷"), new Role("新手向导", "yellow", "book", "主楼"),
        new Role("活动大使", "orange", "firework_rocket", "节庆草坪"), new Role("列车长", "blue", "clock", "环岛列车"), new Role("热气球领队", "pink", "paper", "热气球"), new Role("划船教练", "light_blue", "oak_boat", "划船赛道"), new Role("沙滩管家", "cyan", "heart_of_the_sea", "沙滩与栈桥")};
    static final double[] AT = {-54, -43, -32, -21, -10, 10, 21, 32, 43, 54};
    static void arcade() {
        double R = 31.5; for (int i = 0; i < AT.length; i++) npc(ROLES[i], AT[i], R);
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k <= 5; k++) { double a = s * (4.8 + k * 11); post(px(a, R + 3.4), pz(a, R + 3.4)); post(px(a, R + 6.6), pz(a, R + 6.6)); }
        for (int x = -42; x <= 42; x++) for (int z = CZ - 42; z <= 6; z++) { double r = rad(x, z), a = Math.abs(ang(x, z)); if (a < 3.6 || a > 61.4) continue; double q = r - R; if (q < 2.4 || q > 7.6) continue; int y = Y + 6; boolean beam = Math.abs(q - 3.4) < .55 || Math.abs(q - 6.6) < .55, raft = Math.floorMod((int) Math.round(a / 2.75), 2) == 0; if (beam) g.set(x, y, z, "smooth_sandstone"); if (raft) g.set(x, y + 1, z, Math.abs(ang(x, z)) < 45 ? "stripped_oak_log[axis=z]" : "stripped_oak_log[axis=x]"); double n = G.noise(x * .22, z * .22, 77); if (n > .02) g.set(x, y + (raft ? 2 : 1), z, Mix.of("~flowering_azalea_leaves*3|azalea_leaves*2|cherry_leaves").at(x, y, z)); if (n > .33 && q > 6 && g.air(x, y - 1, z)) g.set(x, y - 1, z, "cherry_leaves");
            g.mark(x, z, G.KEEP); }
        // 弧廊背后的绿篱与花带
        for (int x = -42; x <= 42; x++) for (int z = CZ - 42; z <= 6; z++) { double r = rad(x, z), a = Math.abs(ang(x, z)), q = r - R; if (a < 7 || a > 58 || q < 5.9 || q > 7.4 || !g.air(x, Y + 1, z)) continue; if ((a + .01) % 11 > 9.6 || !inside(x, z)) continue; g.set(x, Y, z, "grass_block"); g.set(x, Y + 1, z, Mix.of(q > 6.6 ? "~azalea_leaves*2|flowering_azalea_leaves" : "~pink_tulip|allium|oxeye_daisy|white_tulip").at(x, Y + 1, z)); }
    }
    static void post(int x, int z) { g.set(x, Y + 1, z, "chiseled_quartz_block"); for (int y = 2; y <= 5; y++) g.set(x, Y + y, z, "quartz_pillar"); g.mark(x, z, G.KEEP); }
    static void npc(Role r, double a, double R) {
        int x = px(a, R), z = pz(a, R); for (int i = -2; i <= 2; i++) for (int k = -2; k <= 2; k++) { double d = Math.hypot(i, k); if (d > 2.3) continue; g.set(x + i, Y + 1, z + k, d < 1.5 ? d < .5 ? r.color + "_concrete" : "smooth_quartz" : "smooth_quartz_slab"); g.mark(x + i, z + k, G.KEEP); }
        int bx = px(a, R + 3.4), bz = pz(a, R + 3.4); g.set(bx, Y + 5, bz, "iron_chain"); g.set(bx, Y + 4, bz, "lantern[hanging=true]");
        double yaw = Math.toDegrees(Math.atan2(-(0 - x), CZ + 4 - z)); g.ents.add(mannequin(r, x + .5, Y + 2, z + .5, yaw)); Meta.add("npc", r.name, x + .5, Y + 2, z + .5, Math.round(yaw), r.place);
    }
    static final Map<String, Integer> RGB = Map.of("red", 0xB3312C, "green", 0x5E7C16, "purple", 0x8932B8, "lime", 0x80C71F, "yellow", 0xFED83D, "orange", 0xF9801D, "blue", 0x3C44AA, "pink", 0xF38BAA, "light_blue", 0x3AB3DA, "cyan", 0x169C9C);
    /** NPC 占位：原版人偶实体，标签 lobby_npc。 */
    static String mannequin(Role r, double x, double y, double z, double yaw) {
        int c = RGB.get(r.color); String dye = ",count:1,components:{\"minecraft:dyed_color\":" + c + "}}"; return String.format(Locale.ROOT, "{id:\"minecraft:mannequin\",Pos:[%.2fd,%.2fd,%.2fd],Rotation:[%.1ff,0f],Tags:[\"lobby_npc\"],immovable:1b,Invulnerable:1b,hide_description:1b,CustomNameVisible:1b,CustomName:{text:\"%s\",color:\"white\"},equipment:{chest:{id:\"minecraft:leather_chestplate\"%s,legs:{id:\"minecraft:leather_leggings\"%s,feet:{id:\"minecraft:leather_boots\"%s,mainhand:{id:\"minecraft:%s\",count:1}}}", x, y, z, yaw, r.name, dye, dye, dye, r.item);
    }

    // ---------- 主楼前庭 ----------
    static void forecourt() {
        for (int s = -1; s <= 1; s += 2) { int a = s * 12, b = s * 34; int x1 = Math.min(a, b), x2 = Math.max(a, b); for (int x = x1; x <= x2; x++) for (int z = -44; z <= -39; z++) { boolean e = x == x1 || x == x2 || z == -44 || z == -39; g.mark(x, z, G.KEEP); if (e) { g.set(x, Y, z, "smooth_sandstone"); g.set(x, Y + 1, z, "smooth_sandstone_slab"); } else { g.set(x, Y, z, z == -40 ? "smooth_sandstone_slab[waterlogged=true]" : "water"); g.set(x, Y - 1, z, (x + z) % 5 == 0 ? "sea_lantern" : "~light_blue_terracotta|prismarine"); g.set(x, Y - 2, z, "stone"); } } for (int i = 0; i < 4; i++) jet(s * (15 + i * 5), i % 2 == 0 ? -42 : -41, 2 + i % 2);
            for (int i = 0; i < 3; i++) flag(s * (38 + i * 5), -42, new String[]{"white", "light_blue", "cyan"}[i]); for (int i = 0; i < 2; i++) { int x = s * (44 + i * 8), z = -31; for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) { boolean e = Math.abs(dx) == 2 || Math.abs(dz) == 2; g.mark(x + dx, z + dz, G.KEEP); g.set(x + dx, Y, z + dz, e ? "smooth_sandstone" : "grass_block"); g.set(x + dx, Y + 1, z + dz, e ? "smooth_sandstone_slab" : G.rnd(x + dx, 3, z + dz, 5) < .6 ? "oxeye_daisy" : "allium"); } Flora.cypress(g, x, Y, z, 11 + i); } }
    }
    static void flag(int x, int z, String c) { g.set(x, Y + 1, z, "chiseled_quartz_block"); for (int y = 2; y <= 11; y++) g.set(x, Y + y, z, "iron_bars"); g.set(x, Y + 12, z, "gold_block"); for (int i = 1; i <= 4; i++) for (int k = 0; k < 3; k++) g.set(x + i, Y + 11 - k, z, (k == 1 ? "white" : c) + "_wool"); g.mark(x, z, G.KEEP); }

    // ---------- 广场边缘 ----------
    static void rim() {
        for (int x = -46; x <= 46; x++) for (int z = -26; z <= 46; z++) { if (!inside(x, z)) continue; double d = Plan.PADS[0].dist(x + .5, z + .5), a = ang(x, z); if (d < -6.4 || d > -1.6 || rad(x, z) < 38.6) continue; boolean gap = diff(a, 96) < 8 || diff(a, -96) < 8 || diff(a, -124.5) < 7 || diff(a, 180) < 23 || Math.abs(a) < 70; if (gap) continue; boolean e = d < -5.4 || d > -2.6 || diff(a, 96) < 9.6 || diff(a, -96) < 9.6 || diff(a, -124.5) < 8.6 || diff(a, 180) < 24.6; g.mark(x, z, G.KEEP); g.set(x, Y, z, e ? "smooth_sandstone" : "grass_block"); if (e) g.set(x, Y + 1, z, "smooth_sandstone_slab"); else g.set(x, Y + 1, z, Mix.of("~azalea_leaves*2|flowering_azalea_leaves*2|oxeye_daisy|allium|cornflower").at(x, Y + 1, z)); }
        for (double a : new double[]{112, 128, 144, -142, 78, -78}) { int x = px(a, 42), z = pz(a, 42); if (G.name(g.get(x, Y, z)).equals("grass_block")) { g.set(x, Y + 1, z, G.AIR); Flora.umbrella(g, x, Y, z, 9); } }
        for (double a : new double[]{108, 84, -84, -108, 160, -160}) lamp(px(a, 37.6), pz(a, 37.6));
    }
}
