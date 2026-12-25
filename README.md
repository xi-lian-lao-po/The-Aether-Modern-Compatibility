# The Aether Modern Compatibility (Unofficial)

Unofficial Minecraft 26.1.2 NeoForge compatibility add-on for [The Aether](https://www.curseforge.com/minecraft/mc-mods/aether) by The Aether Team.

- **Environment:** Java 25, NeoForge `26.1.2.126`, Curios API `15.0.0+26.1.2`, optional JEI `29.53.0.115`.
- **Original Archive Required:** This repository bundles no original textures, models, audio, or JARs. Place the unmodified [The Aether 1.5.10 (1.21.1 NeoForge)](https://www.curseforge.com/minecraft/mc-mods/aether/files/7043502) (`aether-1.21.1-1.5.10-neoforge.jar`, SHA-256 `A999A9265EB550A46A0F8EEDFEE7C3C75371D7F6CF34B7C09FF800E48633E9F8`) alongside the built add-on JAR in `mods/` on both client and server.
- **Build:** Run `.\gradlew.bat compileJava bootstrapClasses processResources` to verify compilation and resources, or `.\gradlew.bat compatJar` to build the outer release JAR (`build/libs/aether_modern_compat-26.1.2-neoforge-*.jar`).

## License & Credits

- Source code is derived from [The Aether](https://github.com/The-Aether-Team/The-Aether) (`1.21.1-1.5.10-neoforge`), Nitrogen, and Cumulus by The Aether Team, and is licensed under **GNU Lesser General Public License v3.0 (LGPL-3.0-only)** — see [LICENSE](LICENSE), [COPYING.LESSER](COPYING.LESSER), [COPYING](COPYING), and [NOTICE.txt](NOTICE.txt).
- All original assets (textures, models, sounds, localization, and data) remain **All Rights Reserved** by The Aether Team and are read locally at runtime from the player's own copy of the official mod.

---

# 天境 I 高版本兼容附属（非官方）

面向 Minecraft 26.1.2 NeoForge 的 [The Aether（天境）](https://www.curseforge.com/minecraft/mc-mods/aether) 非官方兼容工程。

- **开发环境**：Java 25、NeoForge `26.1.2.126`、必选前置 Curios API `15.0.0+26.1.2`、可选联动 JEI `29.53.0.115`。
- **原包说明**：本仓库不包含任何原作贴图、模型、音频或原包 JAR。游玩时需自行从官方项目页下载未经修改的 [The Aether 1.5.10（1.21.1 NeoForge）](https://www.curseforge.com/minecraft/mc-mods/aether/files/7043502)（`aether-1.21.1-1.5.10-neoforge.jar`，SHA-256 `A999A9265EB550A46A0F8EEDFEE7C3C75371D7F6CF34B7C09FF800E48633E9F8`），并与本兼容附属外层成品 JAR 一同放入客户端与服务端的 `mods/` 目录。
- **构建命令**：在仓库根目录执行 `.\gradlew.bat compileJava bootstrapClasses processResources` 验证编译与资源；执行 `.\gradlew.bat compatJar` 生成可分发的外层产物。

## 许可与来源

- 本项目代码基于 The Aether Team 发布的 LGPL-3.0 开源代码（The Aether `1.21.1-1.5.10-neoforge`、Nitrogen 与 Cumulus）适配迁移至 Minecraft 26.1.2 NeoForge，并改用 Curios API 接入饰品系统；代码按 [GNU LGPL v3.0](LICENSE)（`LGPL-3.0-only`）发布，详见 [COPYING.LESSER](COPYING.LESSER)、[COPYING](COPYING) 与 [NOTICE.txt](NOTICE.txt)。
- 原作贴图、模型、音频等资产版权归 The Aether Team 保留所有权利（All Rights Reserved），本仓库不对其进行打包或二次分发。
