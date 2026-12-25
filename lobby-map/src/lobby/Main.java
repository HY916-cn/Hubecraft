package lobby;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import java.nio.file.*;
import java.util.*;

public final class Main {
    static long t0 = System.currentTimeMillis();
    static void log(String s) { System.err.printf("[%6.1fs] %s%n", (System.currentTimeMillis() - t0) / 1000.0, s); }

    public static void main(String[] a) throws Exception {
        java.io.PrintStream err = System.err; SharedConstants.tryDetectVersion(); Bootstrap.bootStrap(); System.setErr(err); String walk = null, maps = null, save = null; boolean winter = false, keep = false, use = false; int[] stab = null; List<String> dbg = new ArrayList<>(); List<String> v = new ArrayList<>(); String mods = MODS; for (String q : a) if (q.startsWith("mods=")) mods = q.substring(5); else if (q.startsWith("walk")) walk = q; else if (q.startsWith("maps=")) maps = q.substring(5); else if (q.startsWith("save=")) save = q.substring(5); else if (q.equals("winter")) winter = true; else if (q.equals("keep")) keep = true; else if (q.equals("use")) use = true; else if (q.startsWith("stable")) stab = q.length() > 7 ? Arrays.stream(q.substring(7).split(",")).mapToInt(Integer::parseInt).toArray() : new int[]{G.X0, G.Z0, G.X1, G.Z1}; else if (q.startsWith("at=") || q.startsWith("hgt=")) dbg.add(q); else v.add(q); a = v.toArray(new String[0]);
        Path assets = Path.of(System.getProperty("assets")); Tint.load(assets); Tags.bind(assets); Models m = new Models(assets); G g = new G(); Terrain t = new Terrain(g); if (use) { Cache.load(g); log("cache"); } else { Board.reset();
        t.shape(); log("shape"); t.paint(); log("paint"); new Infra(g, t).build(); log("infra"); modules(g, t, mods, "build"); Infra.tidy(g); new Flora(g, t).build(); log("flora"); modules(g, t, mods, "after"); Infra.canopy(g, t); Board.trim(g); Infra.joint(g); Infra.ends(g); Infra.level(g, t); Kerb.run(g, t); Rail.open(g); finish(g, stab, keep || save != null || walk != null, null); log("finish"); if (keep) Cache.store(g); } if (winter) { modules(g, t, "Winter", "build"); mod.Model.winter(g); Board.trim(g); finish(g, stab, save != null || walk != null, "snow_block"); log("winter"); } Txt.lit(g); for (String q : dbg) debug(g, q); if (walk != null || save != null) Rail.export(g, save == null ? "" : save + ".rail.csv"); if (walk != null) { Walk.check(g, walk.length() > 5 ? walk.substring(5) : null); try { Class.forName("mod.Parkour", true, Thread.currentThread().getContextClassLoader()).getMethod("verify", G.class).invoke(null, g); } catch (ClassNotFoundException e) { } log("walk"); } if (walk != null || save != null) Board.check(g); Render r = new Render(g, m); log("light"); if (maps != null || save != null || a.length > 0) { MapArt.make(r, maps == null ? "" : maps); log("maps"); } if (save != null) { World.dump(g, save); log("save"); } 
        shots(r, a, 0); }

    /** 收尾：连接状态、支撑检查；完整生成时再垫平自然地形上走不出来的小坑。 */
    static void finish(G g, int[] stab, boolean full, String fill) { int[] all = {G.X0, G.Z0, G.X1, G.Z1}; Connect.run(g); Stable.run(g, stab == null ? all : stab, stab != null || full); if (!full) return; int n = Walk.fill(g, fill); System.err.println("  垫高小坑 " + n + " 格"); if (n > 0) Stable.run(g, all, false); }
    /** 调试：at=x,z 打印该列自上而下的方块；hgt=x0,z0,x1,z1,步长 打印地面高度网格。 */
    static void debug(G g, String q) {
        int[] v = Arrays.stream(q.substring(q.indexOf('=') + 1).split(",")).mapToInt(Integer::parseInt).toArray(); if (q.startsWith("at=")) { StringBuilder b = new StringBuilder("  (" + v[0] + "," + v[1] + ") h=" + g.h(v[0], v[1]) + " occ=" + g.occ(v[0], v[1])); int y = g.top(v[0], v[1]); for (int n = 0; n < (v.length > 2 ? v[2] : 14) && y >= G.Y0; y--, n++) if (!g.air(v[0], y, v[1])) b.append(" ").append(y).append(":").append(g.get(v[0], y, v[1]).toString().replace("Block{minecraft:", "").replace("}", "")); System.err.println(b); return; }
        StringBuilder b = new StringBuilder("  z\\x "); for (int x = v[0]; x <= v[2]; x += v[4]) b.append(String.format("%5d", x)); b.append("\n"); for (int z = v[1]; z <= v[3]; z += v[4]) { b.append(String.format("%5d ", z)); for (int x = v[0]; x <= v[2]; x += v[4]) { int o = g.occ(x, z); b.append(String.format("%4d%s", g.hi(x, z), (o & G.WATER) != 0 ? "~" : (o & G.ROAD) != 0 ? "=" : (o & G.RAIL) != 0 ? "#" : " ")); } b.append("\n"); } System.err.print(b);
    }

    /** 场景模块（src/mod）按顺序执行 build；植被完成后再执行 after。缺失的模块与方法跳过。 */
    static final String MODS = "Plaza,Hall,Axis,Town,Market,Upper,Seafront,Harbor,Hotel,Lighthouse,Stations,Undersea,Fresco,Balloon,Festival,Garden,West,Terraces,Falls,Games,Parkour,Isles,Guide,SceneShore,SceneTown,ScenePort,SceneWood,SceneBack,SceneCore,SceneSea,Grotto,Green,Model";
    static void modules(G g, Terrain t, String list, String step) throws Exception {
        for (String m : list.split(",")) { java.lang.reflect.Method f; try { f = Class.forName("mod." + m, true, Thread.currentThread().getContextClassLoader()).getMethod(step, G.class, Terrain.class); } catch (ClassNotFoundException | NoSuchMethodException e) { continue; } long s = System.currentTimeMillis(); f.invoke(null, g, t); log(" " + m + " " + (System.currentTimeMillis() - s) + "ms"); }
    }

    /** 视角描述：out:p:x,y,z,yaw,pitch,fov:WxH[:opts] 或 out:o:x,y,z,yaw,pitch,span:WxH[:opts] */
    static void shots(Render r, String[] a, int from) throws Exception {
        for (int i = from; i < a.length; i++) {
            String[] p = a[i].split(":"); double[] v = Arrays.stream(p[2].split(",")).mapToDouble(Double::parseDouble).toArray(); String[] wh = p[3].split("x"); int w = Integer.parseInt(wh[0]), h = Integer.parseInt(wh[1]);
            r.cx0 = G.X0; r.cy0 = G.Y0; r.cz0 = G.Z0; r.cx1 = G.X1 + 1; r.cy1 = G.Y1 + 1; r.cz1 = G.Z1 + 1; r.ss = 1; r.ao = 12; r.night = false; r.sunI = 1.42f; r.ambI = .50f; r.blockI = .8f; r.expo = .92f; r.haze = .00042; r.sun = Render.norm(-.55, .80, .52);
            for (int j = 4; j < p.length; j++) { String[] kv = p[j].split("="); switch (kv[0]) { case "ss" -> r.ss = Integer.parseInt(kv[1]); case "ao" -> r.ao = Integer.parseInt(kv[1]); case "dusk" -> r.dusk(); case "top" -> r.cy1 = Integer.parseInt(kv[1]); case "box" -> { double[] b = Arrays.stream(kv[1].split(",")).mapToDouble(Double::parseDouble).toArray(); r.cx0 = Math.max(G.X0, (int) b[0]); r.cy0 = (int) b[1]; r.cz0 = Math.max(G.Z0, (int) b[2]); r.cx1 = (int) b[3]; r.cy1 = (int) b[4]; r.cz1 = (int) b[5]; } case "sun" -> { double[] b = Arrays.stream(kv[1].split(",")).mapToDouble(Double::parseDouble).toArray(); r.sun(b[0], b[1]); } case "haze" -> r.haze = Double.parseDouble(kv[1]); case "expo" -> r.expo = Float.parseFloat(kv[1]); case "amb" -> r.ambI = Float.parseFloat(kv[1]); default -> throw new IllegalArgumentException(p[j]); } }
            Render.save(p[1].equals("o") ? r.ortho(v[0], v[1], v[2], v[3], v[4], v[5], w, h) : r.persp(v[0], v[1], v[2], v[3], v[4], v[5], w, h), p[0]); log("shot " + p[0]);
        }
    }
}
