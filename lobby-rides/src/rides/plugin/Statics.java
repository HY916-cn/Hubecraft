package rides.plugin;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * 地图里的静态摩天轮与两只静态气球。撤下前把每格的实际方块存进世界目录，恢复时照原样放回；
 * 存档文件在，就表示静态造型已撤下。
 */
final class Statics {
    /** 世界里的方块，用方块状态的完整文本表示。 */
    interface Blocks { String get(int x, int y, int z); void set(int x, int y, int z, String state); void save(); }
    /** 清单里的一格：原版与冬日版各是什么方块，撤下后换成什么。 */
    record Cell(int x, int y, int z, String std, String win, String after) {}

    private final Blocks blocks; private final Path file; final List<Cell> cells = new ArrayList<>();

    Statics(InputStream list, Blocks blocks, Path file) throws IOException {
        this.blocks = blocks; this.file = file; Map<String, String> pal = new HashMap<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(list, StandardCharsets.UTF_8))) {
            for (String s; (s = r.readLine()) != null; ) { String[] p = s.split(" "); if (p[0].equals("=")) pal.put(p[1], p[2]); else if (!p[0].equals("#")) cells.add(new Cell(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]), pal.get(p[4]), pal.get(p[5]), pal.get(p[6]))); }
        }
    }

    boolean cleared() { return Files.exists(file); }

    /** 撤下静态造型，返回结果说明。 */
    String clear() throws IOException {
        if (cleared()) return "静态造型已经撤下";
        int std = 0, win = 0; StringBuilder b = new StringBuilder();
        for (Cell c : cells) { String s = blocks.get(c.x, c.y, c.z); if (s.equals(c.std)) std++; if (s.equals(c.win)) win++; b.append(c.x).append(' ').append(c.y).append(' ').append(c.z).append(' ').append(s).append('\n'); }
        int hit = Math.max(std, win), odd = cells.size() - hit; if (odd > cells.size() / 20) return "这个世界与度假岛大厅地图不符（" + cells.size() + " 格里有 " + odd + " 格对不上），没有改动任何方块";
        Path t = file.resolveSibling(file.getFileName() + ".tmp"); Files.writeString(t, b, StandardCharsets.UTF_8); Files.move(t, file, StandardCopyOption.REPLACE_EXISTING);
        for (Cell c : cells) blocks.set(c.x, c.y, c.z, c.after); blocks.save();
        return "已撤下静态摩天轮与两只静态气球，共 " + cells.size() + " 格（" + (std >= win ? "原版" : "冬日版") + "）" + (odd > 0 ? "，其中 " + odd + " 格与地图原样不同，恢复时照现状放回" : "");
    }

    /** 按存档放回静态造型。 */
    String restore() throws IOException {
        if (!cleared()) return "静态造型还在原处"; List<String> l = Files.readAllLines(file, StandardCharsets.UTF_8); int bad = 0;
        for (String s : l) { String[] p = s.split(" "); blocks.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), p[3]); }
        for (String s : l) { String[] p = s.split(" "); if (!blocks.get(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])).equals(p[3])) bad++; }
        blocks.save(); if (bad > 0) return "有 " + bad + " 格没能放回，存档仍保留，请再执行一次"; Files.delete(file); return "已恢复静态造型，共 " + l.size() + " 格，与撤下前一致";
    }

    /** 启动时核对：标记为已撤下而方块还在（例如撤下后服务器没来得及存盘），就再撤一次。返回补撤的格数。 */
    int resume() { int n = 0; if (cleared()) for (Cell c : cells) if (!blocks.get(c.x, c.y, c.z).equals(c.after)) { blocks.set(c.x, c.y, c.z, c.after); n++; } return n; }
}
