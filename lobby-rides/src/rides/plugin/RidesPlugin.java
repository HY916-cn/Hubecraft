package rides.plugin;

import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.player.*;
import org.bukkit.plugin.java.JavaPlugin;
import rides.core.Route;
import rides.plugin.Carriage.Rider;
import java.io.IOException;
import java.util.*;

/** 大厅载具：摩天轮、环岛列车、热气球。 */
public final class RidesPlugin extends JavaPlugin implements Listener {
    private WorldStage stage; private Statics statics; private Park park;

    @Override public void onEnable() { saveDefaultConfig(); getServer().getPluginManager().registerEvents(this, this); open(); getServer().getScheduler().runTaskTimer(this, this::tick, 1, 1); }
    @Override public void onDisable() { shut(); }

    /** 读配置并开始运行，返回是否成功。 */
    private boolean open() {
        reloadConfig(); World w; Settings set;
        try { set = Settings.load(getConfig()); w = getServer().getWorld(set.world()); if (w == null) throw new IllegalArgumentException("config.yml：找不到世界 " + set.world()); }
        catch (IllegalArgumentException | ClassCastException e) { getLogger().severe(e.getMessage() + "。改好后执行 /rides reload"); return false; }
        try {
            statics = new Statics(getResource("statics.txt"), new WorldBlocks(w), w.getWorldPath().resolve("hubecraft-rides.txt")); int n = statics.resume(); if (n > 0) getLogger().info("补撤静态造型 " + n + " 格");
            stage = new WorldStage(this, w); park = new Park(stage, set, Route.load(getResource("route.csv")), statics.cleared());
        } catch (IOException e) { getLogger().severe("读取数据失败：" + e); return false; }
        if (!statics.cleared()) getLogger().info("摩天轮与热气球目前是地图里的静态造型，执行 /rides clear 撤下后开始运行");
        if (getServer().getServerResourcePack() == null) getLogger().info("server.properties 没有配置资源包，玩家需要自行安装才能看到载具模型");
        return true;
    }
    private void shut() { Park p = park; WorldStage s = stage; park = null; stage = null; if (p != null) p.close(); if (s != null) s.close(); }

    private void tick() {
        if (park == null) return;
        try { park.tick(); } catch (RuntimeException e) { getLogger().log(java.util.logging.Level.SEVERE, "载具已停止运行，乘客已送回地面。排除问题后执行 /rides reload", e); shut(); }
    }

    // ---------- 乘坐 ----------
    private Rider rider(Player p) { return park == null ? null : park.riders.get(p.getUniqueId()); }
    @EventHandler(priority = EventPriority.LOWEST) public void onSneak(PlayerToggleSneakEvent e) { Rider r = rider(e.getPlayer()); if (r == null || !e.isSneaking()) return; e.setCancelled(true); r.car.ride.sneak(r); }
    @EventHandler public void onTouch(PlayerInteractEntityEvent e) { if (park == null) return; Carriage c = park.touch.get(e.getRightClicked()); if (c == null) return; e.setCancelled(true); Player p = e.getPlayer(); if (park.ready(p)) park.board(p, c, c.pose.local(p.getX(), p.getY(), p.getZ())); }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void onDismount(EntityDismountEvent e) { if (e.getEntity() instanceof Player p && park != null) { Rider r = rider(p); if (r != null && r.chair.equals(e.getDismounted())) park.lost(p); } }
    @EventHandler(priority = EventPriority.LOWEST) public void onQuit(PlayerQuitEvent e) { Player p = e.getPlayer(); Rider r = rider(p); if (r != null) park.leave(r, r.car.ride.safe(p.getX(), p.getZ())); if (stage != null) stage.quit(p); }
    @EventHandler public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer(); if (park == null) return; stage.pack(p, p.getResourcePackStatus()); if (!stage.stranded(p)) return; stage.mark(p, false); stage.send(p, park.safe(p.getX(), p.getZ()));
    }
    @EventHandler public void onPack(PlayerResourcePackStatusEvent e) { var s = getServer().getServerResourcePack(); if (stage != null && s != null && s.getId().equals(e.getID())) stage.pack(e.getPlayer(), e.getStatus()); }

    // ---------- 管理命令 ----------
    @Override public boolean onCommand(CommandSender to, Command command, String label, String[] a) {
        switch (a.length == 1 ? a[0].toLowerCase(Locale.ROOT) : "") {
            case "status" -> { if (park == null) to.sendMessage("载具没有运行，原因见控制台"); else { park.rides.forEach(r -> to.sendMessage(r.status())); if (!statics.cleared()) to.sendMessage("摩天轮与热气球：仍是地图里的静态造型，执行 /rides clear 撤下后开始运行"); } }
            case "reload" -> { shut(); to.sendMessage(open() ? "已重新读取配置并重新开始运行" : "没有启动成功，原因见控制台"); }
            case "clear", "restore" -> {
                if (statics == null) { to.sendMessage("载具没有运行，原因见控制台"); return true; } shut();
                try { String s = a[0].equalsIgnoreCase("clear") ? statics.clear() : statics.restore(); to.sendMessage(s); getLogger().info(to.getName() + "：" + s); } catch (IOException e) { to.sendMessage("读写存档失败，没有完成：" + e.getMessage()); getLogger().log(java.util.logging.Level.SEVERE, "静态造型存档读写失败", e); } open();
            }
            default -> { return false; }
        }
        return true;
    }
    @Override public List<String> onTabComplete(CommandSender to, Command command, String label, String[] a) { return a.length == 1 ? java.util.stream.Stream.of("clear", "restore", "status", "reload").filter(s -> s.startsWith(a[0].toLowerCase(Locale.ROOT))).toList() : List.of(); }

    private record WorldBlocks(World world) implements Statics.Blocks {
        static final Map<String, BlockData> CACHE = new HashMap<>();
        @Override public String get(int x, int y, int z) { return world.getBlockAt(x, y, z).getBlockData().getAsString(); }
        /** 不触发方块更新，周围的栅栏、积雪保持原样。 */
        @Override public void set(int x, int y, int z, String s) { world.getBlockAt(x, y, z).setBlockData(CACHE.computeIfAbsent(s, org.bukkit.Bukkit::createBlockData), false); }
        @Override public void save() { world.save(true); }
    }
}
