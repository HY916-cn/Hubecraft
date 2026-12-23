package lobby;

import java.util.List;

/** 正式图纸入口。参数：地面高度表 原版登记点 冬日登记点 原版底图 冬日底图 剖面目录 网格 输出目录 [图号]。 */
final class Sheet extends SheetKit {
    public static void main(String[] a) throws Exception {
        java.io.PrintStream o = System.out; heights(a[0]); List<P> std = meta(a[1]), win = meta(a[2]); String w = a.length > 8 ? a[8] : "1234";
        if (w.contains("1")) SheetPlan.draw(a[3], std, a[7]); if (w.contains("2")) SheetLevel.draw(a[6], a[7]); if (w.contains("3")) { SheetCut.caves(SheetLevel.blocks(a[6])); SheetCut.draw(a[5], a[7]); } if (w.contains("4")) SheetWinter.draw(a[4], win, a[7]);
    }
}
