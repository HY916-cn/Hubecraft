#!/usr/bin/env bash
# 离线核对：不启动服务端，用两版地图的方块网格和 26.3 官方代码检查插件与资源包。
# 用法：tools/check.sh <Paper 服务端目录> <地图中间文件目录>
#   地图中间文件目录是 lobby-map/tools/build.sh 第一行输出的目录，里面有 std.bin、win.bin 与 cls/。先运行 tools/build.sh 生成产物。
# 依赖：JDK 25；启动器已下载的 26.3 客户端（不在默认位置时用 MC_DIR 指定游戏目录）
set -euo pipefail
[ $# -eq 2 ] && [ -d "$1/libraries" ] && [ -f "$2/std.bin" ] && [ -f "$2/win.bin" ] || { echo "用法：tools/check.sh <Paper 服务端目录> <地图中间文件目录>"; exit 1; }
P="$(cd "$(dirname "$0")/.." && pwd)"; M="$(cd "$2" && pwd)"; V=26.3; T="$(mktemp -d)"; echo "中间文件与日志：$T"
case "$(uname)" in Darwin) D="$HOME/Library/Application Support/minecraft" ;; *) D="$HOME/.minecraft" ;; esac
MC="${MC_DIR:-$D}"; [ -f "$MC/versions/$V/$V.jar" ] || { echo "未找到 26.3 客户端，请用 MC_DIR 指定游戏目录。"; exit 1; }
[ -f "$P/output/HubecraftRides.jar" ] && [ -f "$P/output/HubecraftRides-pack.zip" ] || { echo "请先运行 tools/build.sh"; exit 1; }

CP="$M/cls:$MC/versions/$V/$V.jar"
while IFS= read -r j; do if [ -f "$MC/libraries/$j" ]; then CP="$CP:$MC/libraries/$j"; fi; done \
  < <(grep -o '"path": *"[^"]*\.jar"' "$MC/versions/$V/$V.json" | sed 's/.*"path": *"//; s/"$//' | sort -u)
CP="$P/output/HubecraftRides.jar:$CP:$(find "$1/libraries" -name '*.jar' | sort | tr '\n' ':')"
mkdir -p "$T/cls" "$T/pack"; (cd "$T/pack" && jar xf "$P/output/HubecraftRides-pack.zip"); unzip -p "$P/output/HubecraftRides.jar" route.csv > "$T/route.csv"
javac -nowarn -encoding UTF-8 -d "$T/cls" -cp "$CP" "$P"/src/check/*/*.java "$P"/src/check/*/*/*.java 2> "$T/javac.log" || { cat "$T/javac.log"; exit 1; }

R="$P/src/resources"; PIDS=()
run() { # 日志名 主类 参数…
  (cd "$T" && exec java --sun-misc-unsafe-memory-access=allow -Xmx3g -Djava.awt.headless=true -Dpack="$T/pack" -Dlog4j2.level=ERROR -cp "$T/cls:$CP" "$2" "${@:3}") > "$T/$1.log" 2>&1 & PIDS+=($!)
}
run pack lobby.PackCheck "$P/output/HubecraftRides-pack.zip"
run statics lobby.StaticsTool "$M/std.bin" "$M/win.bin" "$R/statics.txt"
for k in std win; do
  if [ $k = std ]; then n=原版; else n=冬日版; fi
  run "space-$k" rides.plugin.RideCheck $n "$M/$k.bin" "$R/statics.txt" "$R/config.yml" "$T/route.csv"
  run "ride-$k" rides.plugin.RideSim $n "$M/$k.bin" "$R/statics.txt" "$R/config.yml" "$T/route.csv"
done
F=0; for p in "${PIDS[@]}"; do wait "$p" || F=1; done
for l in pack statics space-std ride-std space-win ride-win; do cat "$T/$l.log"; echo; done
if [ $F = 0 ]; then echo "全部核对通过"; else echo "有核对项不通过"; exit 1; fi
