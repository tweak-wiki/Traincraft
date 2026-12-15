# Parity Source (pinned)

Full parity target: the original Traincraft for Minecraft 1.7.10.

- **Repo:** `https://github.com/Traincraft/Traincraft`
- **Branch:** `1.7`
- **SHA:** `5ad5b986af9bfeb67bea92b0346ad2de16c3b2c1` (2020-07-23)
- **Mod version:** `4.4.1_022` (`build.properties`)
- **Scale:** 980 Java files, 34 `.ogg` sounds, ~275 item IDs, 28 block IDs,
  ~170 rolling-stock types, 22 GUIs, ~37 achievements, ~25 config keys

Notes:

- Upstream `master` is the incomplete 1.12.2 rewrite, NOT the parity target.
  Its unique additions are the separate `legacy-additions` endpoint.
- Both the 1.7 branch and the 1.12 rewrite report `modVersion=4.4.1_022`;
  version string alone does not identify the lineage — branch + SHA does.
- Local reference clone for diffing: `/tmp/tc1710` (not part of this repo;
  re-clone with `git clone -b 1.7 https://github.com/Traincraft/Traincraft.git`).
