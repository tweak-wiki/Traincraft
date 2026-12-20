#!/usr/bin/env bash
# Client smoke test v2: boots the real Minecraft client headlessly (Docker +
# Xvfb + software GL), creates a world with runServer if needed, quick-plays
# into it, then drives the client with xdotool: gamemode/give/summon/setblock
# via chat, inventory open, optional creative-search click (CLICK_X/CLICK_Y/
# SEARCH_QUERY env), screenshots to run/shots/. Fails on Traincraft client
# asset errors or if the client never joins the world.
#
# Usage:
#   tools/client-smoke.sh                                  # world + inventory shots
#   CLICK_X=344 CLICK_Y=60 SEARCH_QUERY=steel tools/client-smoke.sh   # + search tab click
set -u
cd "$(dirname "$0")/.."

docker run --rm -i -e HOME=/root \
  -e CLICK_X="${CLICK_X:-}" -e CLICK_Y="${CLICK_Y:-}" -e SEARCH_QUERY="${SEARCH_QUERY:-steel}" -e SUMMON_ID="${SUMMON_ID:-}" \
  -v "$PWD:/work" -w /work eclipse-temurin:21-jdk bash -s <<'INNER_EOF'
set -u
apt-get update -qq >/dev/null 2>&1
DEBIAN_FRONTEND=noninteractive apt-get install -y -qq \
  xvfb libgl1-mesa-dri libglx-mesa0 libx11-6 libxcursor1 libxrandr2 \
  libxinerama1 libxi6 libxext6 libxxf86vm1 libxkbcommon0 libxrender1 \
  libxfixes3 fonts-dejavu-core xdotool imagemagick >/dev/null 2>&1

# --- Phase 1: create a world (once) ---------------------------------------
if [ ! -f /work/run/saves/smoke/level.dat ]; then
  mkdir -p /work/run
  printf 'eula=true\n' > /work/run/eula.txt
  cat > /work/run/server.properties <<'PROPS'
level-name=smoke
gamemode=creative
difficulty=peaceful
spawn-protection=0
online-mode=false
PROPS
  ( sleep 110; echo stop ) | timeout 300 ./gradlew runServer --no-daemon \
    > /work/run/server-smoke.log 2>&1
  mkdir -p /work/run/saves
  [ -d /work/run/smoke ] && mv /work/run/smoke /work/run/saves/smoke
  echo "server-create done: $(test -f /work/run/saves/smoke/level.dat && echo OK || echo MISSING)"
fi

# Best effort: enable cheats in level.dat so the SP client can /give etc.
patch_cheats(){
  local f=/work/run/saves/smoke/level.dat
  [ -f "$f" ] || return 0
  gzip -dc "$f" > /tmp/level.nbt 2>/dev/null || return 0
  perl -0777 -i -pe 's/(\x01\x00\x0dallowCommands)\x00/$1\x01/' /tmp/level.nbt
  gzip -c /tmp/level.nbt > "$f"
  echo "cheats patch applied (best effort)"
}
patch_cheats

# --- Phase 2: client with quick-play into the smoke world -----------------
printf 'guiScale:4\n' > /work/run/options.txt
cp build.gradle /tmp/build.gradle.bak
perl -0777 -i -pe 's/(type = "client")/$1\nprogramArguments = ["--width", "1280", "--height", "720", "--quickPlaySingleplayer", "smoke"]/' build.gradle
grep -A1 'type = "client"' build.gradle | head -3

Xvfb :99 -screen 0 1280x720x24 >/tmp/xvfb.log 2>&1 &
sleep 4
export DISPLAY=:99 LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe
mkdir -p /work/run/shots; rm -f /work/run/shots/*.png
timeout 700 ./gradlew runClient --no-daemon < /dev/null > /work/run/client-smoke.log 2>&1 &
GPID=$!

joined=0
for i in $(seq 1 90); do
  if grep -q "joined the game" /work/run/logs/latest.log 2>/dev/null; then joined=1; break; fi
  sleep 5
done
echo "client joined=$joined"

shot(){
  local f="/work/run/shots/$1.png" n=0 cols=0 wid=""
  wid=$(xdotool search --name "Minecraft" 2>/dev/null | head -1)
  [ -n "$wid" ] && xdotool windowactivate --sync "$wid" 2>/dev/null
  while [ $n -lt 8 ]; do
    import -window root "$f" 2>/dev/null
    cols=$(identify -format "%k" "$f" 2>/dev/null || echo 0)
    [ "$cols" -gt 50 ] 2>/dev/null && break
    xdotool mousemove --sync 640 360 2>/dev/null
    sleep 2; n=$((n+1))
  done
  echo "shot $1 colors=$cols"
}
chat(){ xdotool key t; sleep 1; xdotool type --delay 25 "$1"; sleep 1; xdotool key Return; sleep 3; }

if [ "$joined" = 1 ]; then
  sleep 5
  chat "/tp @s ~ ~ ~ 0 10"
  chat "/gamemode creative"
  chat "/time set day"
  chat "/weather clear"
  shot 01-world
  chat "/give @s traincraft:steel_ingot 1"
  shot 02-after-give
  chat "/setblock ~ ~ ~2 traincraft:distillery"
  chat "/summon traincraft:${SUMMON_ID:-locomotive_diesel_44ton} ~2 ~ ~3"
  sleep 3
  shot 03-loco-and-distillery
  chat "/fill ~-5 ~-1 ~-2 ~5 ~-1 ~7 minecraft:stone"
  chat "/setblock ~-3 ~ ~2 traincraft:tc_rail[type=small_straight,facing=2]"
  chat "/setblock ~-4 ~ ~6 traincraft:tc_rail[type=small_straight,facing=0]"
  chat "/setblock ~-3 ~ ~6 traincraft:tc_rail[type=small_straight,facing=1]"
  chat "/setblock ~-2 ~ ~6 traincraft:tc_rail[type=small_straight,facing=3]"
  chat "/setblock ~-4 ~ ~5 traincraft:tc_rail[type=medium_turn,facing=0]"
  chat "/setblock ~-4 ~ ~7 traincraft:tc_rail[type=slope_wood,facing=2]"
  chat "/setblock ~-2 ~ ~4 traincraft:rail_steel[shape=north_south,waterlogged=false]"
  chat "/setblock ~-2 ~ ~5 traincraft:rail_steel[shape=south_east,waterlogged=false]"
  chat "/summon minecraft:marker ~-9 ~ ~5"
  chat '/data modify block ~-4 ~ ~5 cx set from entity @e[type=minecraft:marker,limit=1,sort=nearest] Pos[0]'
  chat '/data modify block ~-4 ~ ~5 cz set from entity @e[type=minecraft:marker,limit=1,sort=nearest] Pos[2]'
  chat '/data merge block ~-4 ~ ~5 {tcType:"medium_turn",tcFacing:0,r:5.0}'
  chat '/data merge block ~-4 ~ ~7 {tcType:"slope_wood",tcFacing:2,slopeAngle:0.3}'
  chat "/setblock ~3 ~ ~5 traincraft:curved_rail[shape=north_south,waterlogged=false]"
  chat "/setblock ~2 ~ ~6 traincraft:curved_rail[shape=north_south,waterlogged=false]"
  chat "/setblock ~-1 ~ ~6 traincraft:curved_rail[shape=north_south,waterlogged=false]"
  chat '/summon minecraft:marker ~3 ~ ~5 {Tags:["tcp0"]}'
  chat '/summon minecraft:marker ~3 ~ ~8 {Tags:["tcp1"]}'
  chat '/summon minecraft:marker ~0 ~ ~8 {Tags:["tcp2"]}'
  chat '/summon minecraft:marker ~-2 ~ ~6 {Tags:["tcp3"]}'
  chat '/data modify block ~3 ~ ~5 curve.p0_x set from entity @e[type=minecraft:marker,tag=tcp0,limit=1] Pos[0]'
  chat '/data modify block ~3 ~ ~5 curve.p0_z set from entity @e[type=minecraft:marker,tag=tcp0,limit=1] Pos[2]'
  chat '/data modify block ~3 ~ ~5 curve.p1_x set from entity @e[type=minecraft:marker,tag=tcp1,limit=1] Pos[0]'
  chat '/data modify block ~3 ~ ~5 curve.p1_z set from entity @e[type=minecraft:marker,tag=tcp1,limit=1] Pos[2]'
  chat '/data modify block ~3 ~ ~5 curve.p2_x set from entity @e[type=minecraft:marker,tag=tcp2,limit=1] Pos[0]'
  chat '/data modify block ~3 ~ ~5 curve.p2_z set from entity @e[type=minecraft:marker,tag=tcp2,limit=1] Pos[2]'
  chat '/data modify block ~3 ~ ~5 curve.p3_x set from entity @e[type=minecraft:marker,tag=tcp3,limit=1] Pos[0]'
  chat '/data modify block ~3 ~ ~5 curve.p3_z set from entity @e[type=minecraft:marker,tag=tcp3,limit=1] Pos[2]'
  chat '/data modify block ~3 ~ ~5 curve.p0_y set from entity @e[type=minecraft:marker,tag=tcp0,limit=1] Pos[1]'
  chat '/data modify block ~3 ~ ~5 curve.p1_y set from entity @e[type=minecraft:marker,tag=tcp1,limit=1] Pos[1]'
  chat '/data modify block ~3 ~ ~5 curve.p2_y set from entity @e[type=minecraft:marker,tag=tcp2,limit=1] Pos[1]'
  chat '/data modify block ~3 ~ ~5 curve.p3_y set from entity @e[type=minecraft:marker,tag=tcp3,limit=1] Pos[1]'
  chat '/data merge block ~3 ~ ~5 {t_start:0.0,t_end:0.34}'
  chat '/data modify block ~2 ~ ~6 curve set from block ~3 ~ ~5 curve'
  chat '/data merge block ~2 ~ ~6 {t_start:0.34,t_end:0.67}'
  chat '/data modify block ~-1 ~ ~6 curve set from block ~3 ~ ~5 curve'
  chat '/data merge block ~-1 ~ ~6 {t_start:0.67,t_end:1.0}'
  chat "/kill @e[type=minecraft:marker]"
  sleep 2
  shot 03b-tcrail
  chat "/setblock ~-2 ~ ~2 traincraft:assembly_table_i"
  chat "/setblock ~-4 ~ ~2 traincraft:train_workbench"
  chat "/setblock ~4 ~ ~2 traincraft:open_hearth_furnace"
  chat "/tp @s ~ ~ ~1 0 45"; xdotool click 3; sleep 2; shot 06-gui-distillery; xdotool key Escape; sleep 1
  chat "/tp @s ~-2 ~ ~ 0 45"; xdotool click 3; sleep 2; shot 07-gui-assembly; xdotool key Escape; sleep 1
  chat "/tp @s ~-2 ~ ~ 0 45"; xdotool click 3; sleep 2; shot 08-gui-workbench; xdotool key Escape; sleep 1
  chat "/tp @s ~8 ~ ~ 0 45"; xdotool click 3; sleep 2; shot 09-gui-furnace; xdotool key Escape; sleep 1
  chat "/tp @s ~ ~ ~ 45 15"; xdotool click 3; sleep 2; xdotool key r; sleep 2; shot 10-gui-loco; xdotool key Escape; sleep 1; xdotool key shift; sleep 1
  chat "/tp @s ~ ~ ~ 0 10"
  xdotool key e; sleep 2
  shot 04-inventory
  if [ -n "${CLICK_X:-}" ]; then
    xdotool mousemove "$CLICK_X" "$CLICK_Y" click 1; sleep 2
    shot 05a-tab
    xdotool type --delay 40 "${SEARCH_QUERY:-steel}"; sleep 2
    shot 05-search
  fi
fi

# Stop client + gradle, restore build.gradle no matter what.
pkill -9 -f 'client.main.Main' 2>/dev/null; sleep 2
kill $GPID 2>/dev/null; sleep 3
pkill -9 -f 'GradleWrapperMain\|gradle-launcher' 2>/dev/null
cp /tmp/build.gradle.bak build.gradle
echo "inner done"
INNER_EOF

# Restore host ownership of container-written artifacts.
docker run --rm -v "$PWD:/work" eclipse-temurin:21-jdk \
  chown -R "$(id -u):$(id -g)" /work/build /work/run 2>/dev/null || true

LOG="run/logs/latest.log"
if [ ! -f "$LOG" ]; then
  echo "client-smoke: FAIL (no client log at $LOG)"
  exit 1
fi

# Milestones: client started, joined the world.
for needle in "Setting user" "Reloading ResourceManager" "mod/traincraft" "joined the game"; do
  if ! grep -q "$needle" "$LOG"; then
    echo "client-smoke: FAIL (missing milestone: $needle)"
    exit 1
  fi
done

# Failures: Traincraft client asset errors / recipe sync breaks.
if grep -E "Missing textures in model traincraft|Failed to load model traincraft|Invalid path in pack: traincraft|Exception loading blockstate definition: 'traincraft|Failed to encode packet|Unknown recipe category: traincraft" "$LOG"; then
  echo "client-smoke: FAIL (Traincraft errors above)"
  exit 1
fi

echo "client-smoke: PASS (joined world, no Traincraft errors)"
echo "screenshots:"; ls -1 run/shots/ 2>/dev/null
