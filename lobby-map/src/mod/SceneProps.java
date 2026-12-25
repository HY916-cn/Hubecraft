package mod;

import lobby.*;

/**
 * 小景公用的精细件：车轮、单车、猫、海鸥、沙堡，全部由方块展示实体拼成。
 * (x,y,z) 为落脚处中心，side 向看者右手、up 向上、out 朝看者；yaw 为正面朝向，0 朝南、90 朝东、180 朝北、-90 朝西，可取任意角度。
 * 默认 64 格内可见，海上等需要远看的用 far 放宽。
 */
record SceneProps(G g, double x, double y, double z, double yaw, String more) {
    SceneProps(G g, double x, double y, double z, double yaw) { this(g, x, y, z, yaw, ""); }
    /** 可见距离为默认的 k 倍。 */
    SceneProps far(double k) { return new SceneProps(g, x, y, z, yaw, "view_range:" + k + "f,"); }
    /** 以本地坐标 (side,up,out) 为新的落脚处，朝向再转 deg 度。 */
    SceneProps shift(double side, double up, double out, double deg) { double a = Math.toRadians(yaw), c = Math.cos(a), s = Math.sin(a); return new SceneProps(g, x + side * c + out * s, y + up, z - side * s + out * c, yaw + deg, more); }
    SceneProps put(double side, double up, double out, double w, double h, double d, double roll, String block) {
        double a = Math.toRadians(yaw), c = Math.cos(a), s = Math.sin(a); Txt.block(g, "lobby_scene", x + side * c + out * s, y + up, z - side * s + out * c, w, h, d, yaw, roll, block, more); return this;
    }
    /** 同一落脚处、朝向再转 deg 度，用来拼出圆角。 */
    SceneProps turn(double deg) { return new SceneProps(g, x, y, z, yaw + deg, more); }
    /** 自 (s0,u0) 到 (s1,u1) 的一根细杆，粗 t。 */
    SceneProps bar(double s0, double u0, double s1, double u1, double out, double t, String block) { return put((s0 + s1) / 2, (u0 + u1) / 2, out, Math.hypot(s1 - s0, u1 - u0), t, t, Math.toDegrees(Math.atan2(u1 - u0, s1 - s0)), block); }
    /** 平放的圆盘（正八边形），中心在落脚处正上方 up，半径 r、厚 t：圆桌面、圆垫、底座都用它。 */
    SceneProps disc(double up, double r, double t, String block) { for (int i = 0; i < 4; i++) turn(i * 45).put(0, up, 0, r * 2 - i * .001, t - i * .002, r * .828, 0, block); return this; }
    /** 车轮：八段轮圈、四根辐条与轴心，中间透空。r 为外半径，t 为轮圈宽，d 为厚。 */
    SceneProps wheel(double side, double up, double out, double r, double t, double d, String rim, String spoke, String hub) {
        for (int i = 0; i < 8; i++) { double a = Math.PI / 4 * i; put(side + Math.cos(a) * (r - t / 2), up + Math.sin(a) * (r - t / 2), out, t, r * .829, d - (i % 2) * .002, i * 45, rim); }
        for (int i = 0; i < 4; i++) put(side, up, out, .02, 2 * (r - t), .02, i * 45 + 22.5, spoke); return put(side, up, out, r * .24, r * .24, d + .05, 45, hub);
    }
    /** 单车：长约 1.8 格，车头朝看者右手，乳白轮胎、棕皮坐垫；basket 为真时车头挂一只装着花的藤篮。 */
    SceneProps bike(String frame, boolean basket) {
        String tire = "calcite", steel = "light_gray_concrete", hide = "brown_terracotta"; double r = .35, u = .35; wheel(-.54, u, 0, r, .06, .07, tire, steel, steel).wheel(.54, u, 0, r, .06, .07, tire, steel, steel);
        bar(-.54, u, -.09, .32, 0, .045, frame).bar(-.54, u, -.21, .78, 0, .04, frame).bar(-.09, .32, -.245, .88, 0, .05, frame).bar(-.2, .74, .36, .8, 0, .05, frame).bar(-.09, .32, .39, .7, 0, .05, frame).bar(.54, u, .345, .98, 0, .05, frame);
        put(-.27, .92, 0, .27, .06, .13, 4, hide).put(-.36, .925, 0, .1, .07, .19, 0, hide).put(.33, 1.0, 0, .05, .05, .5, 0, steel).put(.28, 1.0, .235, .14, .055, .06, 0, hide).put(.28, 1.0, -.235, .14, .055, .06, 0, hide);
        put(-.09, .32, .06, .17, .17, .03, 0, steel).put(-.09, .32, .06, .17, .17, .031, 45, steel).bar(-.09, .32, .03, .2, .09, .03, steel).bar(-.09, .32, -.21, .44, -.09, .03, steel).put(.03, .2, .14, .12, .03, .1, 0, hide).put(-.21, .44, -.14, .12, .03, .1, 0, hide);
        if (basket) put(.6, .74, 0, .26, .03, .32, 0, "bamboo_mosaic").put(.6, .85, .15, .28, .2, .025, 0, "bamboo_mosaic").put(.6, .85, -.15, .28, .2, .025, 0, "bamboo_mosaic").put(.735, .85, 0, .025, .2, .32, 0, "bamboo_mosaic").put(.465, .85, 0, .025, .2, .32, 0, "bamboo_mosaic").put(.54, 1.08, .05, .55, .55, .55, 0, "pink_tulip").put(.66, 1.05, -.06, .5, .5, .5, 0, "oxeye_daisy"); return this;
    }
    /** 端坐的猫，高约 0.65 格，脸朝看者；coat 为毛色，dark 为背上、额头与尾巴的花纹，pale 为胸口、嘴与爪的颜色。 */
    SceneProps cat(String coat, String dark, String pale) {
        put(0, .1, -.07, .24, .2, .24, 0, coat).put(-.125, .085, -.04, .05, .13, .2, 0, coat).put(.125, .085, -.04, .05, .13, .2, 0, coat).put(0, .24, -.045, .21, .14, .2, 0, coat).put(0, .345, -.015, .18, .12, .165, 0, coat).put(0, .3, .07, .11, .17, .02, 0, pale);
        for (int i = 0; i < 3; i++) put(0, .16 + i * .09, -.146 + i * .024 - (i == 0 ? .046 : 0), .17 - i * .02, .035, .012, 0, dark);
        put(0, .475, .045, .25, .17, .19, 0, coat).put(0, .567, .035, .19, .022, .15, 0, coat); for (int i = -1; i <= 1; i++) put(i * .05, .574, .05, .025, .016, .125, 0, dark);
        for (int i = -1; i <= 1; i += 2) put(i * .083, .592, .03, .08, .05, .045, 0, coat).put(i * .09, .63, .03, .05, .04, .042, 0, coat).put(i * .085, .594, .054, .036, .036, .006, 0, "pink_terracotta").put(i * .064, .49, .141, .046, .046, .008, 0, "lime_terracotta").put(i * .064, .49, .145, .018, .046, .008, 0, "black_concrete").put(i * .05, .14, .07, .068, .26, .068, 0, coat).put(i * .05, .025, .09, .076, .05, .11, 0, pale).put(i * .105, .02, .06, .06, .04, .09, 0, pale);
        put(0, .43, .15, .12, .07, .04, 0, pale).put(0, .458, .173, .034, .02, .006, 0, "pink_terracotta");
        return put(.185, .03, -.02, .06, .06, .28, 0, coat).put(.17, .031, .14, .062, .062, .06, 0, dark).put(.13, .03, .175, .08, .058, .058, 0, dark).put(.075, .03, .175, .04, .06, .06, 0, pale);
    }
    /** 蜷着打盹的猫，约 0.5 格见方，头在看者左前方，尾巴绕到身前。 */
    SceneProps nap(String coat, String dark, String pale) {
        put(.02, .075, -.02, .42, .15, .27, 0, coat).put(.02, .08, -.02, .34, .14, .33, 0, coat).put(.03, .165, -.02, .33, .03, .21, 0, coat); for (int i = 0; i < 4; i++) put(-.05 + i * .08, .176, -.02, .032, .014, .17, 0, dark);
        put(-.12, .1, .13, .2, .15, .16, 0, coat).put(-.12, .182, .12, .15, .02, .12, 0, coat).put(-.12, .19, .12, .024, .012, .11, 0, dark);
        for (int i = -1; i <= 1; i += 2) put(-.12 + i * .066, .208, .11, .064, .04, .04, 0, coat).put(-.12 + i * .071, .238, .11, .04, .03, .038, 0, coat).put(-.12 + i * .066, .209, .131, .03, .03, .006, 0, "pink_terracotta").put(-.12 + i * .05, .115, .211, .05, .012, .006, 0, "black_concrete");
        return put(-.12, .065, .215, .1, .055, .025, 0, pale).put(-.12, .088, .229, .028, .017, .006, 0, "pink_terracotta").put(.1, .033, .16, .26, .066, .066, 0, coat).put(.24, .033, .09, .066, .065, .17, 0, coat).put(-.045, .033, .165, .05, .064, .066, 0, dark);
    }
    /** 坐着的布偶熊，高约 0.6 格，脸朝看者；fur 为毛色，pale 为肚皮、嘴与脚掌，bow 为领结。 */
    SceneProps teddy(String fur, String pale, String bow) {
        put(0, .15, -.02, .27, .26, .22, 0, fur).put(0, .15, -.02, .31, .19, .19, 0, fur).put(0, .15, .095, .18, .19, .02, 0, pale).put(0, .43, .02, .27, .22, .21, 0, fur).put(0, .43, .02, .31, .15, .18, 0, fur).put(0, .385, .14, .14, .1, .05, 0, pale).put(0, .42, .168, .05, .034, .012, 0, "brown_terracotta").put(0, .37, .167, .012, .05, .006, 0, "brown_terracotta");
        for (int i = -1; i <= 1; i += 2) put(i * .125, .555, .0, .11, .1, .07, 0, fur).put(i * .125, .552, .037, .06, .055, .006, 0, pale).put(i * .068, .465, .127, .036, .042, .01, 0, "black_concrete").put(i * .062, .477, .133, .012, .012, .006, 0, "white_concrete").put(i * .175, .19, .06, .09, .2, .1, i * 28, fur).put(i * .1, .06, .16, .115, .12, .24, 0, fur).put(i * .1, .065, .283, .08, .085, .008, 0, pale).put(i * .055, .305, .105, .085, .07, .03, i * 14, bow);
        return put(0, .305, .115, .035, .045, .035, 0, bow);
    }
    /** 纸风车：四片折起的叶片绕黄铜轴心，立面朝看者，半径 r；a、b 为叶片正反两色。 */
    SceneProps pinwheel(double side, double up, double out, double r, String a, String b) {
        for (int i = 0; i < 4; i++) { double q = Math.toRadians(i * 90 + 12), c = Math.cos(q), s = Math.sin(q); put(side + c * r * .52 - s * r * .15, up + s * r * .52 + c * r * .15, out, r * .92, r * .34, .025, i * 90 + 12, i % 2 == 0 ? a : b).put(side + c * r * .36 + s * r * .06, up + s * r * .36 - c * r * .06, out + .022, r * .6, r * .2, .02, i * 90 - 14, i % 2 == 0 ? b : a); }
        return put(side, up, out + .045, r * .2, r * .2, .03, 45, "waxed_copper_block");
    }
    /** 站着的海鸥，头朝看者右手。 */
    SceneProps gull() {
        return put(0, .25, 0, .42, .22, .22, 10, "white_concrete").put(.2, .36, 0, .13, .26, .13, -14, "white_concrete").put(.26, .5, 0, .19, .17, .17, 0, "white_concrete").put(.4, .475, 0, .13, .06, .06, 0, "orange_concrete").put(.29, .52, 0, .04, .04, .18, 0, "black_concrete").put(-.06, .3, 0, .36, .13, .26, 10, "light_gray_concrete").put(-.29, .24, 0, .2, .06, .15, 14, "light_gray_concrete").put(-.39, .22, 0, .08, .05, .13, 14, "black_concrete").put(.02, .07, .055, .035, .14, .035, 0, "orange_concrete").put(.02, .07, -.055, .035, .14, .035, 0, "orange_concrete").put(.05, .01, .055, .1, .02, .07, 0, "orange_concrete").put(.05, .01, -.055, .1, .02, .07, 0, "orange_concrete");
    }
    /** 沙堡：约 1.5 格见方，四角圆塔、带垛口的城墙、中央主楼与小红旗，护城河边插着贝壳。 */
    SceneProps castle() {
        String a = "sand", b = "smooth_sandstone"; disc(.02, .95, .04, a).disc(.055, .84, .06, a);
        for (int i = -1; i <= 1; i += 2) { put(0, .22, i * .46, .92, .26, .12, 0, a).put(i * .46, .22, 0, .12, .26, .92, 0, a); for (int k = -1; k <= 1; k++) { put(k * .22, .385, i * .46, .1, .08, .12, 0, a); if (k != 0) put(i * .46, .385, k * .22, .12, .08, .1, 0, a); } for (int k = -1; k <= 1; k += 2) put(i * .46, .3, k * .46, .27, .46, .27, 0, a).put(i * .46, .56, k * .46, .33, .08, .33, 0, b).put(i * .46, .65, k * .46, .2, .12, .2, 0, a).put(i * .46, .75, k * .46, .1, .1, .1, 0, a); }
        return put(0, .42, 0, .44, .66, .44, 0, a).put(0, .78, 0, .52, .08, .52, 0, b).put(0, .92, 0, .28, .22, .28, 0, a).put(0, 1.06, 0, .15, .1, .15, 0, a).put(0, .19, .525, .18, .2, .02, 0, "brown_terracotta").put(0, .5, .225, .09, .15, .02, 0, "brown_terracotta").put(0, 1.27, 0, .025, .36, .025, 0, "stripped_birch_wood").put(.1, 1.38, 0, .18, .12, .015, 0, "red_wool").put(-.3, .105, .72, .1, .05, .1, 20, "calcite").put(.34, .105, .7, .1, .05, .08, -15, "pink_terracotta");
    }
}
