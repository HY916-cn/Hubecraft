package mod;

import lobby.*;
import java.util.*;

/** 海底隧道：集市弯街穿过铁路台地、通往港湾的一段。两侧通高的海蓝玻璃后是珊瑚礁，礁石背后隔着屏障方块是一道透光的水幕，水幕里有鱼游动；头顶是一幅仰望海面的长卷。 */
public final class Undersea {
    static G g; static Pen w; static final String RIB = "dark_prismarine", CAP = "waxed_oxidized_cut_copper", GLASS = "light_blue_stained_glass"; static final int TOP = 73;

    public static void build(G gg, Terrain t) { g = gg; w = new Pen(g, 0, 0, 0); warm(); passage(); reef(); meadow(); port(); Board.ceiling(g, 108, TOP, 88, "壁画", "仰望海面", 8, 15); }

    /** 隧道一带用暖海的水色。 */
    static void warm() { int b = G.BIOMES.indexOf("warm_ocean"); for (int x = 100; x <= 119; x++) for (int z = 84; z <= 103; z++) g.biome[G.col(x, z)] = (byte) b; }
    static boolean roof(int x, int z) { return g.get(x, TOP + 1, z).isSolidRender(); }
    /** 街道净空：自西侧玻璃到东侧玻璃，顶高 5 格；最外一圈拱石留作洞口。 */
    static void passage() {
        for (int z = 87; z <= 102; z++) for (int x = z <= 95 ? 108 : 109, e = z <= 92 ? 114 : 115; x <= e; x++) { if (!roof(x, z) || z <= 93 && (!roof(x + 1, z) || !roof(x, z - 1) || !roof(x + 1, z - 1))) continue; for (int y = z <= 90 ? 70 : 69; y <= TOP; y++) g.set(x, y, z, G.AIR); }
    }

    // ---------- 水族窗 ----------
    /** 自玻璃 gx 向内依次为：陈列 dry 格、礁石与屏障一格、水幕一格、背墙。z0..z1 为玻璃范围，南北两端立墙；wet 以南不设水幕。 */
    static void tank(int gx, int s, int dry, int z0, int z1, int wet) {
        int rx = gx + s * (dry + 1), vx = rx + s, bx = vx + s; for (int z = z0 - 1; z <= z1 + 1; z++) for (int x = gx; x != bx + s; x += s) { if (z > wet && x == bx) continue; boolean end = z < z0 || z > z1, top; for (int y = 68; y <= TOP; y++) { top = y == TOP; g.set(x, y, z, end ? "cut_sandstone" : y == 68 ? x == gx ? CAP : x == vx || x == bx ? RIB : "sand" : x == gx ? top ? CAP : GLASS : top ? x == gx + s && Math.floorMod(z - z0, 3) == 1 ? "sea_lantern" : RIB : x == bx ? Math.floorMod(z + y * 2, 5) == 0 ? "sea_lantern" : "prismarine_bricks" : x == vx ? z > wet ? "prismarine_bricks" : "water" : x == rx ? z > wet ? "prismarine" : "barrier" : "air"); } if (!roof(x, z)) g.set(x, TOP + 1, z, "stone_bricks"); if (!g.get(x, 67, z).isSolidRender()) g.set(x, 67, z, "stone_bricks"); }
        double fx = gx + .5 - s * .53; for (int z = z0 + 3; z < z1; z += 3) Txt.block(g, "lobby_scene", fx, 71, z, .07, 4, .1, 0, 0, "waxed_oxidized_copper", ""); Txt.block(g, "lobby_scene", fx, 69.08, (z0 + z1 + 1) / 2.0, .1, .16, z1 - z0 + 1, 0, 0, CAP, "");
    }
    /** 两端石墙朝窗内的一面贴海晶石砖，隔着玻璃看不到石墙；礁石挡住的格子不贴。 */
    static void line(int gx, int s, int dry, int z0, int z1) { for (int i = 0; i <= dry + 1; i++) for (int y = 69; y < TOP; y++) for (int z : new int[]{z0, z1}) { int x = gx + s * i; if (!g.get(x, y, z).isSolidRender()) Txt.block(g, "lobby_scene", x + .5, y + .5, z == z0 ? z + .012 : z + .988, 1, 1, .02, 0, 0, "prismarine_bricks", ""); } }
    static String coral(String c) { return c + "_coral_block"; }
    /** 礁石：贴着水幕的一列珊瑚块，高 h。 */
    static void rock(int x, int z, String... s) { for (int i = 0; i < s.length; i++) g.set(x, 69 + i, z, s[i]); }
    /** 陈列格里的单块珊瑚，沙下藏一格水。 */
    static void lump(int x, int z, String c) { g.set(x, 68, z, "water"); g.set(x, 69, z, coral(c)); }
    /** 珊瑚枝与珊瑚扇是展示实体：陈列格里没有水，方块形态的珊瑚枝一有邻格变动就会枯死。 */
    static void sprig(int x, int y, int z, String c, boolean fan) { show(x, y, z, c + (fan ? "_coral_fan" : "_coral") + "[waterlogged=false]"); }
    static void wall(int x, int y, int z, String c, String f) { show(x, y, z, c + "_coral_wall_fan[waterlogged=false,facing=" + f + "]"); }
    static void show(int x, int y, int z, String s) { Txt.block(g, "lobby_scene", x + .5, y + .5, z + .5, 1, 1, 1, 0, 0, s, ""); }
    static void weed(int x, int z, int h) { for (int i = 0; i < h; i++) g.set(x, 69 + i, z, i == h - 1 ? "twisting_vines[age=25]" : "twisting_vines_plant"); }

    /** 西窗：自北向南为紫、蓝、金、红四丛珊瑚，正中的沙地上半埋着一只宝箱。 */
    static void reef() {
        tank(107, -1, 2, 87, 95, 95); int r = 104; rock(r, 87, coral("bubble"), coral("bubble"), coral("bubble")); rock(r, 88, coral("bubble"), coral("brain")); rock(r, 89, coral("brain")); rock(r, 90, coral("tube"), coral("tube"), coral("tube")); rock(r, 91, coral("tube")); rock(r, 93, coral("horn")); rock(r, 94, coral("horn"), coral("fire"), coral("fire")); rock(r, 95, coral("fire"), coral("fire"), coral("fire"), coral("fire"));
        lump(105, 87, "bubble"); sprig(105, 70, 87, "bubble", false); wall(105, 71, 87, "bubble", "east"); lump(105, 88, "brain"); sprig(105, 70, 88, "brain", true); sprig(106, 69, 87, "brain", false); sprig(106, 69, 88, "bubble", true); sprig(105, 69, 89, "tube", false); wall(105, 70, 90, "tube", "east"); wall(105, 71, 90, "tube", "east"); lump(105, 90, "tube"); sprig(105, 69, 91, "tube", true); weed(106, 90, 1);
        g.set(105, 69, 92, "chest[facing=east]"); w.nbt(105, 69, 92, "{id:\"minecraft:chest\",Items:[]}"); g.set(106, 69, 91, "decorated_pot[facing=east]"); w.nbt(106, 69, 91, "{id:\"minecraft:decorated_pot\"}"); weed(105, 93, 3); sprig(106, 69, 93, "horn", true); lump(105, 94, "horn"); sprig(105, 70, 94, "horn", false); wall(105, 71, 94, "fire", "east"); lump(105, 95, "fire"); wall(105, 70, 95, "fire", "east"); wall(105, 72, 95, "fire", "east"); sprig(106, 69, 95, "fire", false); sprig(106, 69, 94, "horn", false); weed(106, 89, 2);
        Board.Frame q = new Board.Frame(g, 105.6, 69, 91.5, "east", "lobby_scene"); fish(q, 3.1, 2.5, .2, 1, 1.1, "小丑"); fish(q, 2.2, 1.9, .5, 1, .9, "小丑"); fish(q, .5, 2.9, 0, -1, 1.2, "蓝吊"); fish(q, -.7, 2.4, .4, -1, 1, "蓝吊"); fish(q, -2.2, 3.1, .1, 1, 1.15, "神仙"); fish(q, -3.0, 2.1, .6, -1, .95, "小丑"); fish(q, 1.4, 3.3, .3, 1, .85, "神仙");
        live(103, 87, 95); line(107, -1, 2, 87, 95);
    }
    /** 东窗：海草林，草间几丛珊瑚。 */
    static void meadow() {
        tank(116, 1, 1, 94, 101, 99); int r = 118; rock(r, 94, coral("tube"), coral("tube")); rock(r, 95, coral("tube")); rock(r, 97, coral("brain"), coral("brain")); rock(r, 98, coral("bubble")); g.set(118, 69, 100, "prismarine_bricks"); weed(117, 94, 3); sprig(117, 69, 95, "tube", true); weed(117, 96, 2); wall(117, 70, 97, "brain", "west"); sprig(117, 69, 97, "brain", false); weed(117, 98, 3); sprig(117, 69, 99, "bubble", false); weed(117, 100, 3); weed(117, 101, 2);
        Board.Frame q = new Board.Frame(g, 117.4, 69, 98, "west", "lobby_scene"); fish(q, -2.4, 2.4, .1, 1, 1, "神仙"); fish(q, -.6, 2.8, .2, -1, 1.1, "小丑"); fish(q, .5, 2.2, .2, -1, .9, "小丑"); fish(q, 2.3, 2.9, .1, 1, 1.1, "蓝吊"); live(119, 94, 99); line(116, 1, 1, 94, 101);
        // 背墙露在桥台外的几格，外面再包一层与桥台相同的石砖
        for (int z = 98; z <= 101; z++) for (int x = z <= 99 ? 121 : 120, y = 68; y <= TOP; y++) if (!g.get(x, y, z).isSolidRender()) g.set(x, y, z, "stone_bricks");
    }
    /** 用小方块拼成的热带鱼，头朝 dir 一侧。 */
    static void fish(Board.Frame q, double side, double up, double out, int dir, double m, String kind) {
        String a, b, c; double h; switch (kind) { case "小丑" -> { a = "orange_wool"; b = "white_wool"; c = "orange_wool"; h = .26; } case "蓝吊" -> { a = "blue_wool"; b = "light_blue_wool"; c = "yellow_wool"; h = .28; } default -> { a = "yellow_wool"; b = "white_wool"; c = "black_wool"; h = .36; } }
        q.put(side, up, out, .44 * m, h * m, .13 * m, 0, a).put(side + dir * .26 * m, up - .01, out, .12 * m, h * .62 * m, .11 * m, 0, a).put(side + dir * .10 * m, up, out, .07 * m, (h + .015) * m, .145 * m, 0, b).put(side - dir * .29 * m, up, out, .13 * m, h * .85 * m, .05 * m, 0, c).put(side - dir * .02 * m, up + (h / 2 + .04) * m, out, .24 * m, .08 * m, .05 * m, 0, c).put(side + dir * .24 * m, up + .03 * m, out, .045 * m, .045 * m, .135 * m, 0, "black_wool");
    }
    /** 水幕里游动的活鱼：原版常见花色，不会消失，也不受伤害。 */
    static void live(int x, int z0, int z1) { for (int z = z0; z <= z1; z += 2) g.ents.add(String.format(Locale.ROOT, "{id:\"minecraft:tropical_fish\",Pos:[%.1fd,%.1fd,%.1fd],Rotation:[%.1ff,0f],Variant:%d,PersistenceRequired:1b,FromBucket:1b,Invulnerable:1b,Silent:1b,Tags:[\"lobby_fish\"]}", x + .5, 70.3 + z % 3, z + .5, z % 4 < 2 ? 0. : 180., FISH[Math.floorMod(x * 3 + z, FISH.length)])); }
    static final int[] FISH = net.minecraft.world.entity.animal.fish.TropicalFish.COMMON_VARIANTS.stream().mapToInt(net.minecraft.world.entity.animal.fish.TropicalFish.Variant::getPackedId).toArray();

    // ---------- 南段西墙：一扇圆舷窗 ----------
    static void port() { for (int z = 100; z <= 102; z++) for (int y = 69; y <= TOP; y++) w.set(108, y, z, y == TOP ? CAP : RIB); w.fill(108, 69, 96, 108, TOP, 96, "cut_sandstone"); Board.at(g, 109, 70, 102, "east", "壁画", "舷窗", 3, 3); }
}
