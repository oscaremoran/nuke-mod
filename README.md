# Fission

A Mindustry v8 Java mod: a uranium enrichment chain and the four weapons it feeds.
Everything it kills leaves fallout behind.

Targets **Mindustry v8, build 159.7** (desktop).

## The chain

| | | Cost |
|---|---|---|
| **Uranium Extractor** (2x2) | thorium + sand + power → uranium | 250 copper |
| **Enrichment Centrifuge** (3x3) | uranium + graphite + cryofluid + power → fissile core | 400 copper, 80 uranium |
| **Uranium Ore** | map-editor only — Serpulo has no natural seams, so the extractor is the real source | — |

The extractor is copper-only on purpose: it is the block that *produces* uranium,
so it cannot cost uranium without being unbuildable on a fresh map. Everything
downstream is priced in copper / uranium / fissile cores.

Researched off the **Thorium Reactor** node.

## The weapons

All four share one detonation routine, so they differ only in yield.

| | Blast | Notes | Cost |
|---|---|---|---|
| **Fission Silo** (5x5 turret) | 34 tiles | 50 tile range, 24s reload, 4 cores/shot, 5 power, ground only | 900 copper, 250 uranium, 60 fissile |
| **Fissile shell** (Ripple ammo) | 15 tiles | Load fissile into any vanilla Ripple | — |
| **Nimbus** (bomber unit) | 17 tiles | Slow, armoured, one-way, helpless vs air | 180 copper, 60 uranium, 8 fissile |
| **Nimbus Factory** (3x3) | — | Builds Nimbus; needs power + cryofluid | 350 copper, 90 uranium, 20 fissile |
| **Detonator** (2x2 charge) | 22 tiles | **Settable fuse, 15s–5min.** Once armed the countdown cannot be cancelled; destroying an armed charge cooks it off | 150 copper, 40 uranium, 10 fissile |

Click a placed Detonator to set its fuse — drag the slider or use the 15s / 30s /
1m / 2m / 5m presets, then **ARM**. The fuse length is saved into schematics.

## Fallout

Detonations leave a contaminated zone ~1.5x the blast radius that decays over
45 seconds to 2.5 minutes depending on yield. Anything inside gets **Irradiated**:
damage over time, plus reduced max health, speed, reload and build speed.

Fallout is indiscriminate — it irradiates the team that fired it too. Blast damage
likewise ignores team, so a silo will flatten your own base if you aim it there.

Zones are session-only and deliberately not written into saves; reloading a save
clears any contamination that was active.

## Building

```sh
./build.sh            # compile to build/Fission.jar
./build.sh install    # and copy into the Mindustry mods folder
```

`build.sh` needs only a JDK 17+, `python3` with Pillow, and network access on the
first run (it fetches the Mindustry/Arc API jars into `.deps/`). Gradle is *not*
required — `build.gradle` is included only so the project opens in an IDE.

Sprites are generated procedurally by `tools/gen_sprites.py`; there are no binary
assets in the repo that can't be regenerated.

## Layout

```
src/fission/
  FissionMod.java          entry point
  FissionItems.java        uranium, fissile core
  FissionStatus.java       irradiated
  FissionBlocks.java       extractor, centrifuge, silo, factory, ore + Ripple ammo injection
  FissionUnits.java        nimbus
  FissionBullets.java      the four yields
  Nuke.java                the shared detonation
  NukeBulletType.java      artillery shell that detonates on landing
  ContactNukeBulletType.java  payload that detonates in place
  DetonatorBlock.java      emplaced charge + countdown
  Fallout.java             contamination zones
  FissionFx.java           fireball, shock ring, mushroom cloud
  FissionTech.java         tech tree wiring
```
