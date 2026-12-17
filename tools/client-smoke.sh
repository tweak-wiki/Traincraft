#!/usr/bin/env bash
# Client smoke test: boots the real Minecraft client headlessly (Docker +
# Xvfb + software GL), waits for resource reload/model bake, then fails if
# the log contains Traincraft model/texture errors. This catches the class
# of bugs the dedicated-server GameTests cannot see (client-only asset
# loading). The client idles at the title screen until timeout kills it;
# exit 124 from `timeout` is therefore the expected success path, gated on
# log milestones instead.
set -u
cd "$(dirname "$0")/.."

docker run --rm -e HOME=/root -v "$PWD:/work" -w /work eclipse-temurin:21-jdk bash -c "
  apt-get update -qq >/dev/null 2>&1
  DEBIAN_FRONTEND=noninteractive apt-get install -y -qq \
    xvfb libgl1-mesa-dri libglx-mesa0 libx11-6 libxcursor1 libxrandr2 \
    libxinerama1 libxi6 libxext6 libxxf86vm1 libxkbcommon0 libxrender1 \
    libxfixes3 fonts-dejavu-core >/dev/null 2>&1
  Xvfb :99 -screen 0 1280x720x24 >/tmp/xvfb.log 2>&1 &
  sleep 4
  export DISPLAY=:99 LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe
  timeout 420 ./gradlew runClient --no-daemon < /dev/null > /work/run/client-smoke.log 2>&1
  echo gradle-exit:\$?
" 2>&1 | tail -2

# Restore host ownership of container-written artifacts.
docker run --rm -v "$PWD:/work" eclipse-temurin:21-jdk \
  chown -R "$(id -u):$(id -g)" /work/build /work/run 2>/dev/null || true

LOG="run/logs/latest.log"
if [ ! -f "$LOG" ]; then
  echo "client-smoke: FAIL (no client log at $LOG)"
  exit 1
fi

# Milestones: client actually started and reloaded our resources.
for needle in "Setting user" "Reloading ResourceManager" "mod/traincraft" "TextureAtlas"; do
  if ! grep -q "$needle" "$LOG"; then
    echo "client-smoke: FAIL (missing milestone: $needle)"
    exit 1
  fi
done

# Failures: Traincraft client asset errors.
if grep -E "Missing textures in model traincraft|Failed to load model traincraft|Invalid path in pack: traincraft|Exception loading blockstate definition: 'traincraft" "$LOG"; then
  echo "client-smoke: FAIL (Traincraft client asset errors above)"
  exit 1
fi

echo "client-smoke: PASS (client reached title screen, no Traincraft asset errors)"
