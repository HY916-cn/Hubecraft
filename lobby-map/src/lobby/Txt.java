package lobby;

/** 陈设用的实体与带数据的方块：方块展示实体、物品展示框、展示架、雕纹书架、旗帜。 */
public final class Txt {
    static String f(double v) { return String.format(java.util.Locale.ROOT, "%.4fd", v); }
    static String ff(double v) { return String.format(java.util.Locale.ROOT, "%.3ff", v); }
    /** 方块展示实体：以 (x,y,z) 为中心、宽高深为 w×h×d 的方块，先绕自身进深轴转 roll 度，再绕竖轴转 yaw 度。more 为附加数据，如 "view_range:0.6f,"；小景留空时按大小定可见距离，最小的 20 格，大半格以上的 64 格。 */
    public static void block(G g, String tag, double x, double y, double z, double w, double h, double d, double yaw, double roll, String block, String more) {
        if (more.isEmpty() && tag.equals("lobby_scene")) more = String.format(java.util.Locale.ROOT, "view_range:%.2ff,", Math.max(20, Math.min(64, 16 + 64 * Math.max(w, Math.max(h, d)))) / 64);
        double u = Math.toRadians(yaw) / 2, v = Math.toRadians(roll) / 2, a = Math.sin(u) * Math.sin(v), b = Math.sin(u) * Math.cos(v), c = Math.cos(u) * Math.sin(v), e = Math.cos(u) * Math.cos(v), px = w / 2, py = h / 2, pz = d / 2, tx = 2 * (b * pz - c * py), ty = 2 * (c * px - a * pz), tz = 2 * (a * py - b * px);
        g.ents.add(String.format(java.util.Locale.ROOT, "{id:\"minecraft:block_display\",Pos:[%.4fd,%.4fd,%.4fd],Tags:[\"%s\"],block_state:%s,%stransformation:{left_rotation:[%.5ff,%.5ff,%.5ff,%.5ff],right_rotation:[0f,0f,0f,1f],translation:[%.4ff,%.4ff,%.4ff],scale:[%.4ff,%.4ff,%.4ff]}}", x, y, z, tag, state(block), more, a, b, c, e, -(px + e * tx + b * tz - c * ty), -(py + e * ty + c * tx - a * tz), -(pz + e * tz + a * ty - b * tx), w, h, d));
    }
    /** 方块状态的存储写法，如 rose_bush[half=upper]。 */
    static String state(String b) { int i = b.indexOf('['); if (i < 0) return "{id:\"minecraft:" + b + "\"}"; return "{id:\"minecraft:" + b.substring(0, i) + "\",properties:{" + b.substring(i + 1, b.length() - 1).replaceAll("(\\w+)=(\\w+)", "$1:\"$2\"") + "}}"; }
    static final java.util.regex.Pattern AT = java.util.regex.Pattern.compile("(block_display\",Pos:\\[)([-0-9.]+)d,([-0-9.]+)d,([-0-9.]+)d(\\].*translation:\\[)([-0-9.]+)f,([-0-9.]+)f,([-0-9.]+)f");
    /** 游戏按落点所在的格子取光：落点埋在不透光方块里的展示件，把落点挪到最近的透光格，外形位置不变。 */
    static void lit(G g) {
        int n = 0, bad = 0; for (int i = 0; i < g.ents.size(); i++) { String s = g.ents.get(i); if (s.contains("brightness")) continue; var m = AT.matcher(s); if (!m.find()) continue; double[] p = {Double.parseDouble(m.group(2)), Double.parseDouble(m.group(3)), Double.parseDouble(m.group(4))}, best = null; if (!dark(g, p)) continue; double r = 9;
            for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) for (int c = -2; c <= 2; c++) { double[] q = {near(p[0], a), near(p[1], b), near(p[2], c)}; double l = Math.abs(q[0] - p[0]) + Math.abs(q[1] - p[1]) + Math.abs(q[2] - p[2]); if (l < r && !dark(g, q)) { r = l; best = q; } }
            if (best == null) { bad++; continue; } g.ents.set(i, s.substring(0, m.start()) + m.group(1) + String.format(java.util.Locale.ROOT, "%.4fd,%.4fd,%.4fd", best[0], best[1], best[2]) + m.group(5) + String.format(java.util.Locale.ROOT, "%.4ff,%.4ff,%.4ff", Double.parseDouble(m.group(6)) + p[0] - best[0], Double.parseDouble(m.group(7)) + p[1] - best[1], Double.parseDouble(m.group(8)) + p[2] - best[2]) + s.substring(m.end())); n++; }
        System.err.println("  展示件落点移出遮光方块 " + n + " 件" + (bad > 0 ? "，仍被遮住 " + bad + " 件" : ""));
    }
    /** 与 v 相邻 k 格的格子里离 v 最近的坐标。 */
    static double near(double v, int k) { double f = Math.floor(v) + k; return k == 0 ? v : k > 0 ? f + .02 : f + .98; }
    static boolean dark(G g, double[] p) { return g.get((int) Math.floor(p[0]), (int) Math.floor(p[1]), (int) Math.floor(p[2])).getLightDampening() >= 15; }
    static int dir(String f) { return switch (f) { case "down" -> 0; case "up" -> 1; case "north" -> 2; case "south" -> 3; case "west" -> 4; default -> 5; }; }
    /** 物品展示框：位于 (x,y,z) 格、贴在 facing 反方向的墙上。item 为物品 SNBT，如 {id:"minecraft:bread",count:1}。 */
    public static void frame(Pen p, int x, int y, int z, String facing, String item, boolean invisible) {
        int wx = p.wx(x, z), wy = p.wy(y), wz = p.wz(x, z); String fc = facing.equals("up") || facing.equals("down") ? facing : p.dir(facing); double yaw = switch (fc) { case "south" -> 0; case "west" -> 90; case "north" -> 180; case "east" -> 270; default -> 0; };
        p.g.ents.add("{id:\"minecraft:item_frame\",Pos:[" + f(wx + .5) + "," + f(wy + .5) + "," + f(wz + .5) + "],block_pos:[I;" + wx + "," + wy + "," + wz + "],Rotation:[" + ff(yaw) + ",0f],Facing:" + dir(fc) + "b,Fixed:1b,Invisible:" + (invisible ? 1 : 0) + "b,Invulnerable:1b,ItemDropChance:0f,Item:" + item + "}");
    }
    static String item(String id) { return id.startsWith("{") ? id : "{id:\"minecraft:" + id + "\",count:1}"; }
    /** 展示架：陈列 1~3 件物品。facing 为正面朝向。 */
    public static void shelf(Pen p, int x, int y, int z, String facing, String wood, String... items) {
        p.set(x, y, z, wood + "_shelf[facing=" + facing + "]"); StringBuilder b = new StringBuilder("{id:\"minecraft:shelf\",align_items_to_bottom:1b,Items:["); for (int i = 0; i < Math.min(3, items.length); i++) if (items[i] != null) { String it = item(items[i]); b.append(b.charAt(b.length() - 1) == '[' ? "" : ",").append("{Slot:").append(i).append("b,").append(it.substring(1)); } p.nbt(x, y, z, b.append("]}").toString());
    }
    /** 雕纹书架附带书本数据。 */
    public static void books(Pen p, int x, int y, int z, String facing) { StringBuilder st = new StringBuilder("chiseled_bookshelf[facing=" + facing), it = new StringBuilder(); for (int i = 0; i < 6; i++) { boolean on = G.rnd(p.wx(x, z) * 7 + i, p.wy(y), p.wz(x, z), 91) < .75; st.append(",slot_").append(i).append("_occupied=").append(on); if (on) it.append(it.length() > 0 ? "," : "").append("{Slot:").append(i).append("b,id:\"minecraft:").append(i % 3 == 0 ? "writable_book" : "book").append("\",count:1}"); } p.set(x, y, z, st + "]"); p.nbt(x, y, z, "{id:\"minecraft:chiseled_bookshelf\",last_interacted_slot:-1,Items:[" + it + "]}"); }
    /** 旗帜图案：(壁挂) color 底色，patterns 形如 "stripe_center:white"。 */
    public static void banner(Pen p, int x, int y, int z, String facing, String color, String... patterns) {
        p.set(x, y, z, color + "_wall_banner[facing=" + facing + "]"); StringBuilder b = new StringBuilder("{id:\"minecraft:banner\",patterns:["); for (int i = 0; i < patterns.length; i++) { String[] k = patterns[i].split(":"); b.append(i > 0 ? "," : "").append("{pattern:\"minecraft:").append(k[0]).append("\",color:\"").append(k[1]).append("\"}"); } p.nbt(x, y, z, b.append("]}").toString());
    }
}
