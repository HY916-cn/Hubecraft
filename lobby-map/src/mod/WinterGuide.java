package mod;

import java.util.*;
import java.util.regex.*;
import lobby.*;

/** 冬日版导览：全岛统一的导视牌换成冬日名称，登记地点与指南末页随之更新；并供各处布置判断是否会挡牌。 */
final class WinterGuide {
    static final String[] PLAY = {"冬日市集", "冰船赛道", "溜冰场", "冰雪滑梯", "雪球场", "冰雪城堡"};
    static void build(G g) { rename(g, "节庆草坪", "冬日市集"); rename(g, "沙滩", "冰雪城堡"); names(g); MapArt.winter = true; }
    /** 换掉牌面上的地名；没有写着原名的牌时返回 false。 */
    static boolean rename(G g, String from, String to) { List<String> was = List.copyOf(g.ents); Board.rename(g, from, to); return !was.equals(g.ents); }

    // ---------- 让出牌面 ----------
    /** 全部牌面格：坐标、朝向、看牌者脚下高度。 */
    static final List<int[]> FACE = new ArrayList<>(); static final Set<Long> KEEP = new HashSet<>();
    /** 布置开始前记下每块牌占用的格子：牌面一层与它背后一层。 */
    static void scan(G g) { FACE.clear(); KEEP.clear(); Pattern p = Pattern.compile("block_pos:\\[I;(-?\\d+),(-?\\d+),(-?\\d+)\\].*?Facing:(\\d)b"); for (String e : g.ents) { if (!e.contains("lobby_board")) continue; Matcher m = p.matcher(e); if (!m.find()) continue; int x = Integer.parseInt(m.group(1)), y = Integer.parseInt(m.group(2)), z = Integer.parseInt(m.group(3)), f = Integer.parseInt(m.group(4)), nx = f == 5 ? 1 : f == 4 ? -1 : 0, nz = f == 3 ? 1 : f == 2 ? -1 : 0; int f0 = y; while (f0 > y - 12 && G.name(g.get(x + nx, f0 - 1, z + nz)).matches("air|light|barrier|snow|.*carpet|.*glass.*")) f0--; FACE.add(new int[]{x, y, z, nx, nz, f0}); KEEP.add(G.pack(x, y, z)); KEEP.add(G.pack(x - nx, y, z - nz)); } }
    /** 该格是否挡牌：牌面与牌背所在格，以及牌前 18 格以内、左右各宽一格、来人眼睛与牌面连线扫过的范围。 */
    static boolean sight(int x, int y, int z) { if (KEEP.contains(G.pack(x, y, z))) return true; for (int[] c : FACE) { int dx = x - c[0], dz = z - c[2], out = dx * c[3] + dz * c[4]; if (out < 0 || out > 18 || Math.abs(dx * c[4] - dz * c[3]) > 1) continue; double eye = c[5] + 1.62; if (y < c[1] + 1 - (c[1] + 1 - eye) * out / 18 && y + 1 > c[1] - (c[1] - eye) * Math.min(1, out / 6.0)) return true; } return false; }
    /** 是否离某块牌的正面不足 r 格。 */
    static boolean near(int x, int z, double r) { for (int[] c : FACE) { int dx = x - c[0], dz = z - c[2]; if (Math.hypot(dx, dz) < r && dx * c[3] + dz * c[4] > -2) return true; } return false; }

    // ---------- 地点名称 ----------
    /** 地点改用冬日名称；指南末页改为冬日活动。 */
    static void names(G g) {
        Set<String> gone = Set.of("节庆草坪", "野餐草坪", "薰衣草坡"); Meta.ALL.removeIf(q -> gone.contains(q.name()));
        Map<String, String> m = new LinkedHashMap<>(); m.put(Guidebook.PAGES[Guidebook.PAGES.length - 1].replace("\n", "\\n"), "冬日活动\\n\\n" + String.join("\\n", PLAY)); m.put("节庆草坪", "冬日市集"); m.put("野餐草坪", "溜冰场"); m.put("薰衣草坡", "雪球场"); m.put("划船赛道", "冰船赛道"); m.put("划船赛道", "冰船赛道"); m.put("沿浮标", "沿冰道"); for (var e : g.be.entrySet()) e.setValue(swap(e.getValue(), m)); g.ents.replaceAll(s -> swap(s, m));
        Meta.ALL.replaceAll(q -> new Meta.Spot(q.kind(), swap(q.name(), m), q.x(), q.y(), q.z(), q.yaw(), swap(q.note(), m)));
    }
    static String swap(String s, Map<String, String> m) { for (var e : m.entrySet()) s = s.replace(e.getKey(), e.getValue()); return s; }
}
