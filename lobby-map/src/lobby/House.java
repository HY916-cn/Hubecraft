package lobby;

/** 小镇建筑：按风格生成立面、屋顶与室内空壳。局部坐标：z=0 正立面，y=0 为地面方块，首层室内地坪与地面齐平。 */
public final class House {
    /** wall 墙面，trim 护角与线脚（需有 stairs/slab），plinth 勒脚，roof 瓦，wood 门窗木作，a/b 遮阳篷双色。 */
    public record Style(String wall, String trim, String plinth, Kit.Tile roof, String wood, String a, String b) {}
    public static final Style WHITE = new Style("smooth_quartz", "smooth_sandstone", "stone_bricks*3|andesite", Kit.TERRA, "waxed_oxidized_copper", "white", "light_blue"), CREAM = new Style("smooth_sandstone*6|cut_sandstone*.5", "quartz", "stone_bricks*2|tuff_bricks", Kit.RUST, "dark_oak", "white", "orange"), PEACH = new Style("white_terracotta", "smooth_quartz", "polished_andesite*2|stone_bricks", Kit.TERRA, "dark_oak", "white", "lime"),
        ROSE = new Style("cherry_planks", "smooth_quartz", "polished_granite", Kit.CLAY, "spruce", "white", "pink"), OCHRE = new Style("~yellow_terracotta*4|sulfur", "smooth_sandstone", "mud_bricks*2|packed_mud", Kit.RUST, "dark_oak", "white", "yellow"), RUSSET = new Style("~terracotta*4|orange_terracotta", "smooth_sandstone", "stone_bricks*2|andesite", Kit.TERRA, "waxed_oxidized_copper", "white", "red"),
        LILAC = new Style("light_blue_terracotta", "smooth_quartz", "polished_andesite", Kit.CLAY, "pale_oak", "white", "magenta"), STONE = new Style("~stone_bricks*2|andesite*2|tuff_bricks|cobblestone", "smooth_sandstone", "cobblestone*2|mossy_cobblestone", Kit.CLAY, "spruce", "white", "green"), TIMBER = new Style("smooth_quartz*3|calcite", "stripped_dark_oak", "cobblestone*2|stone_bricks", Kit.THATCH, "spruce", "white", "brown");
    static final Style[] ALL = {WHITE, PEACH, CREAM, ROSE, WHITE, RUSSET, CREAM, OCHRE, LILAC, WHITE, PEACH, STONE};

    public final G g; public final Pen p; public final int w, d, x0, x1, z0, floors; public final Style s; public final boolean open; final int seed;
    public int gh = 5, fh = 4;
    public House(G g, Plan.Plot q, Style s, int floors, boolean open) { this(g, Pen.site(g, q.x(), q.y(), q.z(), q.face()), q.w(), q.d(), s, floors, open, q.id().hashCode()); }
    public House(G g, Pen p, int w, int d, Style s, int floors, boolean open, int seed) { this.g = g; this.p = p; this.w = w; this.d = d; this.s = s; this.floors = floors; this.open = open; this.seed = seed; x0 = -(w / 2); x1 = x0 + w - 1; z0 = -(d - 1); }
    double r(int k) { return G.rnd(seed, k, w * 31 + d, 777); }
    /** 墙顶 y（屋顶自 top()+1 起）。 */
    public int top() { return gh + (floors - 1) * fh; }
    String st(String f, boolean top) { return s.trim + "_stairs[facing=" + f + (top ? ",half=top]" : "]"); }
    String trim() { return s.trim.startsWith("stripped") ? s.trim + "_wood" : Kit.full(s.trim); }

    /** 墙体、楼板、护角、线脚。 */
    public House body() {
        p.clear(x0, 1, z0, x1, top() + 10, 0); p.fill(x0, -4, z0, x1, 0, 0, s.plinth); p.markRect(x0, z0, x1, 0, G.BUILD); p.fill(x0 + 1, 0, z0 + 1, x1 - 1, 0, -1, open ? "spruce_planks*3|stripped_spruce_log[axis=x]" : "stone"); p.walls(x0, 1, z0, x1, 1, 0, s.plinth); p.walls(x0, 2, z0, x1, top(), 0, s.wall);
        for (int f = 0; f < floors; f++) { int y = gh + f * fh; p.fill(x0 + 1, y, z0 + 1, x1 - 1, y, -1, "spruce_planks"); if (f < floors - 1) p.ring(x0, y, z0, x1, 0, trim()); }
        if (!s.trim.startsWith("stripped")) { Kit.quoins(p, x0, z0, x1, 0, 1, top(), trim()); Kit.cornice(p, x0, z0, x1, 0, top(), s.trim); } else { for (int[] c : new int[][]{{x0, z0}, {x1, z0}, {x0, 0}, {x1, 0}}) p.fill(c[0], 1, c[1], c[0], top(), c[1], "stripped_dark_oak_log"); p.ring(x0, top(), z0, x1, 0, "stripped_dark_oak_wood"); }
        return this;
    }
    /** 某一面的画笔：0 正 1 左(西) 2 背 3 右(东)，原点在该墙面中点。 */
    public Pen side(int q) { return switch (q) { case 0 -> p.at((x0 + x1) / 2, 0, 0); case 1 -> p.at(x0, 0, z0 / 2).turn(1); case 2 -> p.at((x0 + x1) / 2, 0, z0).turn(2); default -> p.at(x1, 0, z0 / 2).turn(3); }; }
    int[] range(int q) { int n = q % 2 == 0 ? w : d; int a, b; if (q == 0) { a = x0 - (x0 + x1) / 2; b = x1 - (x0 + x1) / 2; } else if (q == 2) { a = (x0 + x1) / 2 - x1; b = (x0 + x1) / 2 - x0; } else if (q == 1) { a = z0 - z0 / 2; b = -(z0 / 2); } else { a = z0 / 2; b = z0 / 2 - z0; } return new int[]{a, b}; }
    /** 在一面墙的某层均布开窗，返回各洞口左缘 x。ww 窗宽。 */
    int[] bays(int q, int ww, int max) { int[] r = range(q); int iw = r[1] - r[0] - 1, bw = ww + 2, n = Math.max(1, Math.min(max, (iw + 1) / (bw + 1))); if (n * bw > iw) n = Math.max(1, iw / bw); int[] o = new int[n]; double gap = (iw - n * bw) / (double) (n + (n > 1 ? -1 : 1)); for (int i = 0; i < n; i++) o[i] = r[0] + 1 + 1 + (int) Math.round(n > 1 ? i * (bw + gap) : gap); if (n > 1) for (int i = 0; i < n / 2; i++) o[n - 1 - i] = r[0] + r[1] - o[i] - ww + 1; return o; }
    /** 楼上窗户与阳台；side 与背面窗较少。 */
    public House windows() {
        for (int q = 0; q < 4; q++) { Pen f = side(q); boolean front = q == 0; int ww = (q % 2 == 0 ? w : d) >= 11 && r(1) < .6 && front ? 2 : 1;
            for (int l = front ? 1 : 0; l < floors; l++) { int y = (l == 0 ? 0 : gh + (l - 1) * fh) + 2, max = front ? 4 : q == 2 ? 3 : 2; if (l == 0 && open) continue;  int[] bs = bays(q, ww, max);
                for (int i = 0; i < bs.length; i++) { int x = bs[i]; double k = r(50 + q * 20 + l * 7 + i); boolean lit = k < .25; boolean mid = front && l == 1 && floors > 1 && i == bs.length / 2 && bs.length % 2 == 1 && r(2) < .75;
                    if (mid) { Kit.window(f, x, y - 1, 0, ww, 3, s.wood, true, s.wall); Kit.balcony(f, x - 2, x + ww + 1, y - 2, 0, 2, s.trim.startsWith("stripped") ? "spruce" : s.trim, "dark_oak_fence"); f.set(x - 2, y, 2, "azalea_leaves"); f.set(x + ww + 1, y, 2, "flowering_azalea_leaves"); }
                    else { Kit.window(f, x, y, 0, ww, 2, r(3) < .85 ? s.wood : null, lit, s.wall); f.fill(x, y + 2, 0, x + ww - 1, y + 2, 0, trim()); if (front && k > .35 || k > .85) Kit.sill(f, x, y, 0, ww, s.wood.equals("waxed_oxidized_copper") ? "spruce" : s.wood, seed + i); } } } }
        return this;
    }
    /** 民居首层：居中或偏置大门、门廊、两侧窗。 */
    public House homeFront() {
        Pen f = side(0); int[] r = range(0); int dx = r(4) < .5 ? 0 : (r(5) < .5 ? r[0] + 2 : r[1] - 2); Kit.door(f, dx, 1, 0, 1, s.wood.contains("copper") ? "spruce" : s.wood, false); f.fill(dx - 1, 1, 0, dx - 1, 3, 0, trim()); f.fill(dx + 1, 1, 0, dx + 1, 3, 0, trim()); f.set(dx, 3, 0, trim());
        String slab = s.trim.startsWith("stripped") ? "spruce" : s.trim; if (r(6) < .6) { for (int i = -1; i <= 1; i++) f.set(dx + i, 4, 1, s.roof.stair("north", false)); f.set(dx - 1, 3, 1, slab + "_stairs[facing=north,half=top]"); f.set(dx + 1, 3, 1, slab + "_stairs[facing=north,half=top]"); f.set(dx + 1, 2, 1, "lantern[hanging=true]"); } else { f.set(dx, 4, 1, slab + "_slab[type=bottom]"); Kit.sconce(f, dx + 2 <= r[1] ? dx + 2 : dx - 2, 3, 0, "lantern"); }
        for (int x = r[0] + 2; x <= r[1] - 2; x++) if (Math.abs(x - dx) >= 3 && Math.floorMod(x - dx, 3) == 0 || r[1] - r[0] > 7 && Math.abs(x - dx) == 4 && dx != 0 && x > r[0] + 1 && x < r[1] - 1 && false) { Kit.window(f, x, 2, 0, 1, 2, s.wood, r(60 + x) < .4, s.wall); if (r(70 + x) < .7) { f.set(x, 1, 1, "~azalea_leaves|flowering_azalea_leaves"); } else Kit.sill(f, x, 2, 0, 1, s.wood.contains("copper") ? "spruce" : s.wood, seed); }
        for (int x : new int[]{r[0], r[1]}) if (r(80 + x) < .5) Kit.ivy(f, x, top() - 1, 1, 3 + (int) (r(90 + x) * 5), "north"); return this;
    }
    /** 店铺首层：中央双开门 + 两侧橱窗 + 遮阳篷 + 店招。 */
    public House shopFront(String sign, String glass) {
        Pen f = side(0); int[] r = range(0); int a = r[0] + 1, b = r[1] - 1; int c0 = (a + b) / 2, dw = (b - a + 1) % 2 == 0 ? 2 : 1; f.fill(a, 1, 0, b, 1, 0, trim()); f.fill(a, 2, 0, b, 3, 0, glass); f.fill(a, 4, 0, b, 4, 0, "stripped_dark_oak_log[axis=x]"); for (int x : new int[]{c0 - 1, c0 + dw}) f.fill(x, 1, 0, x, 3, 0, trim()); f.clear(c0, 1, 0, c0 + dw - 1, 3, 0); f.fill(c0, 3, 0, c0 + dw - 1, 3, 0, glass); if (open) Kit.door(f, c0, 1, 0, dw, s.wood.contains("copper") ? "spruce" : s.wood, true); else Kit.door(f, c0, 1, 0, dw, s.wood.contains("copper") ? "spruce" : s.wood, false);
        Kit.awning(f, a, b, 4, 0, 2, s.a, s.b); if (sign != null) { Txt.wall(f, c0 - 2, 5, 1, "south", "dark_oak", "white", true, "", sign); f.set(c0 - 2, 5, 1, f.get(c0 - 2, 5, 1)); } return this;
    }
    /** 屋顶：0 平行街面双坡 1 山墙临街 2 四坡 3 露台 4 缓坡四坡。 */
    public House roof(int kind) {
        int y = top() + 1; switch (kind) {
            case 0 -> { Kit.gable(p, x0, z0, x1, 0, y, s.roof, true, 1, s.wall); int cx = r(7) < .5 ? x0 + 2 : x1 - 2; Kit.chimney(p, cx, y, z0 + 2, d / 2 + 1, "bricks*3|granite"); if (w >= 11 && d >= 11) dormer((x0 + x1) / 2, y + 1); }
            case 1 -> { Kit.gable(p, x0, z0, x1, 0, y, s.roof, false, 1, s.wall); Pen f = side(0); int c = (range(0)[0] + range(0)[1]) / 2; f.set(c, y + 1, 0, "glass_pane"); f.set(c, y + 1, -1, "ochre_froglight"); if (w >= 11) { f.set(c, y + 2, 0, "glass_pane"); f.set(c, y + 2, -1, "ochre_froglight"); } Kit.chimney(p, x1 - 2, y + 1, z0 + 3, w / 2, "bricks*3|granite"); }
            case 2 -> { int t = Kit.hip(p, x0, z0, x1, 0, y, s.roof, 1, 99); if (r(8) < .5) p.set((x0 + x1) / 2, t + 1, z0 / 2, "lightning_rod"); Kit.chimney(p, x0 + 2, y + 1, z0 + 2, 4, "bricks*3|granite"); }
            case 4 -> { int t = Kit.lowHip(p, x0, z0, x1, 0, y, s.roof, 1); Kit.chimney(p, x1 - 2, y + 1, z0 + 2, 3, "bricks*3|granite"); }
            default -> { p.fill(x0, y - 1, z0, x1, y - 1, 0, trim()); p.fill(x0 + 1, y - 1, z0 + 1, x1 - 1, y - 1, -1, "~smooth_stone*2|polished_andesite|stone_bricks"); String wl = s.trim.contains("sandstone") ? "sandstone_wall" : "diorite_wall"; p.ring(x0, y, z0, x1, 0, wl); for (int[] c : new int[][]{{x0, z0}, {x1, z0}, {x0, 0}, {x1, 0}}) { p.set(c[0], y, c[1], trim()); p.set(c[0], y + 1, c[1], "lantern"); }
                int px1 = x0 + 1, px2 = x1 - 1, pz1 = z0 + 1, pz2 = z0 + Math.max(4, d / 2); for (int x : new int[]{px1, px2}) for (int z : new int[]{pz1, pz2}) p.fill(x, y, z, x, y + 2, z, "stripped_oak_log"); for (int x = px1 - 1; x <= px2 + 1; x++) if (Math.floorMod(x - px1, 2) == 0 || x == px2 + 1) p.fill(x, y + 3, pz1 - 1, x, y + 3, pz2 + 1, "stripped_oak_log[axis=z]"); for (int x = px1; x <= px2; x++) for (int z = pz1; z <= pz2; z++) if (G.rnd(p.wx(x, z), y, p.wz(x, z), 11) < .42) p.set(x, y + 4, z, "~flowering_azalea_leaves*2|azalea_leaves*2|oak_leaves");
                Kit.table(p, (x0 + x1) / 2, y, pz1 + 2, "spruce"); Kit.chair(p, (x0 + x1) / 2 - 1, y, pz1 + 2, "east", "spruce"); Kit.chair(p, (x0 + x1) / 2 + 1, y, pz1 + 2, "west", "spruce"); for (int x = x0 + 2; x < x1 - 1; x += 2) if (r(100 + x) < .6) { p.set(x, y, -1, "composter[level=7]"); p.set(x, y + 1, -1, "~flowering_azalea_leaves|azalea_leaves"); } p.set(x1 - 2, y, -2, "barrel[facing=up]"); } }
        return this;
    }
    void dormer(int cx, int y) { int z = -2; p.fill(cx - 1, y, z, cx + 1, y + 1, z, s.wall); p.set(cx, y, z, "glass_pane"); p.set(cx, y + 1, z, "glass_pane"); p.fill(cx - 1, y, z - 1, cx + 1, y + 1, z - 2, s.wall); p.set(cx, y, z - 1, "ochre_froglight"); p.set(cx, y + 1, z - 1, "white_wool"); for (int k = 1; k >= -3; k--) { p.set(cx - 2, y + 1, z + k, s.roof.stair("east", false)); p.set(cx + 2, y + 1, z + k, s.roof.stair("west", false)); p.set(cx - 1, y + 2, z + k, s.roof.stair("east", false)); p.set(cx + 1, y + 2, z + k, s.roof.stair("west", false)); p.set(cx, y + 3, z + k, s.roof.slab("bottom")); p.set(cx, y + 2, z + k, s.roof.full()); } p.set(cx - 2, y + 1, z + 1, "air"); p.set(cx + 2, y + 1, z + 1, "air"); p.set(cx - 1, y + 2, z + 1, "air"); p.set(cx + 1, y + 2, z + 1, "air"); p.set(cx, y + 3, z + 1, "air"); p.set(cx, y + 2, z + 1, "air"); }
}
