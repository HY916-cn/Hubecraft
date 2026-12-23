package mod;

import java.util.*;
import lobby.*;

/** 冬日版导览：广场活动布告栏、地名与指南文字更新、导览图标注。 */
final class WinterGuide {
    static final String[][] BOARD = {{"圣诞树与市集", "主楼东侧", "沿黄线上坡"}, {"冰船竞速", "港湾码头", "穿过集市街"}, {"溜冰场", "海阶花园西侧", "向南下台阶"}, {"雪橇滑道", "热气球台旁", "山丘站登顶"}, {"雪球场", "滨海大道北侧", "潜水店旁上坡"}, {"冰雪城堡", "沙滩外冰面", "向南直行到底"}};
    static void build(G g) { board(Pen.site(g, 7, 79, -18, "south")); signs(g); names(g); MapArt.winter = true; }
    /** 冬日玩法的沿途指引：离开主路的转弯处各立一块牌。 */
    static void signs(G g) {
        Pen w = new Pen(g, 0, 0, 0); Txt.stand(w, 80, 68, 112, "south", "spruce", "yellow", true, "↑ 雪球场", "穿过窄巷上坡"); Txt.stand(w, -15, 72, 93, "east", "spruce", "yellow", true, "↑ 溜冰场", "往前走就是"); Txt.stand(w, -8, 66, 126, "north", "spruce", "yellow", true, "冰雪城堡 →", "踏上岸冰", "向右前方走");
        Guide.g = g; Guide.w = w; Guide.post(134, -66, Guide.to("热气球起点", 1, 0), Guide.to("雪橇滑道", 1, 0), Guide.to("山丘站", 1, .5), Guide.to("节庆草坪", -1, -.2), Guide.to("山坡上街", .2, 1));
    }
    static void board(Pen p) {
        for (int x = -4; x <= 4; x++) for (int z = -1; z <= 1; z++) for (int y = 1; y <= 7; y++) p.set(x, y, z, "air"); for (int s = -1; s <= 1; s += 2) { p.fill(3 * s, 1, 0, 3 * s, 5, 0, "stripped_spruce_log[axis=y]"); p.set(3 * s, 6, 0, "ochre_froglight"); p.set(4 * s, 1, 0, "red_glazed_terracotta"); p.set(4 * s, 2, 0, "spruce_leaves"); p.set(4 * s, 3, 0, "end_rod"); }
        p.fill(-2, 2, 0, 2, 4, 0, "spruce_planks"); for (int x = -2; x <= 2; x++) { p.set(x, 5, 0, x == 0 ? "red_wool" : "spruce_leaves"); p.set(x, 1, 0, "snow_block"); p.set(x, 6, 0, Math.abs(x) == 1 ? "ochre_froglight" : x == 0 ? "gold_block" : "spruce_leaves"); }
        for (int i = 0; i < 6; i++) { int x = (i % 3 - 1) * 2, y = i < 3 ? 4 : 2; Txt.wall(p, x, y, 1, "south", "spruce", i % 2 == 0 ? "yellow" : "white", true, BOARD[i][0], BOARD[i][1], BOARD[i][2]); } for (int x = -1; x <= 1; x += 2) for (int y = 2; y <= 4; y++) p.set(x, y, 0, y == 3 ? "red_wool" : "spruce_planks"); Txt.label(p.g, p.wx(0, 1) + .5, p.wy(7) + .2, p.wz(0, 1) + .5, 0, 1.5, "white", 0x50000000, "冬日活动"); p.markRect(-4, -1, 4, 1, G.KEEP);
    }
    /** 节庆草坪在冬日版中称为冬日市集；指南末页改为冬日活动。 */
    static void names(G g) {
        Map<String, String> m = new LinkedHashMap<>(); m.put(Guidebook.PAGES[4].replace("\n", "\\n"), "冬日限定\\n\\n圣诞树与冬日市集\\n冰船竞速\\n溜冰场\\n雪橇滑道\\n雪球场\\n冰雪城堡\\n\\n位置见广场布告栏。"); m.put("节庆草坪", "冬日市集"); m.put("划船竞速", "冰船竞速"); for (var e : g.be.entrySet()) e.setValue(swap(e.getValue(), m)); g.ents.replaceAll(s -> swap(s, m));
        Set<String> gone = Set.of("节庆草坪", "野餐草坪", "薰衣草坡"); Meta.ALL.removeIf(q -> gone.contains(q.name())); Meta.ALL.replaceAll(q -> new Meta.Spot(q.kind(), swap(q.name(), m), q.x(), q.y(), q.z(), q.yaw(), swap(q.note(), m)));
    }
    static String swap(String s, Map<String, String> m) { for (var e : m.entrySet()) s = s.replace(e.getKey(), e.getValue()); return s; }
}
