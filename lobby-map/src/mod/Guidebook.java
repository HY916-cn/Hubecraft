package mod;

/** 游客中心讲台上的《岛屿指南》。 */
final class Guidebook {
    static final String[] PAGES = {
        "欢迎来到度假岛！\n\n沿地面的彩色线条就能找到方向：\n\n橙 集市小镇\n青柠 河谷森林\n浅蓝 沙滩\n黄 山坡上街\n粉 后花园",
        "怎么走最省力\n\n环岛列车共六站：中央广场、港湾、山丘、后花园、林谷、沙滩。\n\n热气球从山丘顶出发，落在西侧海岬。",
        "可以玩什么\n\n瀑布跑酷\n树篱迷宫\n林间射箭\n划船竞速\n灯塔跳水\n沙滩排球\n全岛寻宝",
        "值得一看\n\n主楼铜鲸\n钟楼游戏厅\n玻璃温室\n栈桥摩天轮\n东坡梯田\n瀑布溶洞",
        "节庆活动\n\n主楼东侧的节庆草坪会随季节更换布置，记得常来看看。"};
    static String lectern() {
        StringBuilder b = new StringBuilder("{id:\"minecraft:lectern\",Page:0,Book:{id:\"minecraft:written_book\",count:1,components:{\"minecraft:written_book_content\":{title:\"岛屿指南\",author:\"游客中心\",pages:["); for (int i = 0; i < PAGES.length; i++) b.append(i > 0 ? "," : "").append("{raw:\"").append(PAGES[i].replace("\n", "\\n")).append("\"}"); return b.append("]}}}}").toString();
    }
}
