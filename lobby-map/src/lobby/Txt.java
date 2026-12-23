package lobby;

/** 文字与展示：告示牌、悬挂告示牌、悬浮文字、物品展示框、展示架。 */
public final class Txt {
    static String q(String s) { return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""; }
    static String side(String color, boolean glow, String... l) { StringBuilder b = new StringBuilder("{color:\"" + color + "\",has_glowing_text:" + (glow ? 1 : 0) + "b,messages:["); for (int i = 0; i < 4; i++) b.append(i > 0 ? "," : "").append(q(i < l.length ? l[i] : "")); return b.append("]}").toString(); }
    static String nbt(String id, String color, boolean glow, String... l) { String s = side(color, glow, l); return "{id:\"minecraft:" + id + "\",is_waxed:1b,front_text:" + s + ",back_text:" + s + "}"; }
    /** 壁挂告示牌：每行至多 9 个汉字。(x,y,z) 为告示牌所在格，facing 为朝向。 */
    public static void wall(Pen p, int x, int y, int z, String facing, String wood, String color, boolean glow, String... l) { p.set(x, y, z, wood + "_wall_sign[facing=" + facing + "]"); p.nbt(x, y, z, nbt("sign", color, glow, l)); }
    /** 立式告示牌，facing 为正面朝向。 */
    public static void stand(Pen p, int x, int y, int z, String facing, String wood, String color, boolean glow, String... l) { int r = switch (facing) { case "south" -> 0; case "west" -> 4; case "north" -> 8; default -> 12; }; p.set(x, y, z, wood + "_sign[rotation=" + r + "]"); p.nbt(x, y, z, nbt("sign", color, glow, l)); }
    /** 悬挂告示牌（挂在方块下方），每行至多 6 个汉字。facing 为正面朝向。 */
    public static void hang(Pen p, int x, int y, int z, String facing, String wood, String color, boolean glow, String... l) { int r = switch (facing) { case "south" -> 0; case "west" -> 4; case "north" -> 8; default -> 12; }; p.set(x, y, z, wood + "_hanging_sign[rotation=" + r + "]"); p.nbt(x, y, z, nbt("hanging_sign", color, glow, l)); }
    /** 墙挑悬挂告示牌：牌面平行于 facing 所示方向。 */
    public static void wallHang(Pen p, int x, int y, int z, String facing, String wood, String color, boolean glow, String... l) { p.set(x, y, z, wood + "_wall_hanging_sign[facing=" + facing + "]"); p.nbt(x, y, z, nbt("hanging_sign", color, glow, l)); }

    static String f(double v) { return String.format(java.util.Locale.ROOT, "%.4fd", v); }
    static String ff(double v) { return String.format(java.util.Locale.ROOT, "%.3ff", v); }
    /** 悬浮文字（世界坐标），标签 lobby_guide；yaw 为 NaN 时始终朝向玩家。bg 为 ARGB 底色。 */
    public static void label(G g, double x, double y, double z, double yaw, double scale, String color, int bg, String text) {
        String t = "{text:" + q(text) + ",color:\"" + color + "\"}"; g.ents.add("{id:\"minecraft:text_display\",Pos:[" + f(x) + "," + f(y) + "," + f(z) + "],Rotation:[" + ff(Double.isNaN(yaw) ? 0 : yaw) + ",0f],Tags:[\"lobby_guide\"],billboard:\"" + (Double.isNaN(yaw) ? "vertical" : "fixed") + "\",alignment:\"center\",background:" + bg + ",line_width:400,shadow:0b,view_range:0.7f,text:" + t + ",transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[" + ff(scale) + "," + ff(scale) + "," + ff(scale) + "]}}");
    }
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
