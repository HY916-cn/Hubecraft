package mod;

/** 问讯台前讲台上的《岛屿指南》。 */
final class Guidebook {
    /** 首页为四个方向，末页为节庆活动。 */
    static final String[] PAGES = {
        "岛屿指南\n\n北　主楼、瀑布跑酷\n东　集市小镇、港湾\n南　沙滩、灯塔\n西　树篱迷宫、射箭场\n\n环岛列车共六站，坐一圈可看遍全岛。",
        "节庆活动\n\n在主楼东侧的节庆草坪。"};
    static String lectern() {
        StringBuilder b = new StringBuilder("{id:\"minecraft:lectern\",Page:0,Book:{id:\"minecraft:written_book\",count:1,components:{\"minecraft:written_book_content\":{title:\"岛屿指南\",author:\"游客中心\",pages:["); for (int i = 0; i < PAGES.length; i++) b.append(i > 0 ? "," : "").append("{raw:\"").append(PAGES[i].replace("\n", "\\n")).append("\"}"); return b.append("]}}}}").toString();
    }
}
