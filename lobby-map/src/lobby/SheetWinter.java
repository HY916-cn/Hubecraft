package lobby;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/** 图四：冬日活动图。 */
final class SheetWinter extends SheetKit {
    static final Object[][] AT = {{"圣诞树广场", 84.5, 84, -73.5, "40 格高的圣诞树立在节庆草坪中央，彩球、金球与彩灯环绕，树下摆着四件礼物。"}, {"冬日市集", 102.5, 84, -52.5, "六间木屋摊位环绕圣诞树：蛋糕、铜傀儡、蜡烛、提灯、羊毛与盆栽云杉，四个入口都正对圣诞树。"}, {"飞行雪橇", 116.5, 84, -57.5, "悬在头顶 25 格高处的静态造型：两对驯鹿拉着雪橇，车尾拖着雪云。"}, {"冰雪滑梯", 162.5, 110, -129.5, "热气球台旁出发，乘船沿冰道滑到圣诞树北侧；长约 117 格，落差 26 格。"}, {"冰船赛道", 142.5, 64, 146.5, "港湾码头出发，沿冰道绕赛道一圈，3 个计时点。"}, {"溜冰场", -33.5, 72, 97.5, "海阶花园西侧，25 × 14 格椭圆冰场，北端立着圣诞树。"}, {"雪球场", 71.5, 68, 95.5, "滨海大道北侧坡地，红蓝两座雪堡相对，木桶备有雪球。"}, {"冰雪城堡", -25.5, 63, 162.5, "沙滩外的冰面城堡，内有冰座可合影，左右各有一座雪屋造型。"}, {"主楼冬装", .5, 83, -60.5, "蓝鲸戴圣诞帽与围巾，环廊挂花环。"}, {"温泉泳池", -151.5, 70, 141.5, "酒店泳池保持不冻，可在雪中泡汤看海。"}, {"瀑布冰挂", -118.5, 80, -151.5, "冰柱沿水帘两侧与每道石台垂下，瀑布与河心水流照常流动。"}};
    static void draw(String base, List<P> pts, String out) throws Exception {
        BufferedImage o = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB); Graphics2D g = sheet(o, "04", "度假岛大厅 · 冬日活动图", "冬日主题版　｜　建筑、道路、车站与航线位置同图 01　｜　坐标为玩家站立处"); map(g, ImageIO.read(new File(base))); grid(g, new Color(40, 70, 110, 60)); g.setClip(MX, MY, M, M); roads(g, 7); rail(g); double[][] air = balloon(pts); balloon(g, air); Color c = new Color(196, 30, 58); List<double[]> at = new ArrayList<>(); List<String> no = new ArrayList<>(); List<Color> col = new ArrayList<>(); for (int i = 0; i < AT.length; i++) { at.add(new double[]{((Number) AT[i][1]).doubleValue(), ((Number) AT[i][3]).doubleValue()}); no.add("" + (i + 1)); col.add(c); }
        tags(g, air); badges(g, at, no, col, 34, new ArrayList<>()); star(g, px(.5), pz(4.5), 24); tag(g, "出生点", px(.5), pz(4.5) + 52, 28, RED, Color.WHITE, Color.WHITE); north(g, MX + 100, MY + 100); scale(g, MX + 60, MY + M - 60); g.setClip(null); g.setStroke(new BasicStroke(4)); g.setColor(INK); g.draw(new Rectangle2D.Double(MX, MY, M, M));
        panel(g, 1.5, (g0, w) -> { double y = head(g0, "冬日活动与景点", 0, 0, w, c) + 12; for (int i = 0; i < AT.length; i++) { badge(g0, "" + (i + 1), 28, y + 14, 26, c); text(g0, (String) AT[i][0], 76, y, 34, true, INK); right(g0, new P("", "", ((Number) AT[i][1]).doubleValue(), ((Number) AT[i][2]).doubleValue(), ((Number) AT[i][3]).doubleValue(), "").at(), w, y, 26, false, SUB); y = para(g0, (String) AT[i][4], 76, y + 46, w - 80, 27, INK) + 26; } y += 16;
        y = head(g0, "全岛冬装", 0, y, w, new Color(40, 100, 160)); for (String s : new String[]{"积雪随地形起伏铺设，屋顶、树冠与栏杆同步覆雪；道路留出可走的路面。", "樱花与部分阔叶树成为雾凇，绿篱换成常青针叶。", "河道与海岸结出岸冰，海面漂着雪块浮冰，外海立着冰山。", "六条主路搭有拐杖糖花门，行道树挂彩灯，街边摆着小圣诞树与雪人。", "存档已设为持续降雪，输入 /weather clear 可停雪。"}) y = para(g0, "·　" + s, 0, y, w, 27, INK) + 10; return y - 20; });
        g.dispose(); save(o, out + "/04-冬日活动图.jpg", .9f);
    }
}
