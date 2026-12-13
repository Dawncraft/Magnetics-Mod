# 磁学 Mod (Magnetics Mod)

一个为 Minecraft 添加磁学矿物、磁力装备、避雷针雷击合成与充电、磁力铁轨、磁力箱以及磁卡门禁系统的多平台模组。

自 **3.0.0** 起，项目采用 **Kotlin** 重构并基于 [Minecraft Multiplatform (MMP)](https://github.com/Dawncraft/minecraft-multiplatform) 单模块同时面向 **Fabric**、**NeoForge** 与 **Forge** 构建。

---

## 支持平台与环境

| 项目 | 版本 |
| :--- | :--- |
| **Mod 版本** | `3.0.0` |
| **Minecraft** | `26.4` |
| **Java** | `25` |
| **Fabric** | Fabric Loader `>= 0.20.0`（需安装 Fabric API；已内嵌 Fabric Language Kotlin 与 TeamReborn Energy） |
| **NeoForge** | `26.4.0.24-beta+`（已通过 JarJar 内嵌 `kotlin-stdlib`） |
| **Forge** | `26.4-67.0.4+`（已通过 JarJar 内嵌 `kotlin-stdlib`） |

---

## 主要内容

### 矿物与材料
- **磁石矿石 / 深层磁石矿石**：自然生成于主世界地下，挖掘获得**粗磁石**，可合成**粗磁石块**或熔炼为**磁石锭**，并可进一步制成**磁铁**与**磁石块**。
- 全面适配跨模组通用标签（`c:ores/magnet`、`c:raw_materials/magnet`、`c:ingots/magnet`、`c:storage_blocks/magnet`、`c:storage_blocks/raw_magnet`）。

### 工具、武器与装备
- **磁铁工具套装**：磁铁镐、磁铁斧、磁铁锹、磁铁锄。
- **磁铁剑 / 磁能脉冲剑**：普通磁铁剑经避雷针雷击充能后升级为**磁能脉冲剑**，近战命中目标时召唤落雷。
- **磁铁法杖 / 磁能法杖**：经避雷针雷击充能后升级为**磁能法杖**，右键可对视线内 12 格范围内的目标实体召唤落雷。
- **磁铁盔甲（套装效果）**：磁铁头盔、胸甲、护腿、靴子；集齐 4 件穿戴时扩大玩家的物品自动拾取范围。
- **磁珠与麻痹效果**：可手持投掷或通过发射器发射的**磁珠**；以及降低移动速度与攻击力、并有概率打断攻击的**麻痹**（`magnetics:paralysis`）状态效果。

### 方块与机械
- **避雷针（Lightning Arrester）**：纳入原版避雷针标签与雷击定位点，自动吸引周围雷击：
  - 槽位中放入符合雷击配方的物品时，雷击会直接将其转化（如铁锭转化为磁石锭，或将磁铁剑/磁铁法杖升级为磁能形态）；
  - 未命中配方时，将雷击转化为能量（默认每次 `50000`）优先为槽内物品充电，剩余能量推送至相邻储能方块。
- **磁力箱（Magnet Chest）**：支持单箱与双箱连接，持续将周围 4 格内的掉落物向箱体方向牵引。
- **磁力铁轨（Magnet Rail）**：显著提升在其上行驶矿车的加速度与最高速度。
- **磁卡、磁铁门与 POS 机**：
  - **磁卡**：可在 POS 机中写入卡号、持卡人与备注信息，并支持在工作台与空白磁卡合成复制。
  - **磁铁门**：潜行右键使用已写入信息的磁卡进行上锁/解锁；上锁后仅匹配卡号的磁卡可开关，且不受红石信号绕过。
  - **POS 机**：提供磁卡读写界面、刷卡记录，并支持与 CC: Tweaked 电脑联动。

---

## 模组联动

- **JEI**：内置 `magnetics:lightning_strike` 雷击合成类别，自动同步并展示全部雷击配方。
- **CC: Tweaked**（Fabric / NeoForge）：将 POS 机作为外设（外设类型 `pos_terminal`）连接至电脑后，在 POS 机界面选择绑定电脑，即可通过 Lua 调用以下方法：
  - `hasCard()`：检查槽位内是否插有磁卡。
  - `readCard(key)`：读取磁卡指定字段（如 `uuid`、`name`、`text` 或自定义键）。
  - `writeCard(key, value)`：向磁卡写入数据。
- **能量系统**：避雷针在 Fabric 端接入 **TeamReborn Energy**，在 NeoForge / Forge 端接入标准 **Energy** 能力接口。

---

## 自定义雷击配方（数据包）

避雷针的雷击转化配方完全由数据包驱动，配方类型为 `magnetics:lightning_strike`，整合包或附属模组可在 `data/<namespace>/recipe/*.json` 中自由增改：

```json
{
  "type": "magnetics:lightning_strike",
  "ingredient": "#c:ingots/iron",
  "result": {
    "id": "magnetics:magnet_ingot"
  }
}
```

---

## 配置文件

三端统一生成配置文件 `config/magnetics-common.toml`：

| 配置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `useSeparateCreativeTab` | `false` | 是否为磁学 Mod 启用独立的创造模式物品栏 |
| `lightningStrikeEnergy` | `50000` | 避雷针单次雷击产生的能量值（`>= 0`） |

---

## 开发与构建

### 目录结构

```text
src/
├── modMain/        # 三端共享代码、Mixin 与资源/数据包
├── fabricMain/     # Fabric 平台入口、兼容层与元数据
├── neoforgeMain/   # NeoForge 平台入口、兼容层与元数据
└── forgeMain/      # Forge 平台入口与元数据
gradle/
└── libs.versions.toml  # Gradle Version Catalog 版本统一管理
```

### 常用 Gradle 命令

在项目根目录执行（Windows 请使用 `.\gradlew.bat`）：

```bash
# 构建三端产物并运行侧隔离检查
./gradlew build check

# 生成 IntelliJ IDEA 运行配置
./gradlew mmpGenIdeaRuns

# 启动各平台开发环境客户端 / 专用服务端
./gradlew fabricRunClient    # / fabricRunServer
./gradlew neoforgeRunClient  # / neoforgeRunServer
./gradlew forgeRunClient     # / forgeRunServer
```

构建产物输出至 `build/libs/`：
- `magnetics-fabric-<version>.jar`
- `magnetics-neoforge-<version>.jar`
- `magnetics-forge-<version>.jar`

---

## 开源协议

- **模组主体代码**以及**数据包资源**（包括但不限于合成表、战利品表、标签、世界生成、进度等）以 **GNU General Public License v3.0 (GPL-3.0)** 协议开源，详见 [LICENSE](LICENSE)。
- **API 部分**（`io.github.dawncraft.magnetics.api`）以 **GNU Lesser General Public License v3.0 (LGPL-3.0)** 协议开源。
- **模型、贴图、音效等美术与音频资源**仅以 **CC 署名 (BY) - 非商业性使用 (NC) - 相同方式共享 (SA)** 协议供 Wiki 与教程编写者使用。
