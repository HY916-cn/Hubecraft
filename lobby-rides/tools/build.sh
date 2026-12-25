#!/usr/bin/env bash
# 生成插件 jar 与资源包 zip，写到 output/。
# 用法：tools/build.sh <Paper 服务端目录>    用其中 libraries/ 里的 API 编译，只读取、不改动；该目录需已启动过一次 Paper 26.3
# 依赖：JDK 25。中间文件写在系统临时目录，由系统自行清理。
set -euo pipefail
[ $# -eq 1 ] && [ -d "$1/libraries/io/papermc/paper/paper-api" ] || { echo "用法：tools/build.sh <Paper 服务端目录>（目录里要有 libraries/）"; exit 1; }
P="$(cd "$(dirname "$0")/.." && pwd)"; T="$(mktemp -d)"; DATE=2026-12-24T00:00:00Z   # 时间戳固定，源码不变则产物逐字节一致
CP="$(find "$1/libraries" -name '*.jar' | sort | tr '\n' ':')"

# paper-api 的注解依赖不随服务端分发，缺少时 javac 无法读取接口，这里生成只供编译用的同名空注解
A="$T/ann/org/jetbrains/annotations"; mkdir -p "$A" "$T/anncls" "$T/cls" "$T/pack" "$T/jar"
for n in NotNull Nullable Unmodifiable UnmodifiableView Range Contract; do echo "package org.jetbrains.annotations; public @interface $n { String value() default \"\"; String mutates() default \"\"; boolean pure() default false; long from() default 0; long to() default 0; }" > "$A/$n.java"; done
echo 'package org.jetbrains.annotations; public @interface ApiStatus { @interface Experimental {} @interface Internal {} @interface NonExtendable {} @interface Obsolete { String since() default ""; } @interface OverrideOnly {} @interface ScheduledForRemoval { String inVersion() default ""; } }' > "$A/ApiStatus.java"
javac -d "$T/anncls" "$A"/*.java

echo "[1/3] 编译"
javac -Xlint:unchecked,deprecation,rawtypes -encoding UTF-8 --release 25 -d "$T/cls" -cp "$CP$T/anncls" "$P"/src/rides/*/*.java
echo "[2/3] 生成资源包与行驶线"
(cd "$T" && java -Djava.awt.headless=true -cp "$T/cls:$P/src:$CP" rides.pack.PackBuilder "$P/../lobby-map/docs/环岛轨道中心线.csv" "$T/pack" "$T/jar/route.csv")
echo "[3/3] 打包"
cp "$P"/src/resources/* "$T/jar/"; mkdir -p "$T/jar/rides" "$P/output"; cp -R "$T/cls/rides/core" "$T/cls/rides/plugin" "$T/jar/rides/"
pack() { (cd "$1" && find . -type f | sed 's|^\./||' | LC_ALL=C sort > "$T/list" && jar --create --file "$2" --date="$DATE" "${@:3}" "@$T/list"); }
rm -f "$P/output/HubecraftRides.jar" "$P/output/HubecraftRides-pack.zip"
pack "$T/jar" "$P/output/HubecraftRides.jar"; pack "$T/pack" "$P/output/HubecraftRides-pack.zip" --no-manifest
echo "插件    output/HubecraftRides.jar"
echo "资源包  output/HubecraftRides-pack.zip"
echo "资源包 SHA-1  $(shasum -a 1 "$P/output/HubecraftRides-pack.zip" | cut -d' ' -f1)"
