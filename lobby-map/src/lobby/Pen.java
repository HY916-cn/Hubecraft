package lobby;

import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 局部坐标画笔。约定：建筑正面朝 +Z（南），z=0 为正立面，z<0 向内，z>0 向街道；x 自左向右（面向建筑看）。
 * turn(1) 使正面朝西，turn(2) 朝北，turn(3) 朝东；镜像在旋转之前沿 x 轴进行。
 */
public final class Pen {
    public final G g; public final int ox, oy, oz, r; public final boolean m;
    static final Rotation[] ROT = {Rotation.NONE, Rotation.CLOCKWISE_90, Rotation.CLOCKWISE_180, Rotation.COUNTERCLOCKWISE_90};

    public Pen(G g, int ox, int oy, int oz, int r, boolean m) { this.g = g; this.ox = ox; this.oy = oy; this.oz = oz; this.r = r & 3; this.m = m; }
    public Pen(G g, int x, int y, int z) { this(g, x, y, z, 0, false); }
    /** facing: south/west/north/east，建筑正面朝向。 */
    public static Pen site(G g, int x, int y, int z, String facing) { return new Pen(g, x, y, z, rot(facing), false); }
    public static int rot(String f) { return switch (f) { case "south", "s" -> 0; case "west", "w" -> 1; case "north", "n" -> 2; case "east", "e" -> 3; default -> throw new IllegalArgumentException(f); }; }

    public int wx(int x, int z) { if (m) x = -x; return ox + switch (r) { case 0 -> x; case 1 -> -z; case 2 -> -x; default -> z; }; }
    public int wz(int x, int z) { if (m) x = -x; return oz + switch (r) { case 0 -> z; case 1 -> x; case 2 -> -z; default -> -x; }; }
    public int wy(int y) { return oy + y; }

    public Pen at(int x, int y, int z) { return new Pen(g, wx(x, z), oy + y, wz(x, z), r, m); }
    public Pen turn(int q) { return new Pen(g, ox, oy, oz, m ? r - q : r + q, m); }
    public Pen flip() { return new Pen(g, ox, oy, oz, r, !m); }

    public BlockState xf(BlockState s) {
        if (m) s = s.mirror(Mirror.FRONT_BACK);
        return r == 0 ? s : s.rotate(ROT[r]);
    }
    /** 局部方向名转世界方向名。 */
    public String dir(String d) {
        int i = switch (d) { case "south" -> 0; case "west" -> 1; case "north" -> 2; case "east" -> 3; default -> -1; };
        if (i < 0) return d;
        if (m && (i & 1) == 1) i ^= 2;
        return new String[]{"south", "west", "north", "east"}[(i + r) & 3];
    }

    public Pen set(int x, int y, int z, BlockState s) { g.set(wx(x, z), oy + y, wz(x, z), xf(s)); return this; }
    public Pen set(int x, int y, int z, String s) {
        if (s.indexOf('|') >= 0) { int a = wx(x, z), c = wz(x, z); g.set(a, oy + y, c, xf(Mix.of(s).at(a, oy + y, c))); return this; }
        return set(x, y, z, G.b(s));
    }
    public Pen setIfAir(int x, int y, int z, String s) { if (air(x, y, z)) set(x, y, z, s); return this; }
    public BlockState get(int x, int y, int z) { return g.get(wx(x, z), oy + y, wz(x, z)); }
    public boolean air(int x, int y, int z) { return g.air(wx(x, z), oy + y, wz(x, z)); }
    public Pen nbt(int x, int y, int z, String snbt) { g.nbt(wx(x, z), oy + y, wz(x, z), snbt); return this; }
    public Pen mark(int x, int z, int bit) { g.mark(wx(x, z), wz(x, z), bit); return this; }
    public Pen markRect(int x1, int z1, int x2, int z2, int bit) { for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) mark(x, z, bit); return this; }

    public Pen fill(int x1, int y1, int z1, int x2, int y2, int z2, String s) {
        int ax = Math.min(x1, x2), bx = Math.max(x1, x2), ay = Math.min(y1, y2), by = Math.max(y1, y2), az = Math.min(z1, z2), bz = Math.max(z1, z2);
        if (s.indexOf('|') < 0) { BlockState st = xf(G.b(s)); for (int y = ay; y <= by; y++) for (int z = az; z <= bz; z++) for (int x = ax; x <= bx; x++) g.set(wx(x, z), oy + y, wz(x, z), st); }
        else for (int y = ay; y <= by; y++) for (int z = az; z <= bz; z++) for (int x = ax; x <= bx; x++) set(x, y, z, s);
        return this;
    }
    public Pen clear(int x1, int y1, int z1, int x2, int y2, int z2) { return fill(x1, y1, z1, x2, y2, z2, "air"); }
    /** 四面墙（不含内部）。 */
    public Pen walls(int x1, int y1, int z1, int x2, int y2, int z2, String s) {
        fill(x1, y1, z1, x2, y2, z1, s); fill(x1, y1, z2, x2, y2, z2, s); fill(x1, y1, z1, x1, y2, z2, s); fill(x2, y1, z1, x2, y2, z2, s); return this;
    }
    /** 一圈（单层）。 */
    public Pen ring(int x1, int y, int z1, int x2, int z2, String s) { return walls(x1, y, z1, x2, y, z2, s); }
    /** 一圈楼梯檐口；half=top 为倒置，out=true 时高面朝内（向外挑出的线脚）。 */
    public Pen stairRing(int x1, int y, int z1, int x2, int z2, String mat, String half) {
        int ax = Math.min(x1, x2), bx = Math.max(x1, x2), az = Math.min(z1, z2), bz = Math.max(z1, z2);
        for (int x = ax; x <= bx; x++) { set(x, y, bz, mat + "_stairs[facing=north,half=" + half + "]"); set(x, y, az, mat + "_stairs[facing=south,half=" + half + "]"); }
        for (int z = az; z <= bz; z++) { if (z > az && z < bz) { set(ax, y, z, mat + "_stairs[facing=east,half=" + half + "]"); set(bx, y, z, mat + "_stairs[facing=west,half=" + half + "]"); } }
        set(ax, y, bz, mat + "_stairs[facing=north,half=" + half + ",shape=outer_right]"); set(bx, y, bz, mat + "_stairs[facing=north,half=" + half + ",shape=outer_left]");
        set(ax, y, az, mat + "_stairs[facing=south,half=" + half + ",shape=outer_left]"); set(bx, y, az, mat + "_stairs[facing=south,half=" + half + ",shape=outer_right]");
        return this;
    }

    public Pen disc(double cx, int y, double cz, double rad, String s) { return cyl(cx, y, y, cz, rad, s); }
    public Pen cyl(double cx, int y1, int y2, double cz, double rad, String s) {
        for (int x = (int) Math.floor(cx - rad); x <= Math.ceil(cx + rad); x++) for (int z = (int) Math.floor(cz - rad); z <= Math.ceil(cz + rad); z++)
            if ((x - cx) * (x - cx) + (z - cz) * (z - cz) <= rad * rad + .01) for (int y = y1; y <= y2; y++) set(x, y, z, s);
        return this;
    }
    /** 圆环 r1<=d<=r2。 */
    public Pen tube(double cx, int y1, int y2, double cz, double r1, double r2, String s) {
        for (int x = (int) Math.floor(cx - r2); x <= Math.ceil(cx + r2); x++) for (int z = (int) Math.floor(cz - r2); z <= Math.ceil(cz + r2); z++) {
            double d = (x - cx) * (x - cx) + (z - cz) * (z - cz);
            if (d <= r2 * r2 + .01 && d >= r1 * r1 - .01) for (int y = y1; y <= y2; y++) set(x, y, z, s);
        }
        return this;
    }
    public Pen ball(double cx, double cy, double cz, double rx, double ry, double rz, String s, boolean onlyAir) {
        for (int x = (int) Math.floor(cx - rx); x <= Math.ceil(cx + rx); x++) for (int y = (int) Math.floor(cy - ry); y <= Math.ceil(cy + ry); y++) for (int z = (int) Math.floor(cz - rz); z <= Math.ceil(cz + rz); z++) {
            double a = (x - cx) / rx, b = (y - cy) / ry, c = (z - cz) / rz;
            if (a * a + b * b + c * c <= 1 && (!onlyAir || air(x, y, z))) set(x, y, z, s);
        }
        return this;
    }

    // ---------- 常用构件 ----------
    public Pen stair(int x, int y, int z, String mat, String facing, boolean top) { return set(x, y, z, mat + "_stairs[facing=" + facing + (top ? ",half=top]" : "]")); }
    public Pen slab(int x, int y, int z, String mat, boolean top) { return set(x, y, z, mat + "_slab[type=" + (top ? "top" : "bottom") + "]"); }
    /** 开启的活板门贴在 facing 反向一侧的方块上（即从该面向外凸出）。 */
    public Pen flap(int x, int y, int z, String wood, String facing) { return set(x, y, z, wood + "_trapdoor[facing=" + facing + ",open=true]"); }
    public Pen door(int x, int y, int z, String wood, String facing, boolean right) {
        String h = right ? "right" : "left";
        set(x, y, z, wood + "_door[facing=" + facing + ",half=lower,hinge=" + h + "]"); return set(x, y + 1, z, wood + "_door[facing=" + facing + ",half=upper,hinge=" + h + "]");
    }
    public Pen lantern(int x, int y, int z, int chain) { for (int i = 0; i < chain; i++) set(x, y - i, z, "iron_chain"); return set(x, y - chain, z, "lantern[hanging=true]"); }
}
