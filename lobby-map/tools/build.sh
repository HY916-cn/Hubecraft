#!/usr/bin/env bash
# 重新生成原版与冬日版共四份存档，并逐一用 26.3 官方服务端代码核对。
# 用法：tools/build.sh <输出目录> [图纸]    加上“图纸”时同时重绘四张平面图
# 依赖：JDK 25；启动器已下载的 26.3 客户端（不在默认位置时用 MC_DIR 指定游戏目录）
# 中间文件写在系统临时目录，由系统自行清理。
set -euo pipefail
[ $# -ge 1 ] || { echo "用法：tools/build.sh <输出目录> [图纸]"; exit 1; }
P="$(cd "$(dirname "$0")/.." && pwd)"; V=26.3
case "$(uname)" in Darwin) D="$HOME/Library/Application Support/minecraft" ;; *) D="$HOME/.minecraft" ;; esac
MC="${MC_DIR:-$D}"; JAR="$MC/versions/$V/$V.jar"
[ -f "$JAR" ] || { echo "未找到 $JAR"; echo "请先在启动器中启动一次 $V，或用 MC_DIR 指定游戏目录。"; exit 1; }
[ ! -e "$1" ] || { echo "$1 已存在，请指定一个新的目录。"; exit 1; }
mkdir -p "$1"; O="$(cd "$1" && pwd)"; T="$(mktemp -d)"; echo "中间文件与日志：$T"

CP="$JAR"
while IFS= read -r j; do if [ -f "$MC/libraries/$j" ]; then CP="$CP:$MC/libraries/$j"; fi; done \
  < <(grep -o '"path": *"[^"]*\.jar"' "$MC/versions/$V/$V.json" | sed 's/.*"path": *"//; s/"$//' | sort -u)

echo "[1/4] 编译并读取客户端资源"
mkdir -p "$T/cls" "$T/res"
javac -nowarn -encoding UTF-8 -d "$T/cls" -cp "$CP" "$P"/src/lobby/*.java "$P"/src/mod/*.java 2> "$T/javac.log" || { cat "$T/javac.log"; exit 1; }
(cd "$T/res" && jar xf "$JAR" assets data)

run() { # 日志名 内存 主类 参数…
  local log="$T/$1.log"; (cd "$T" && exec java "-Xmx$2" -Djava.awt.headless=true -Dassets="$T/res" -Dlog4j2.level=ERROR -cp "$T/cls:$CP" "lobby.$3" "${@:4}") > "$log" 2>&1 || { echo "失败：$1，详见 $log"; tail -15 "$log"; return 1; }
}
both() { # 等待两个后台任务，任一失败即退出
  wait "$1" || exit 1; wait "$2" || exit 1
}

echo "[2/4] 生成两版地图"
A=(); B=()
if [ "${2:-}" = 图纸 ]; then
  A=(hgt=-320,-292,319,347,1 "$T/b1.png:o:0,250,28,180,90,640:3328x3328:haze=0" "$T/sa.png:o:0,113,28,90,0,640:4500x1070:haze=0:box=-384,32,-384,1,208,384" "$T/sb.png:o:0,113,4,180,0,640:4500x1070:haze=0:box=-384,32,-384,384,208,5" "$T/sc.png:o:0,113,-74,180,0,640:4500x1070:haze=0:box=-384,32,-384,384,208,-73")
  B=("$T/b2.png:o:0,250,28,180,90,640:3328x3328:haze=0")
fi
run std 6g Main walk save="$T/std.bin" ${A[@]+"${A[@]}"} & a=$!
run win 6g Main winter walk save="$T/win.bin" ${B[@]+"${B[@]}"} & b=$!
both $a $b

save() { # 网格 目录 文件夹 显示名 server|single [snow]：写出后复制一份，用官方代码加载核对
  mkdir -p "$O/$2" "$T/check/$2"
  run "write-$1-$5" 3g World write "$T/$1.bin" "$O/$2" "$3" "$4" "$5" "$P/tools/icon/$1.png" 2000 ${6:+"$6"} || return 1
  cp -R "$O/$2/$3" "$T/check/$2/$3"; run "check-$1-$5" 3g World check "$T/$1.bin" "$T/check/$2" "$3" || return 1
  echo "  $2/$3 已写出，核对无异常"
}
echo "[3/4] 写出并核对四份存档"
save std 原版/服务器版 world 度假岛大厅 server & a=$!
save std 原版/单人版 resort-lobby 度假岛大厅 single & b=$!
both $a $b
save win 冬日版/服务器版 world "度假岛大厅 冬日版" server snow & a=$!
save win 冬日版/单人版 resort-lobby-winter "度假岛大厅 冬日版" single snow & b=$!
both $a $b

if [ "${2:-}" = 图纸 ]; then
  echo "[4/4] 绘制图纸"; mkdir -p "$O/图纸"
  run sheet 5g Sheet "$T/std.log" "$T/std.bin.meta.tsv" "$T/win.bin.meta.tsv" "$T/b1.png" "$T/b2.png" "$T" "$T/std.bin" "$O/图纸"
else
  echo "[4/4] 未要求重绘图纸"
fi
echo "完成：$O"
