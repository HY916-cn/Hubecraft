# 技术架构

版本信息核实于 2026-12-22，来源为 Mojang 版本清单、PaperMC API、Modrinth API、PyPI 和 MCDR 插件目录。

## 1. 总览

```text
玩家 ─→ play / backup 节点 ─→ Velocity（登录、皮肤、白名单、跨服）
                                ├─ 小游戏服  Paper      （大厅 + 小游戏）
                                ├─ 半生电服  Fabric + Carpet
                                ├─ 镜像服    Fabric + Carpet（与主服同模组、同配置）
                                ├─ 虚空服    Fabric + Carpet
                                └─ 建筑服    Fabric + WorldEdit / Axiom

网站后端 ⇄ 各服 MCDR 中的 hubecraft_agent 插件
网站后端 ⇄ Koishi（QQ 群）
```

## 2. 版本与服务端

26.3 于 2026-09-15 发布，当前最新正式版是 26.4.1（2026-12-17）。本季**锁定 26.3**：下表所列关键组件均已有 26.3 版本。世界升级后无法降级，赛季中途升级必须先在镜像服完整演练。

| 服务器 | 选型 | 理由 |
| --- | --- | --- |
| 半生电、镜像、虚空 | Fabric + Carpet | Paper 默认修补 TNT 复制、破基岩等机制，恢复选项属于官方不提供支持的设置 |
| 建筑 | Fabric | 与主服共用投影工具链 |
| 小游戏 | Paper | 小游戏插件主要面向 Bukkit 生态 |
| 代理 | Velocity | 支持 Fabric 与 Paper 混合后端 |

26.3 至少需要 Java 25。

### 组件清单

| 组件 | 用途 | 26.3 状态 |
| --- | --- | --- |
| Paper | 小游戏服 | 构建 277，STABLE |
| Velocity | 代理 | 最新 4.4.1；3.x 系列最新 3.5.1 |
| Fabric Loader / Fabric API | 模组加载 | 0.20.1 / 0.170.0+26.3 |
| Carpet | 假人与规则 | 26.3 |
| Carpet TIS Addition | 生电规则与测量 | v1.85.2 |
| Carpet AMS Addition、Carpet Org Addition | 可选规则扩展 | 有 26.3 版本，按需启用 |
| Carpet Extra | 可选 | 目前只到 26.2，不纳入依赖 |
| FabricProxy-Lite | Velocity 转发 | v2.12.0 |
| Lithium、FerriteCore、Krypton | 性能优化 | 有 26.3 正式版 |
| C2ME、VMP | 性能优化 | 仅 alpha，且可能影响机制，不进首发 |
| Syncmatica、Servux | 投影共享与客户端数据 | 有 26.3 版本 |
| Ledger | 方块日志与区域回滚 | 1.3.25 |
| LuckPerms | 权限 | Fabric、Paper、Velocity 均有 26.3 版本 |
| spark | 性能分析 | 有 26.3 版本 |
| Chunky、BlueMap | 预生成、网页地图 | 有 26.3 版本 |
| VeloAuth | 混合登录 | 1.6.4，标注支持 26.3 |
| SkinsRestorer | 皮肤 | 15.12.7，支持 Velocity 与 Paper |
| ViaVersion | 允许更新的客户端进入 | 有支持 26.3 和 26.4.1 的版本 |

优化类模组即使声称保持原版行为，也要用主服的代表性机器在镜像服做回归，再进入正式环境。

## 3. 登录与身份

### 3.1 混合登录

建议在 Velocity 层使用 VeloAuth 的“Mixed strict”模式：

- 正版玩家自动登录，使用 Mojang UUID。
- 离线玩家注册密码，使用由名称推导的离线 UUID。
- 正版名称保留给正版所有者，离线玩家不能占用。

登录在代理层完成，玩家切换子服时无需再次输入密码。

**待验证**：VeloAuth 页面写明的 Velocity 范围是 3.4.0+ 和 3.5.x，未提到 4.x。原型阶段先测试 Velocity 3.5.1 + VeloAuth 对 26.3 客户端的支持，再测试 4.4.1。两者都不可用时，改在后端使用 EasyAuth，它已有 26.3 版本。

### 3.2 身份规则

- 网站内部使用独立的 `player_id`，关联 QQ、当前名称、UUID 和账户类型。白名单与封禁按 UUID 生效，名称只用于显示和查询。
- 离线玩家改名会改变 UUID，背包、领地、统计都要迁移，因此只能走网站申请，由管理员执行。
- 离线转正版同样改变 UUID，复用同一套迁移流程。
- 后端服务器只监听内网或本机地址，并启用 Velocity modern forwarding 密钥。后端以离线模式运行，一旦暴露到公网，任何人都能冒充玩家。

### 3.3 离线皮肤

客户端只显示由 Mojang 签名的皮肤数据，不能直接使用网站上的 PNG 链接。流程如下：

```text
网站上传 PNG → 校验尺寸与格式 → 签名服务生成 texture + signature
            → 存库 → SkinsRestorer 在 Velocity 应用 → 随转发数据进入各后端
```

- 支持上传 PNG、按正版 ID 复制、从 LittleSkin 等皮肤站导入。
- 签名依赖 MineSkin 一类外部服务，需要排队、限速和失败重试。已签名结果长期缓存。
- **待验证**：在 Fabric 后端更换皮肤后能否即时刷新。首版以“重新进入服务器后生效”为验收标准。

## 4. MCDReforged

**已定**：半生电服使用 MCDR 作为框架。

建议五个后端和 Velocity 各运行一个 MCDR 实例，共用一套自研插件。MCDR 当前版本 2.16.3，需要 Python 3.9 以上；Fabric 使用 `vanilla_handler`，Velocity 使用 `velocity_handler`。

| 功能 | 方案 | 状态 |
| --- | --- | --- |
| 备份与回档 | PrimeBackup 1.15.0 | 去重存储，2026-11-29 更新 |
| 镜像同步 | `mirror_up` 0.6.5 或 `mirror_mcsmcdr` 1.8.0 | 均在 2026-11 更新，二选一实测 |
| 单区域从主服拉取 | `region_file_updater_multi` 1.0.4 | 2026-10-29 更新 |
| 坐标点与玩家位置 | `where2go` 1.1.0 | 2026-12-21 更新 |
| 崩溃通知 | `crash_push` 0.1.1 | 2026-11-24 更新 |
| 假人管理、网站对接、跨服聊天 | 自研 `hubecraft_agent` | 见第 5 节 |

MCDR 插件目录不标注 Minecraft 版本兼容性，以上插件都要在 26.3 上实测。

注意事项：

- MCDR 通过解析控制台输出识别玩家，权限按名称判断。修改聊天日志格式的模组可能使命令失效，引入前需要测试。
- MCDR 权限等级由网站统一下发，不在各服手工维护。
- `/player` 原始命令只给管理员，普通玩家通过 `!!bot` 操作，保证额度和归属检查不被绕过。

## 5. 网站与游戏对接

各服的 `hubecraft_agent` 主动连接网站后端，游戏服无需开放额外端口。

```text
网站或游戏内命令 → 后端校验权限与额度 → 写入任务 → agent 执行 → 回报结果
```

- **后端是唯一数据源**：游戏内 `!!bot` 和网站按钮走同一接口，额度不会算两份。
- 任务带唯一编号，断线重发时不重复执行。
- agent 只接受预定义的操作类型，不接受任意控制台命令。网站即使被攻破，也不能直接取得控制台。
- 每个服务器使用独立密钥，可单独吊销。
- 网站离线时，已在线的假人继续运行，新的请求返回明确提示。

## 6. 存档、备份与镜像

| 对象 | 频率 | 保留（建议） |
| --- | --- | --- |
| 半生电服存档 | 每 30 分钟增量，有人在线时执行 | 近 24 小时全部，近 14 天每天一份，近 12 周每周一份 |
| 网站与登录数据库 | 每天一次，发布前额外一次 | 30 天 |
| 建筑服、虚空服 | 每天一次 | 14 天 |
| 异地副本 | 每天一次，存到另一台设备或对象存储 | 30 天 |

备份不能只放在同一台机器。每月做一次恢复演练，以能启动并进入世界为准。

镜像同步规则：

- 每天凌晨自动同步，工程师可在网站申请临时同步。
- 同步前提示镜像在线玩家，并保留上一版镜像存档。
- 只复制世界数据，不覆盖镜像服自己的权限、端口和密钥。
- 镜像服的任何数据都不能写回主服。

## 7. 硬件分配

**已定**：i9-14900K，128 GB 内存。

| 进程 | 堆内存（建议初始值） | 运行方式 |
| --- | --- | --- |
| Velocity | 1 GB | 常驻 |
| 半生电服 | 16 GB | 常驻，优先使用性能核 |
| 小游戏服 | 8 GB | 常驻 |
| 镜像服 | 12 GB | 按需启动，无人 30 分钟后关闭 |
| 建筑服 | 6 GB | 常驻或按需 |
| 虚空服 | 4 GB | 按需 |
| 网站、数据库、Koishi、地图 | 约 8 GB | 常驻 |

合计约 55 GB，其余留给系统文件缓存和压力波动。这台机器的内存足够，真正的瓶颈是主服单线程性能，因此镜像同步、地图渲染和备份压缩应限制在能效核上。

**上线前必须处理**：第 13、14 代酷睿存在 Vmin Shift 不稳定问题。Intel 建议安装最新 BIOS 并使用 Intel Default Settings，其中 0x12F 微码专门针对连续多天运行的轻线程负载，正是游戏服务器的场景。更新后做至少 24 小时稳定性测试。如果这颗 CPU 曾长期在旧微码下运行，还要留意已有损伤。

## 参考来源

- [Mojang 版本清单](https://launchermeta.mojang.com/mc/game/version_manifest_v2.json)、[Java Edition 26.3](https://minecraft.wiki/w/Java_Edition_26.3)
- [Paper 26.3 公告](https://papermc.io/news/26-3)、[Paper 修补的原版机制](https://docs.papermc.io/paper/misc/paper-bug-fixes/)
- [VeloAuth](https://modrinth.com/mod/veloauth)、[SkinsRestorer](https://modrinth.com/plugin/skinsrestorer)
- [MCDR 文档](https://docs.mcdreforged.com/zh-cn/latest/)、[PrimeBackup](https://github.com/TISUnion/PrimeBackup)
- [Intel 0x12F 微码说明](https://community.intel.com/t5/Mobile-and-Desktop-Processors/Intel-Core-13th-and-14th-Gen-Vmin-Shift-Instabilty-Update-New/m-p/1686948)
