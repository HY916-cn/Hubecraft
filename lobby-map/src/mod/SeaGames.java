package mod;

import lobby.*;

/** 沙滩游乐：排球场、螺旋水滑梯与投掷小摊。 */
final class SeaGames {
    static void build(G g, Terrain t) { volley(g); slide(g); stall(g); }

    /** 沙滩排球场：17×9 场地，北侧为入口与裁判椅。 */
    static void volley(G g) {
        Pen w = SeaKit.world(g).at(-58, 63, 135); w.markRect(-10, -7, 10, 7, G.KEEP); for (int x = -8; x <= 8; x++) for (int z = -4; z <= 4; z++) w.set(x, 0, z, Math.abs(x) == 8 || Math.abs(z) == 4 ? "smooth_quartz" : "sand"); for (int z = -3; z <= 3; z++) w.set(0, 0, z, z % 2 == 0 ? "smooth_quartz" : "sand");
        for (int z : new int[]{-5, 5}) { w.fill(0, 1, z, 0, 3, z, "stripped_pale_oak_wood"); w.set(0, 4, z, "lantern"); } for (int z = -4; z <= 4; z++) w.set(0, 2, z, "white_stained_glass_pane");
        for (int x : new int[]{-9, 9}) for (int z : new int[]{-5, 5}) { w.set(x, 0, z, "smooth_quartz"); w.fill(x, 1, z, x, 3, z, "pale_oak_fence"); w.set(x, 4, z, "lantern"); Txt.banner(w, x, 3, z + (z < 0 ? 1 : -1), z < 0 ? "south" : "north", x < 0 ? "light_blue" : "orange", "stripe_middle:white"); }
        // 裁判椅、球架与队员席
        w.fill(2, 1, -6, 2, 2, -6, "stripped_pale_oak_wood"); w.set(2, 3, -6, "pale_oak_stairs[facing=north]"); w.set(2, 1, -5, "ladder[facing=south]"); w.set(2, 2, -5, "ladder[facing=south]"); for (int i = 0; i < 3; i++) { w.set(4 + i, 1, -6, "spruce_trapdoor[facing=north,half=top]"); } w.set(4, 2, -6, "white_wool_slab[type=bottom]"); w.set(6, 2, -6, "yellow_wool_slab[type=bottom]");
        Kit.bench(w, -7, 1, 6, 3, "north", "spruce"); Kit.bench(w, 5, 1, 6, 3, "north", "spruce"); Txt.stand(w, -2, 1, -6, "north", "pale_oak", "black", true, "沙滩排球场", "两队隔网对打", "球落沙地得分"); for (int x : new int[]{-1, 1}) w.set(x, 0, -7, "smooth_quartz"); Meta.add("game", "沙滩排球场", -57.5, 64, 128.5, 0, "两队隔网对打，球落在对方沙地得分");
    }

    /** 投掷小摊：站在白线后，用雪球投中摊内靶心。 */
    static void stall(G g) {
        Pen p = Pen.site(g, 65, 64, 128, "south"); p.markRect(-5, -5, 5, 5, G.BUILD); for (int x = -4; x <= 5; x++) if (Math.floorMod(x + 65, 6) != 0) { p.fill(x, 0, -5, x, 2, -5, SeaKit.CREAM); p.set(x, 3, -5, SeaBeach.HEDGE.at(x + 65, 67, 123)); } for (int x = -4; x <= 4; x++) for (int z = -4; z <= 0; z++) { p.set(x, 0, z, "spruce_planks"); p.clear(x, 1, z, x, 6, z); }
        for (int x : new int[]{-4, 4}) { p.fill(x, 1, 0, x, 3, 0, "stripped_spruce_log"); p.fill(x, 1, -4, x, 4, -4, "stripped_spruce_log"); p.fill(x, 1, -3, x, 1, -1, "spruce_planks"); p.fill(x, 2, -3, x, 3, -3, "red_wool"); p.fill(x, 2, -2, x, 3, -2, "white_wool"); p.set(x, 4, -3, "red_wool"); } p.fill(-3, 1, -4, 3, 4, -4, "spruce_planks"); for (int x = -3; x <= 3; x++) p.set(x, 1, 0, x % 2 == 0 ? "red_wool" : "white_wool"); p.set(3, 1, 0, "air"); p.set(3, 2, 0, "air");
        StringBuilder balls = new StringBuilder(); for (int i = 0; i < 27; i++) balls.append(i > 0 ? "," : "").append("{Slot:").append(i).append("b,id:\"minecraft:snowball\",count:16}"); p.set(0, 1, 0, "barrel[facing=up]"); p.nbt(0, 1, 0, "{id:\"minecraft:barrel\",Items:[" + balls + "]}");
        for (int[] q : new int[][]{{-2, 4}, {-1, 2}, {0, 3}, {1, 4}, {2, 2}}) { p.set(q[0], q[1], -4, "target"); } p.set(-2, 1, -3, "spruce_fence"); p.set(-2, 2, -3, "decorated_pot"); p.set(1, 1, -3, "barrel[facing=up]"); p.set(1, 2, -3, "decorated_pot");
        for (int x = -5; x <= 5; x++) { String c = Math.floorMod(x, 2) == 0 ? "white" : "red"; p.set(x, 5, -5, c + "_wool_slab[type=top]"); p.set(x, 5, -4, c + "_wool"); p.set(x, 5, -3, c + "_wool"); p.set(x, 5, -2, c + "_wool_slab[type=bottom]"); p.set(x, 4, -2, c + "_wool_slab[type=top]"); p.set(x, 4, -1, c + "_wool"); p.set(x, 4, 0, c + "_wool_slab[type=bottom]"); p.set(x, 3, 1, c + "_wool_slab[type=top]"); }
        p.set(-3, 3, -1, "lantern[hanging=true]"); p.set(3, 3, -1, "lantern[hanging=true]"); p.set(-3, 1, -1, "barrel[facing=up]"); Txt.shelf(p, 3, 3, -3, "south", "spruce", "turtle_helmet", "nautilus_shell", "music_disc_cat");
        for (int x = -3; x <= 3; x++) p.set(x, 0, 3, "smooth_quartz"); Txt.stand(p, -5, 1, 1, "south", "pale_oak", "black", true, "投掷小摊", "柜台木桶取雪球", "站在白线后", "掷中靶心得分"); Meta.add("game", "投掷小摊", 65.5, 65, 131.5, 180, "从柜台木桶取雪球，站在白线后投掷摊内的靶心");
    }

    // ---------- 螺旋水滑梯 ----------
    static final int TX = 76, TZ = 134, TY = 63, TOP = 75;
    /** 塔内回旋楼梯通到塔顶，滑道自东侧出发，绕塔一周后向南伸出，末端跌入海中。 */
    static void slide(G g) {
        Pen w = SeaKit.world(g).at(TX, 0, TZ); w.markRect(-9, -9, 9, 9, G.KEEP);
        for (int x = -3; x <= 14; x++) for (int z = 13; z <= 30; z++) if (Math.hypot((x - 5.5) / 7, (z - 21) / 7.5) <= 1) SeaKit.dredge(g, TX + x, TZ + z, 6); // 落水区水深 6
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) { double d = Math.hypot(x, z); if (d > 3.65) continue; boolean rim = d > 2.95, post = Math.abs(x * z) == 6; double a = Math.toDegrees(Math.atan2(z, x)) + 360; w.set(x, TY, z, rim ? "smooth_quartz" : "spruce_planks");
            for (int y = TY + 1; y <= TOP + 4; y++) w.set(x, y, z, !rim ? "air" : y <= TOP ? Math.floorMod((int) Math.floor(a / 45 + (y - TY) * .45), 2) == 0 ? "waxed_oxidized_cut_copper" : "white_concrete" : post || y == TOP + 4 ? "white_concrete" : y == TOP + 1 ? "pale_oak_fence" : "air"); }
        SeaKit.spiral(w, TY + 1, TOP + 1, y -> 2.95, 4, 270, 1, "spruce", "stripped_pale_oak_wood"); for (int x = 0; x <= 2; x++) for (int z = -2; z <= -1; z++) w.set(x, TOP, z, "spruce_planks"); w.set(0, TOP + 1, 0, "stripped_pale_oak_wood"); w.set(0, TOP + 2, 0, "lantern");
        w.clear(-1, TY + 1, -3, 1, TY + 3, -3); for (int x : new int[]{-1, 1}) w.set(x, TY + 3, -3, "smooth_quartz_stairs[facing=" + (x < 0 ? "west" : "east") + ",half=top]"); w.clear(3, TOP + 1, -1, 3, TOP + 3, 1); for (int[] q : new int[][]{{-3, 0}, {0, 3}}) for (int y = TY + 4; y < TOP; y += 4) w.set(q[0], y, q[1], "ochre_froglight");
        Kit.spire(w, 0, 0, 4.7, TOP + 5, 7, Kit.TEAL, "waxed_oxidized_lightning_rod");
        chute(g, w); Txt.stand(w, -3, TY + 1, -5, "north", "pale_oak", "black", true, "螺旋水滑梯", "登塔入水", "顺流滑入大海"); for (int x : new int[]{-2, 2}) { w.set(x, TY + 1, -4, "stripped_pale_oak_wood"); w.set(x, TY + 2, -4, "lantern"); }
        Meta.add("game", "螺旋水滑梯", TX + .5, TY + 1, TZ - 4.5, 0, "沿塔内楼梯登顶，顺水滑入大海");
    }
    static int drop(double phi) { return (int) G.clamp(Math.floor((phi - 14) / 42.5), 0, 8); }
    static void chute(G g, Pen w) {
        String body = "yellow_concrete", rim = "white_concrete_slab[type=bottom]";
        for (int k = -1; k <= 0; k++) for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) { double r = Math.hypot(x, z), phi = Math.toDegrees(Math.atan2(z, x)); if (phi < 0) phi += 360; phi += 360 * k; if (r <= 3.65 || r > 7.35 || phi < -26 || phi >= 360 || k == -1 && phi >= 0) continue; trough(w, x, z, TOP - 1 - drop(phi), r > 4.5 && r <= 6.45 && phi >= -13, phi < 3, r > 6.45 || phi < -13, body, rim); }
        for (int z = 0; z <= 15; z++) for (int x = 4; x <= 7; x++) trough(w, x, z, z < 4 ? 66 : z < 9 ? 65 : 64, x == 5 || x == 6, false, true, body, rim);
        for (int i = 1; i <= 7; i++) { double a = Math.toRadians(i * 45); int x = i == 1 ? 4 : (int) Math.round(6.9 * Math.cos(a)), z = i == 1 ? 5 : (int) Math.round(6.9 * Math.sin(a)); int y = TOP - 2 - drop(i * 45); while (y > TY && (w.air(x, y, z) || G.name(w.get(x, y, z)).endsWith("_slab"))) w.set(x, y--, z, "stripped_pale_oak_wood"); } // 首根支柱落在下层滑道槽边 for (int z : new int[]{7, 14}) for (int x : new int[]{4, 7}) SeaKit.pile(w, x, z < 9 ? 64 : 63, z, "stripped_pale_oak_wood");
        SeaKit.flow(g, TX - 8, 58, TZ - 8, TX + 8, TOP + 1, TZ + 18);
    }
    static void trough(Pen w, int x, int z, int y, boolean run, boolean source, boolean lip, String body, String rim) { w.set(x, y, z, body); if (run) { w.set(x, y + 1, z, source ? "water" : "air"); w.set(x, y + 2, z, "air"); } else { w.set(x, y + 1, z, body); if (lip) w.set(x, y + 2, z, rim); } }
}
