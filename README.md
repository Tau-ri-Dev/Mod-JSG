# **Just Stargate Mod**
***
Just Stargate Mod (JSG) is a Stargate-based Minecraft mod. It aims to closely resemble the franchise and be the most immersive Stargate mod out there.

[![Minecraft Versions](https://cf.way2muchnoise.eu/versions/For%20MC_537047_all.svg)](https://www.curseforge.com/minecraft/mc-mods/jsg/files)      [![Discord invite](https://img.shields.io/discord/881802052488011837?style=flat-square&label=%20&logo=discord&color=2D2D2D)](https://discord.justsgmod.eu) [![YouTube](https://img.shields.io/badge/youtube-red?logo=youtube)](https://www.youtube.com/channel/UChxSgOztJWUVqmw7TcZ-uMg) [![GitHub](https://img.shields.io/badge/-GitHub-2d2d2d?style=flat-square&logo=GitHub&logoColor=white)](https://github.com/MineDragonCZ/JSGMod) [![Website](https://img.shields.io/badge/-Website-2d2d2d?style=flat-square&logo=Pinboard&logoColor=00A95C)](https://justsgmod.eu/) [![Crowdin](https://badges.crowdin.net/just-stargate-mod/localized.svg)](https://crowdin.com/project/just-stargate-mod)
***
## **What is JSG?**
JSG is a mod originated on famous TV series called Stargate.
This mod adds devices like Stargates or Transport rings into the game.
You also will find big variety of materials for creating deviced mentioned before.
For example: Trinium, Titanium, Naquadah and more.
This mod also adds three Iris variants, so you can protect your base from unwanted guests.
***
## **How JSG works?**
JSG allows you to teleport anywhere in the world, even in other dimensions!
Transport rings work on short distance, like an elevator.
Tutorial can be found [here](https://www.youtube.com/watch?v=Adrj8sjAyC8).
If you prefer reading, you can try our [wiki](https://wiki.justsgmod.eu) (in 6 languages)
***
[![Trailer](https://img.youtube.com/vi/Ydd8Y2ynO3U/0.jpg)](https://www.youtube.com/watch?v=Ydd8Y2ynO3U)
***
## **Contribution**
### **Minecraft versions**
All versions are built from one branch. Every version is one Gradle module in `versions`, all of them are configured by `versions/build.gradle`:

| Folder | Content |
|---|---|
| `src/main` | The base, shared by all versions |
| `src/26.2` | Code and resources of one version |
| `src/26.1.2-26.2` | Code and resources of a range of versions (inclusive) |
| `src/26.2+` | Code and resources of that version and all newer ones |
| `src/generated/<version>` | Datagen output (not in git) |
| `versions/<version>/gradle.properties` | Versions of NeoForge and dependencies |

A class can't be in the base and in a version folder at the same time. Small differences belong to classes in `dev.tauri.jsg.mapping`, so the base can use them without knowing the version.

- Build everything: `gradlew build`, jars are in `build/.jsg_builds`
- One version: `gradlew :26.2:build`, `gradlew :26.2:runClient`, `gradlew :26.2:runData`
- Datagen for all versions: `gradlew runData`
- Switch the version in IntelliJ: run the Gradle task `versions/switchTo<version>` (changes `active_version` in `gradle.properties`) and reload the Gradle project

### Adding a new version
1. Copy `versions/<newest>` to `versions/<new>` and change versions in its `gradle.properties`
2. Run `gradlew :<new>:compileJava`. For every class that doesn't compile, rename the range it is in (for example move it from `src/26.3+` to `src/26.3`) and create the new variant in `src/<new>+`

The version of JSG Core is `core_version` in `gradle.properties`, every module uses the Core for its own Minecraft version. Development builds take it from the local Maven repository, builds with `-Pbuilding_release=true` from JitPack
***
Disclaimer: Base of this repo is from another mod (The Aunis Mod). Author of that mod knows about this repo. (more in License)

> Created and coded by Tau'ri Dev<br>
> Models by **Harald de Luca**, **EmrysHimnda** and few old from Aunis<br>
> Checkout our official website: [JustSGMod.eu](https://justsgmod.eu)<br>
> Docs: https://docs.tauridev.eu/jsg/
