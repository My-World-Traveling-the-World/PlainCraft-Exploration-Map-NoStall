<div align="center">

# PlainCraft Exploration Map No-Stall

**消除探索地图生成时在服务端主线程执行 16,384 次群系预渲染导致的瞬时卡顿**

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-5D8731?style=flat-square)
![Loader](https://img.shields.io/badge/Loader-Fabric-DBD0B4?style=flat-square)
![Java](https://img.shields.io/badge/Java-21+-ED8B00?style=flat-square)
![Type](https://img.shields.io/badge/Type-Mixin-4A6FA5?style=flat-square)
![License](https://img.shields.io/badge/License-未声明-7A7A7A?style=flat-square)
[![GitHub Stars](https://img.shields.io/github/stars/My-World-Traveling-the-World/PlainCraft-Exploration-Map-NoStall?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-Exploration-Map-NoStall/stargazers)
[![GitHub Issues](https://img.shields.io/github/issues/My-World-Traveling-the-World/PlainCraft-Exploration-Map-NoStall?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-Exploration-Map-NoStall/issues)

</div>

---

## 简介

`plaincraft_exploration_map_nostall`（`0.1.0-local`）是一个极简 Fabric 1.21.1 服务端/集成服务端性能补丁，用于解决村民交易、战利品箱或异步定位（如 Async Locator）生成探索地图时引发的数秒主线程卡死问题。

---

## 问题背景与工作原理

原版在生成探索地图（如林地府邸、海底神殿或模组结构探索图）时，会调用 `MapItem.renderBiomePreviewMap(ServerLevel, ItemStack)` 对 `128 × 128`（共 **16,384** 个采样点）执行同步群系查询以绘制初始水陆轮廓预览。即使使用了 Async Locator 将结构定位移至异步线程，其完成回调仍会在**服务端主线程**触发 `renderBiomePreviewMap`。在包含 Lithostitched / TerraBlender 等多层群系注入的大型整合包中，单张地图即可阻塞主线程数秒。

本补丁通过 [`MapItemMixin`](src/main/java/local/plaincraft/explorationmapnostall/mixin/MapItemMixin.java) 在 `MapItem.renderBiomePreviewMap` 方法入口（`@At("HEAD")`）直接取消执行：

- **跳过内容**：仅跳过创建地图瞬间的 `128 × 128` 群系预览渲染。
- **保留内容**：地图中心坐标、缩放比例、目标结构标记图标、自定义名称以及玩家手持地图探索时的正常地形绘制均保持原版一致。

```mermaid
flowchart LR
    A["生成探索地图 (交易 / 战利品 / Async Locator 回调)"] --> B["设置中心点、缩放与目标结构图标"]
    B --> C["调用 MapItem.renderBiomePreviewMap"]
    C --> D["MapItemMixin (@At HEAD) 直接取消"]
    D --> E["主线程零群系采样开销，探索时正常填充地形"]
```

---

## 运行环境与依赖

依据 [`src/main/resources/fabric.mod.json`](src/main/resources/fabric.mod.json)：

| 项目 | 要求 |
|---|---|
| **Minecraft** | `1.21.1` |
| **Fabric Loader** | `>=0.16.14` |
| **Java** | `>=21` |

> 本模组**不使用**配置文件或 JVM `-D` 系统属性。

---

## 构建

```powershell
.\gradlew.bat build
```

输出产物位于 `build/libs/`。

---

## 已知限制

1. **初始地图无预绘轮廓**：刚拿到探索地图时底图呈空白状态，仅显示目标结构图标与位置关系；玩家前往对应区域手持地图时会自动按实际地形绘制。
2. **强注入要求**：[`plaincraft-exploration-map-nostall.mixins.json`](src/main/resources/plaincraft-exploration-map-nostall.mixins.json) 设置 `defaultRequire: 1`，若其他模组通过极端方式替换 `MapItem.renderBiomePreviewMap` 签名可能导致启动冲突。

---

## 许可证

`未声明`（`src/main/resources/fabric.mod.json` 中未包含 `license` 字段，仓库内无 `LICENSE` 文件）。
---

## 🧩 云游四海生态

本项目属于 **[云游四海（PlainCraft）](https://github.com/My-World-Traveling-the-World)** Minecraft 1.21.1 Fabric 开源模组生态：

- 🌏 **[云游四海组织主页](https://github.com/My-World-Traveling-the-World)** — 全生态 44 个公开模组/组件索引与世界生成架构总览
- 🔌 **[PlainCraft-Worldgen-API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)** — 公共世界生成与负载协同前置契约（`roadweaver_api`）
- 🌊 **[Streams-Reflowing](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)** → 🏯 **[PlainCraft-Great-Wall](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)** → 🛤️ **[Roadweaver-Remastered](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)** — 主世界严格串行生成核心三部曲
