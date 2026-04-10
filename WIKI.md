# SpiritCraft Wiki

> 自定义种地与炼丹系统 — Paper 1.21.1 插件

---

## 目录

- [一、插件概述](#一插件概述)
- [二、安装与依赖](#二安装与依赖)
- [三、指令与权限](#三指令与权限)
- [四、土壤系统](#四土壤系统)
- [五、农作物系统](#五农作物系统)
- [六、肥料系统](#六肥料系统)
- [七、工具系统](#七工具系统)
- [八、种地成长系统](#八种地成长系统)
- [九、炼丹系统](#九炼丹系统)
- [十、GUI 界面](#十gui-界面)
- [十一、仓库与自动拾取](#十一仓库与自动拾取)
- [十二、配置文件一览](#十二配置文件一览)
- [十三、物品库管理](#十三物品库管理)
- [十四、公式汇总](#十四公式汇总)
- [十五、开发者接口](#十五开发者接口)

---

## 一、插件概述

### 1.1 项目定位

SpiritCraft 是一个基于 Paper 1.21.1 的综合玩法系统插件，核心方向：

- **自定义农作物种植** — 4 种生长类型，多阶段成熟
- **自定义土壤、肥料、工具** — 品质体系，数值加成联动
- **种地经验与境界成长** — 修仙风格的等级/境界/突破
- **炼丹玩法** — 丹方、丹炉、丹火、材料 → 成丹率/品质计算
- **GUI 交互与图鉴管理** — 总菜单、个人信息、图鉴、仓库
- **内置物品库** — 管理员快速检索、给予所有自定义物品

### 1.2 设计理念

结合以下三大元素：

| 元素 | 灵感来源 |
|------|---------|
| 种植循环 | 星露谷物语 |
| 种地拓展 | Minecraft 原版农业 |
| 数值成长 | 修仙题材的境界与生产系统 |

### 1.3 运行环境

| 项目 | 要求 |
|------|------|
| 服务端 | Paper 1.21.1 |
| Java | JDK 21 |
| 构建工具 | Maven |

### 1.4 兼容性

| 插件 | 版本 | 用途 |
|------|------|------|
| MythicMobs (MM) | 5.11.0 | MM 物品创建（软依赖） |
| NeigeItems (NI) | 1.21.128 | NI 物品创建（软依赖） |
| AttributePlus (AP) | 3.3.3.3 | 属性附加接口预留（软依赖） |

文本显示统一支持 **MiniMessage** 格式。

---

## 二、安装与依赖

### 2.1 安装步骤

1. 将 `SpiritCraft-1.0.0.jar` 放入服务器 `plugins/` 目录
2. 启动服务器，插件自动生成配置文件
3. 按需修改配置文件后执行 `/sc reload`

### 2.2 生成的文件结构

```
plugins/SpiritCraft/
├── config.yml          # 主配置
├── soils.yml           # 土壤定义
├── fertilizers.yml     # 肥料定义
├── tools.yml           # 工具定义
├── farming.yml         # 种地/炼丹成长配置
├── alchemy.yml         # 丹炉/丹火/丹方
├── gui.yml             # GUI 布局配置
├── messages.yml        # 消息文本 (MiniMessage)
├── crops/              # 作物定义（每种一个yml）
│   ├── spirit_grass.yml
│   └── spirit_cane.yml
├── playerdata/         # 玩家数据（自动生成）
│   └── <uuid>.yml
└── soildata/           # 土壤状态（自动生成）
    └── <world>.yml
```

---

## 三、指令与权限

### 3.1 指令列表

| 指令 | 别名 | 说明 | 权限 |
|------|------|------|------|
| `/spiritcraft` | `/sc`, `/spirit` | 打开主菜单 | `spiritcraft.command` |
| `/sc menu` | | 打开主菜单 | `spiritcraft.command` |
| `/sc info` | | 打开个人信息面板 | `spiritcraft.command` |
| `/sc compendium` | `/sc guide` | 打开图鉴菜单 | `spiritcraft.command` |
| `/sc storage` | | 打开仓库菜单 | `spiritcraft.command` |
| `/sc alchemy` | | 打开炼丹台 | `spiritcraft.command` |
| `/sc autopickup` | | 开关自动拾取 | `spiritcraft.autopickup` |
| `/sc give <玩家> <类型> <ID> [数量]` | | 给予物品 | `spiritcraft.admin` |
| `/sc reload` | | 重载所有配置 | `spiritcraft.admin` |
| `/sc save` | | 手动保存所有数据 | `spiritcraft.admin` |

### 3.2 Give 指令详解

```
/sc give <玩家> <类型> <物品ID> [数量]
```

**类型列表：**

| 类型 | 说明 | 示例 |
|------|------|------|
| `soil` | 土壤 | `/sc give Steve soil low_spirit_soil 10` |
| `crop-seed` | 作物种子 | `/sc give Steve crop-seed spirit_grass 5` |
| `fertilizer` | 肥料 | `/sc give Steve fertilizer basic_fertilizer 20` |
| `tool` | 工具 | `/sc give Steve tool basic_hoe 1` |
| `furnace` | 丹炉 | `/sc give Steve furnace basic_furnace 1` |
| `fire` | 丹火 | `/sc give Steve fire basic_fire 1` |

所有参数均支持 Tab 补全。

### 3.3 权限节点

| 权限 | 说明 | 默认 |
|------|------|------|
| `spiritcraft.command` | 基础指令 | 所有玩家 |
| `spiritcraft.admin` | 管理员指令 (give/reload/save) | OP |
| `spiritcraft.autopickup` | 自动拾取权限 | 所有玩家 |

---

## 四、土壤系统

### 4.1 核心规则

- **所有自定义作物必须种植在自定义土壤上**，原版耕地无效
- 土壤右键放置在方块顶部
- 空手右键土壤查看信息（ActionBar 驻留 3 秒）
- 破坏土壤同时清除上方作物

### 4.2 土壤类型

| 类型 | 代码 | 适用作物 | 默认材质 |
|------|------|---------|---------|
| 灵土 | `SPIRIT_SOIL` | 普通作物 / 藤蔓果实 | `FARMLAND` |
| 灵沙 | `SPIRIT_SAND` | 仙人掌类型 | `SAND` |
| 灵木 | `SPIRIT_WOOD` | 可可豆类型 / 依附型 | `OAK_LOG` |

### 4.3 土壤品质

| 品质 | 代码 | 生长加成 | 产量加成 | 品质加成 |
|------|------|---------|---------|---------|
| 下品 | `LOW` | +0% | +0% | +0% |
| 中品 | `MEDIUM` | +15% | +10% | +5% |
| 上品 | `HIGH` | +30% | +20% | +10% |
| 极品 | `SUPREME` | +50% | +35% | +20% |

### 4.4 土壤状态数据

每个土壤方块独立存储以下信息：

| 数据 | 说明 |
|------|------|
| 土壤ID | 对应配置中的定义 |
| 湿润状态 | 检测周围水源 |
| 肥料名称 | 当前施加的肥料 |
| 肥料剩余次数 | -1 表示永久 |
| 作物名称 | 当前种植的作物 |
| 种植时间 | 用于计算生长进度 |
| 生长进度 | 0.0 ~ 1.0 |

### 4.5 信息显示格式

空手右键土壤时，ActionBar 显示：

```
上品灵土 | 类型:灵土 | 已湿润
上品肥料 | 剩余次数:5次
灵草 | 33% (不可收获)
```

成熟后：
```
灵草 | 100% (可以收获)
```

### 4.6 配置示例 (soils.yml)

```yaml
soils:
  low_spirit_soil:
    name: "<green>下品灵土</green>"
    type: SPIRIT_SOIL
    quality: LOW
    material: FARMLAND
    custom-model-data: 0
    growth-speed-bonus: 0.0
    yield-bonus: 0.0
    quality-bonus: 0.0
    required-farming-realm: 0
```

---

## 五、农作物系统

### 5.1 四种生长类型

#### (1) 普通单格型 `SINGLE_STAGE`

| 特点 | 说明 |
|------|------|
| 生长方式 | 单格，多个成长阶段 |
| 成熟表现 | 模型/材质发生变化 |
| 适用 | 小麦、胡萝卜、马铃薯、灵草等 |

#### (2) 竖向多格型 `VERTICAL_STACK`

| 特点 | 说明 |
|------|------|
| 生长方式 | 向上逐层生长 |
| 可配置 | 最大高度 `max-height` |
| 适用 | 甘蔗、仙人掌、竹子等 |

#### (3) 藤蔓结果型 `VINE_FRUIT`

| 特点 | 说明 |
|------|------|
| 生长方式 | 茎生长 → 周围生成果实 |
| 收获特点 | 收获果实不破坏茎 |
| 适用 | 西瓜、南瓜等 |

#### (4) 依附型 `ATTACHED_SIDE`

| 特点 | 说明 |
|------|------|
| 生长方式 | 依附方块侧面 |
| 特殊要求 | 对支撑方块类型有要求 |
| 适用 | 可可豆等 |

### 5.2 生长条件

每种作物可独立配置以下环境条件：

```yaml
conditions:
  need-moisture: true       # 是否需要湿润
  moisture-radius: 4        # 湿润检测半径
  need-light: true          # 是否需要光照
  min-light-level: 9        # 最低光照等级
  need-air-above: true      # 上方是否必须为空气
  support-blocks: []        # 支撑方块类型要求
  world-whitelist: []       # 世界白名单
  world-blacklist: []       # 世界黑名单
```

### 5.3 生长公式

```
实际成长时间 = 基础成熟时间 / 总生长速度倍率

总生长速度倍率 = 1.0 + 土壤加成 + 肥料加成 + 等级加成 + 境界加成

总生长速度倍率上限 = 5.0 (500%)，可在 config.yml 中配置
```

### 5.4 生长机制

- 使用**现实时间**判定，非游戏刻
- 仅在**玩家加载区块**内生效
- 生长引擎每 `growth-check-interval` tick 检查一次（默认 100 tick = 5 秒）
- 按阶段自动更新方块外观

### 5.5 收获逻辑

| 操作 | 模式 | 说明 |
|------|------|------|
| **左键** | 一次性收获 | 破坏作物 → 掉落结算 → 不保留 |
| **右键** | 留种收获 | 判定留种率 → 成功则退回指定阶段 → 失败则消失 |

### 5.6 留种机制

```
最终留种率 = 基础留种率 + 境界加成 + 工具加成 + 肥料加成
```

示例：
```
基础留种率  70%
境界加成    10%
工具加成     5%
───────────
最终留种率  85%
```

- 留种率 ≥ 100% = 永远留种
- 留种成功：作物退回到配置的 `regrow-stage` 阶段
- 留种失败：作物消失

### 5.7 掉落与品质

**品质等级：**

| 品质 | 颜色 | 层级 |
|------|------|------|
| 凡品 | 白色 | 0 |
| 良品 | 绿色 | 1 |
| 上品 | 青色 | 2 |
| 极品 | 金色 | 3 |
| 绝品 | 紫色 | 4 |

品质随机受以下因素影响：
- 作物基础概率配置
- 土壤品质加成
- 肥料品质加成
- 工具品质加成

**掉落量计算：**
```
最终数量 = 基础随机数量 × (1 + 土壤产量加成 + 肥料产量加成 + 工具掉落倍率)
```

工具还有额外**翻倍判定**（`double-drop-chance`），成功则数量 ×2。

### 5.8 作物配置示例 (crops/spirit_grass.yml)

```yaml
id: spirit_grass
name: "<green>灵草</green>"
growth-type: SINGLE_STAGE
seed:
  material: WHEAT_SEEDS
  custom-model-data: 100
stages: [WHEAT, WHEAT, WHEAT, WHEAT]
stage-data: [0, 2, 4, 7]
base-growth-time: 300            # 秒
required-soil-type: SPIRIT_SOIL
harvest:
  left-click: true
  right-click-regrow: true
  regrow-stage: 0
  base-seed-retention: 0.7
drops:
  - item: spirit_grass_product
    material: SHORT_GRASS
    custom-model-data: 100
    min-amount: 1
    max-amount: 3
quality-chances:
  COMMON: 0.50
  GOOD: 0.30
  EXCELLENT: 0.15
  SUPREME: 0.04
  LEGENDARY: 0.01
exp:
  plant: 5
  harvest-base: 10
  harvest-per-quality-tier: 5
required-farming-realm: 0
```

---

## 六、肥料系统

### 6.1 使用方式

手持肥料**右键土壤**施肥，写入土壤状态。

### 6.2 规则

- 同一土壤**仅允许一种肥料**
- 新肥料**覆盖**旧肥料
- 施肥后肥料物品消耗 1 个

### 6.3 持续时间

| 模式 | 说明 |
|------|------|
| 次数型 (`COUNT`) | 每次收获 -1 次，归零后失效 |
| 永久型 (`PERMANENT`) | 直到土壤被破坏 |

### 6.4 肥料效果

| 效果 | 说明 |
|------|------|
| 生长速度加成 | 加入总生长倍率 |
| 产量加成 | 增加掉落数量 |
| 品质加成 | 提升高品质概率 |
| 留种成功率加成 | 提升留种判定 |

### 6.5 配置示例

```yaml
fertilizers:
  advanced_fertilizer:
    name: "<gold>上品肥料</gold>"
    material: BONE_MEAL
    custom-model-data: 1
    duration-type: COUNT
    duration-count: 10
    growth-speed-bonus: 0.2
    yield-bonus: 0.1
    quality-bonus: 0.05
    seed-retention-bonus: 0.05
```

---

## 七、工具系统

### 7.1 工具作用

工具主要在**收获时**生效，提供以下加成：

| 属性 | 说明 |
|------|------|
| `drop-multiplier` | 掉落倍率加成 |
| `double-drop-chance` | 掉落翻倍概率 |
| `exp-bonus` | 收获经验加成 |
| `quality-bonus` | 品质掉落概率加成 |
| `seed-retention-bonus` | 留种成功率加成 |

### 7.2 工具识别

系统通过物品的 **PersistentDataContainer** 中的 `spirit_item_id` 标识工具。使用 `/sc give` 发放的工具自动携带此标识。

### 7.3 配置示例

```yaml
tools:
  supreme_hoe:
    name: "<light_purple>极品灵锄</light_purple>"
    material: NETHERITE_HOE
    custom-model-data: 2
    drop-multiplier: 0.25
    double-drop-chance: 0.1
    exp-bonus: 0.2
    quality-bonus: 0.1
    seed-retention-bonus: 0.15
```

---

## 八、种地成长系统

### 8.1 经验来源

| 来源 | 说明 |
|------|------|
| 播种 | 种下作物获得少量经验 |
| 收获 | 基础收获经验 + 品质层级经验 |
| 工具加成 | 收获经验 × (1 + 工具经验加成) |
| 等级加成 | 经验获取 × (1 + 等级 × 每级加成) |
| 境界加成 | 经验获取 × (1 + 境界经验加成) |

### 8.2 等级系统

线性成长，每级效果：

```
每级所需经验 = exp-base + level × exp-per-level
默认: 100 + level × 50
```

| 等级加成 | 默认值 |
|---------|--------|
| 每级生长速度 | +0.5% |
| 每级经验获取 | +1% |

最高等级：100 级（可配置）

### 8.3 境界系统

阶段性成长，达到指定等级可尝试突破：

| 境界 | 需要等级 | 突破概率 | 生长加成 | 留种加成 | 品质加成 |
|------|---------|---------|---------|---------|---------|
| 一品灵农 | Lv.10 | 80% | +5% | +2% | +2% |
| 二品灵农 | Lv.20 | 70% | +10% | +5% | +5% |
| 三品灵农 | Lv.30 | 60% | +15% | +8% | +8% |
| 四品灵农 | Lv.40 | 50% | +20% | +10% | +10% |
| 五品灵农 | Lv.50 | 40% | +30% | +15% | +15% |

### 8.4 突破机制

1. 在**个人信息 GUI** 中点击"种地突破"
2. 系统检查等级是否达标
3. 按配置的突破概率随机判定
4. **成功**：进入下一境界，获得所有境界加成
5. **失败**：消耗材料/金币，但不降级

境界作用汇总：
- 解锁高阶灵土
- 解锁高阶肥料
- 解锁高阶灵植（作物有 `required-farming-realm` 门槛）
- 提高留种成功率
- 提高高品质掉落
- 增加作物生长速度

---

## 九、炼丹系统

### 9.1 基础流程

```
拥有丹方 → 准备丹炉+丹火 → 放入材料 → 配方匹配 → 计算成丹率/品质 → 输出结果 → 获得经验
```

### 9.2 核心组成

| 组成 | 说明 | 配置文件 |
|------|------|---------|
| **丹方** | 定义配方规则与产出 | `alchemy.yml > recipes` |
| **丹炉** | 提供炼制容器，成功率加成 | `alchemy.yml > furnaces` |
| **丹火** | 提供火候，成功率+品质加成 | `alchemy.yml > fires` |
| **材料** | 自定义物品 | 丹方内定义 |
| **丹药** | 最终产物，带品质 | 丹方内定义产出 |

### 9.3 成丹率公式

```
最终成丹率 = 丹方基础率 + 丹炉加成 + 丹火加成 + 炼丹等级加成 + 炼丹境界加成

上限 = 80% (config.yml 可配置 max-alchemy-success-rate)
```

示例：
```
丹方基础率    50%
丹炉(银)加成   5%
丹火(灵)加成   3%
等级加成(Lv20) 6%
境界加成       3%
────────────
最终成丹率    67%
```

### 9.4 成功与失败

| 结果 | 产出 | 经验 |
|------|------|------|
| **成功** | 丹药（随机品质），数量 = min~max 随机 | 成功经验 + 品质层级 × 额外经验 |
| **失败** | 药渣 ×1 | 少量经验 |

### 9.5 丹药品质

与作物品质共用同一体系：

| 品质 | 影响 |
|------|------|
| 凡品 | 基础效果 |
| 良品 | 效果/持续时间略增 |
| 上品 | 明显增强 |
| 极品 | 显著增强 |
| 绝品 | 最强效果 |

品质受以下影响：
- 丹火品质加成
- 炼丹境界加成

### 9.6 炼丹成长

与种地成长**独立**，拥有独立的等级和境界线：

| 境界 | 需要等级 | 突破概率 | 成丹率加成 | 品质加成 |
|------|---------|---------|-----------|---------|
| 一品丹师 | Lv.10 | 80% | +3% | +2% |
| 二品丹师 | Lv.20 | 70% | +6% | +5% |
| 三品丹师 | Lv.30 | 60% | +10% | +8% |

### 9.7 配置示例

```yaml
recipes:
  recovery_pill:
    name: "<green>回灵丹</green>"
    base-success-rate: 0.5
    output:
      material: POTION
      custom-model-data: 300
      min-amount: 1
      max-amount: 3
    materials:
      - id: spirit_grass_product
        material: SHORT_GRASS
        custom-model-data: 100
        amount: 3
    exp:
      success: 20
      fail: 5
      per-quality-tier: 10
    required-alchemy-realm: 0
```

---

## 十、GUI 界面

### 10.1 总菜单 (3×9)

通过 `/sc` 或 `/sc menu` 打开。

```
┌─────────────────────────────┐
│  X   X   X   X   X   X   X   X   X  │
│  X   X  [A]  X  [B]  X  [C]  X   X  │
│  X   X   X   X   X   X   X   X   X  │
└─────────────────────────────┘
```

| 槽位 | 说明 | 图标 |
|------|------|------|
| A (11) | 图鉴菜单 | 书本 |
| B (13) | 个人信息 | 玩家头颅 |
| C (15) | 仓库菜单 | 箱子 |

### 10.2 个人信息菜单 (5×9)

通过 `/sc info` 或主菜单 B 打开。

```
┌─────────────────────────────┐
│  X   X   X   X   X   X   X   X   X  │
│  X   X  [A]  X  [B]  X  [C]  X   X  │
│  X   X   X   X   X   X   X   X   X  │
│  X   X  [D]  X  [E]  X  [F]  X   X  │
│  X   X   X   X   X   X   X   X   X  │
└─────────────────────────────┘
```

| 槽位 | 内容 |
|------|------|
| A (11) | **种地角色信息** — 玩家ID、等级、境界、经验进度 |
| B (13) | **种地属性加成** — 等级加成、境界加成 |
| C (15) | **种地突破** — 点击尝试突破，显示要求和概率 |
| D (29) | **炼丹角色信息** — 玩家ID、等级、境界、经验进度 |
| E (31) | **炼丹属性加成** — 等级加成、境界加成 |
| F (33) | **炼丹突破** — 点击尝试突破 |

### 10.3 图鉴菜单

通过 `/sc compendium` 或主菜单 A 打开，包含 9 类图鉴：

| 图鉴 | 图标 |
|------|------|
| 🌱 种子图鉴 | 小麦种子 |
| 🌾 作物图鉴 | 小麦 |
| 🟫 土壤图鉴 | 耕地 |
| 💧 肥料图鉴 | 骨粉 |
| 🔧 工具图鉴 | 铁锄 |
| 📜 丹方图鉴 | 纸 |
| 🏺 丹炉图鉴 | 炼药锅 |
| 🔥 丹火图鉴 | 烈焰粉 |
| 💊 丹药图鉴 | 药水 |

### 10.4 仓库菜单

通过 `/sc storage` 或主菜单 C 打开，包含 7 类仓库：

作物仓库、土壤仓库、肥料仓库、工具仓库、丹方仓库、丹炉仓库、丹火仓库

- 每格最多 64 个
- 支持**无限翻页**
- 点击物品可取出到背包

### 10.5 炼丹台

通过 `/sc alchemy` 打开：

- 丹炉槽位（slot 10）
- 丹火槽位（slot 12）
- 材料槽位（slot 19-25）
- 丹方列表（slot 37-43）：点击选择
- 开始炼丹按钮（slot 16）

---

## 十一、仓库与自动拾取

### 11.1 仓库系统

- 按类别独立存储
- 每格 64 个，可无限翻页
- 支持翻页浏览（上一页/下一页）
- 点击可取出物品

### 11.2 自动拾取

| 功能 | 说明 |
|------|------|
| 权限 | `spiritcraft.autopickup` |
| 开关 | `/sc autopickup` |
| 默认 | 开启 |
| 行为 | 收获/拾取 SpiritCraft 物品时自动进入仓库 |
| 关闭时 | 物品掉落到地面或进入背包 |

自动拾取通过监听 `EntityPickupItemEvent` 实现，检测物品 PDC 中的 `spirit_item_id` 标签，自动归类到对应仓库。

---

## 十二、配置文件一览

### config.yml — 主配置

```yaml
settings:
  growth-check-interval: 100    # 生长检查间隔(tick)
  max-growth-multiplier: 5.0    # 生长倍率上限
  max-alchemy-success-rate: 0.8 # 成丹率上限
  auto-save-interval: 5         # 自动保存间隔(分钟)
```

### messages.yml — 消息配置

所有消息支持 MiniMessage 格式，可自定义前缀和所有提示文本。

关键消息 key：

| Key | 说明 |
|-----|------|
| `prefix` | 消息前缀 |
| `plant-success` | 种植成功 |
| `plant-fail-soil` | 土壤不匹配 |
| `plant-fail-realm` | 境界不足 |
| `harvest-success` | 收获成功 |
| `harvest-seed-retained` | 留种成功 |
| `harvest-seed-lost` | 留种失败 |
| `exp-gain` | 经验获取 |
| `level-up` | 升级 |
| `breakthrough-success` | 突破成功 |
| `breakthrough-fail` | 突破失败 |
| `alchemy-success` | 炼丹成功 |
| `alchemy-fail` | 炼丹失败 |
| `autopickup-on/off` | 自动拾取开关 |
| `reload-success` | 重载成功 |

消息中可用占位符：`{crop}`, `{amount}`, `{item}`, `{level}`, `{realm}`, `{pill}`, `{quality}`, `{fertilizer}`

---

## 十三、物品库管理

### 13.1 功能定位

供管理员快速管理所有自定义物品，通过 `/sc give` 指令发放。

### 13.2 支持分类

| 分类 | Give 类型 | 配置来源 |
|------|----------|---------|
| 种子 | `crop-seed` | `crops/*.yml` |
| 土壤 | `soil` | `soils.yml` |
| 肥料 | `fertilizer` | `fertilizers.yml` |
| 工具 | `tool` | `tools.yml` |
| 丹炉 | `furnace` | `alchemy.yml` |
| 丹火 | `fire` | `alchemy.yml` |

### 13.3 自定义物品

所有物品支持：
- **原版物品** — 指定 `material` + `custom-model-data`
- **MythicMobs 物品** — 设置 `item-source: MM`, `item-id: <MM物品ID>`
- **NeigeItems 物品** — 设置 `item-source: NI`, `item-id: <NI物品ID>`

### 13.4 CustomModelData 支持

每种物品可配置 `custom-model-data`，兼容资源包自定义贴图。预留 IA/CE 等资源包接口。

---

## 十四、公式汇总

### 作物生长时间

```
实际时间(秒) = 基础时间 / 总倍率
总倍率 = 1.0 + 土壤加成 + 肥料加成 + (等级 × 0.005) + 境界加成
上限 = 5.0
```

### 留种成功率

```
最终率 = 基础率 + 肥料加成 + 工具加成 + 境界加成
上限 = 1.0 (100%)
```

### 收获经验

```
原始经验 = 基础经验 + 品质层级 × 每层级经验
工具加成后 = 原始经验 × (1 + 工具经验加成)
最终经验 = 工具加成后 × (1 + 等级 × 每级经验加成 + 境界经验加成)
```

### 升级所需经验

```
所需经验 = exp-base + level × exp-per-level
默认 = 100 + level × 50
```

### 成丹率

```
最终率 = 丹方基础率 + 丹炉加成 + 丹火加成 + (等级 × 0.003) + 境界加成
上限 = 0.8 (80%)
```

---

## 十五、开发者接口

### 15.1 物品识别

所有 SpiritCraft 物品在 `PersistentDataContainer` 中携带：

```
NamespacedKey: spiritcraft:spirit_item_id
Type: STRING
Value: 物品配置ID
```

### 15.2 获取物品ID

```java
SpiritCraftPlugin plugin = ...;
ItemStack item = ...;
String id = plugin.getItemFactory().getSpiritId(item);
boolean isSpiritItem = plugin.getItemFactory().isSpiritItem(item);
```

### 15.3 获取玩家数据

```java
PlayerData data = plugin.getDataManager().getPlayerData(uuid);
int farmLevel = data.getFarming().getLevel();
int farmRealm = data.getFarming().getRealmIndex();
int alchLevel = data.getAlchemy().getLevel();
```

### 15.4 获取土壤数据

```java
SoilData soil = plugin.getDataManager().getSoilData(location);
if (soil != null) {
    String cropId = soil.getCropId();
    double progress = soil.getCropProgress();
}
```

### 15.5 外部插件兼容

| 插件 | 接口方式 |
|------|---------|
| MythicMobs | 反射调用 `MythicBukkit.inst().getItemManager().getItemStack()` |
| NeigeItems | 反射调用 `ItemManager.getItemStack()` |
| AttributePlus | 预留属性接口，可在境界突破时附加 AP 属性 |

### 15.6 项目结构

```
com.spiritcraft/
├── SpiritCraftPlugin.java          # 主类
├── config/
│   └── ConfigManager.java          # 配置加载
├── item/
│   ├── ItemFactory.java            # 物品创建(原版/MM/NI)
│   └── Quality.java                # 品质枚举
├── soil/
│   ├── SoilType.java               # 土壤类型枚举
│   ├── SoilQuality.java            # 土壤品质枚举
│   ├── SoilDefinition.java         # 土壤定义
│   ├── SoilData.java               # 土壤运行时数据
│   └── SoilManager.java            # 土壤管理
├── crop/
│   ├── GrowthType.java             # 生长类型枚举
│   ├── CropDefinition.java         # 作物定义
│   ├── CropDrop.java               # 掉落定义
│   ├── CropManager.java            # 作物管理(种植/收获)
│   ├── GrowthEngine.java           # 生长引擎(定时任务)
│   └── CropListener.java           # 交互监听
├── fertilizer/
│   └── FertilizerDefinition.java   # 肥料定义
├── tool/
│   └── ToolDefinition.java         # 工具定义
├── farming/
│   ├── ProgressionProfile.java     # 等级/经验/境界数据
│   └── RealmDefinition.java        # 境界定义
├── alchemy/
│   ├── AlchemyManager.java         # 炼丹逻辑
│   ├── AlchemyMaterial.java        # 炼丹材料
│   ├── RecipeDefinition.java       # 丹方定义
│   ├── FurnaceDefinition.java      # 丹炉定义
│   └── FireDefinition.java         # 丹火定义
├── data/
│   ├── PlayerData.java             # 玩家数据(含仓库)
│   └── DataManager.java            # 数据持久化
├── gui/
│   └── GuiManager.java             # GUI系统
├── command/
│   └── SpiritCraftCommand.java     # 指令系统
└── listener/
    └── PlayerListener.java         # 玩家事件(加入/退出/拾取)
```

---

## 附录：快速上手

### 管理员快速体验

```bash
# 1. 给自己一套基础装备
/sc give Steve soil low_spirit_soil 10
/sc give Steve crop-seed spirit_grass 5
/sc give Steve fertilizer basic_fertilizer 10
/sc give Steve tool basic_hoe 1

# 2. 放置土壤 (右键地面)
# 3. 施肥 (手持肥料右键土壤)
# 4. 种植 (手持种子右键土壤)
# 5. 等待生长...
# 6. 收获 (左键=一次性 / 右键=留种)

# 7. 打开菜单查看信息
/sc menu
/sc info

# 8. 炼丹
/sc give Steve furnace basic_furnace 1
/sc give Steve fire basic_fire 1
/sc alchemy
```

### 添加新作物

1. 在 `plugins/SpiritCraft/crops/` 下创建新 YAML 文件
2. 参考 `spirit_grass.yml` 的格式填写
3. 执行 `/sc reload`

### 添加新丹方

1. 在 `alchemy.yml` 的 `recipes:` 下添加新条目
2. 定义材料、产出、成功率
3. 执行 `/sc reload`
