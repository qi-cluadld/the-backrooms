# The Backrooms · 后室

<img src="docs/icon.png" width="120" align="right" alt="The Backrooms icon">

一个 Minecraft **1.20.1 Forge** 模组：现实偶尔会松手，把你扔进后室，一层一层往下走。
**十五层**、十二种实体、两个组织、一条三段的委托任务线。

**成品：`dist/thebackrooms-1.3.0.jar`** —— 丢进 `.minecraft/mods/`（需要 Forge 1.20.1，建议 47.3.0+）。

**许可证：GPL-3.0-only**（GNU General Public License v3.0）。协议全文见 [LICENSE](LICENSE)，也打包在 jar 根目录里。

![各层级调色板](docs/levels.png)

## 十五层

| 层级 | 生成风格 | 危险度 | 理智流失 |
|---|---|---|---|
| **0** · 后室 | 黄色墙纸迷宫、霉味地毯、荧光灯 | 中 | 1/秒 |
| **1** · 宜居地带 | 混凝土仓库、9 格高、补给箱、无攻击性实体 | 低 | 1/秒 |
| **2** · 管道之梦 | 6×6 窄巷、锈墙、天花板管道、近乎全黑 | 高 | 2/秒 |
| **3** · 发电站 | 钢制墙板、天花板线缆束、密集荧光灯 | 中 | 1/秒 |
| **4** · 废弃办公室 | 隔间板工位迷宫、玻璃假窗、密集日光灯 | 中低 | 1/秒 |
| **5** · 恐怖旅馆 | 红地毯走廊、木护墙板、酒店墙纸 | 中高 | 1/秒 |
| **6** · 关灯 | 没有任何光源，只有手电和荧光棒 | 致命 | 4/秒 |
| **7** · 深海恐惧 | 两格深的黑水、零星沙洲，露天 | 高 | 2/秒 |
| **9** · 郊区 | 露天黄昏、砾石街道、木板房、栅栏 | 中 | 1/秒 |
| **11** · 枢纽 | 高密度层级门的中转大厅，安全区 | 无 | 0 |
| **37** · 泳池房 | 白瓷砖、62% 房间是浅水、明亮、**没有任何实体**；每 4–8 分钟一次**红黄昏**，90 秒内水有毒 | 低（理智回复） | 0 |
| **188** · 窗 | 玻璃墙外全是虚空，办公室风格 | 中高 | 1/秒 |
| **!** · 快跑 | 无限直走廊、铁栅门、猎犬与奔逃者 | 致命 | 3/秒 |
| **9223…807** · 终点 | 白地板、黑虚空、黑柱、一扇回程门 | 无 | 0 |
| **2015** · 废弃电脑层 | 米色塑料墙板、成排老电脑、只有还亮着的 CRT 屏幕发光 | 中 | 2/秒 |

![怪物贴图](docs/mobs.png)

## 每层的怪物

| 实体 | 出现在 | 行为 |
|---|---|---|
| **Wanderer 游荡者** | L0、L2 | 无视碰撞笔直穿墙追你，靠近先盯几秒再打，脚步声静音 |
| **Runner 奔逃者** | L! | 游荡者的加速版：0.32/刻、12 伤、30 血，心跳声 |
| **Smiler 笑脸** | L0、L2、L4、L5 | 一团黑暗里的笑。**你看着它时它完全不动**，你一移开视线它就贴近；永远面向你 |
| **Hound 猎犬** | L0、L2、L4、L5、L! | 低矮、0.31 速、7 伤，成群扑上来 |
| **Faceling 无面人** | L1、L4 | **不会攻击**。会远远跟着你，每次你不看它，它就瞬移靠近 3 格——直到站在你面前盯着你 |
| **Deathmoth 死亡蛾** | L2、L5 | 飞到你眼睛的高度，贴脸叮咬；吃掉你的光 |
| **Crawler 爬行者** | L2 | 爬墙、快速、成群，管道里的东西 |
| **The Beast 野兽** | L5（极稀有） | 120 血 / 16 伤 / 8 护甲 / 击退免疫，穿西装的高大鳞片人形，走得不快但你跑不掉 |
| **Howler 嚎叫者** | L0 | 原作里的"电线人"：一团拧成人形的铁丝，没有眼睛和嘴，看见你就嚎叫，然后穿墙直冲 |
| **Skin-Stealer 窃皮者** | L0（稀有）、L4、L5 | **伪装成人**：你看着它时完全静止，像个幸存者；视线一移开就贴近，近身 12 伤 |

## 组织：M.E.G. 与 B.N.T.G.

原作里那些"人"我也做进去了。组织前哨站由**前哨信标**标记（世界生成时放在房间正中，会发光、有阵营颜色）：

| 组织 | 前哨出现在 | 交易 |
|---|---|---|
| **M.E.G.（Major Explorer Group）** | Level 0（2%）、Level 1（3%） | 拿 **1 个铁锭** 换 2 瓶杏仁水 + 3 根荧光棒。不还价，也不会害你 |
| **B.N.T.G.（Backrooms Noclip Transportation Group）** | Level 2（2%）、Level 5（2%） | 拿 **1 个后室回响** 换 1 把现实切割器 + 1 瓶杏仁水。价格不公道，但他们确实有货 |

- 信标是方块实体，玩家靠近 40 格后才会召出干员/商人（世界生成不需要知道实体），所以前哨是"到了才有人"。
- **M.E.G. 三段委托**（进度按玩家存档，右键干员领取/提交）：

| # | 需要 | 报酬 |
|---|---|---|
| 1 | 8 个腐肉 | 2 瓶杏仁水 + 1 个后室回响 |
| 2 | 4 个铁锭 | 1 把现实切割器 + 3 根荧光棒 |
| 3 | 1 个末影珍珠 | **M.E.G. 徽章**（+2 瓶杏仁水） |

空手右键会说当前委托要什么；东西不够会告诉你还差几个。
- 干员/商人不会消失、不会攻击，右键对话：带对物品就交易，空手就给你一句台词。
- 空手右键 M.E.G. 干员会告诉你铁锭换水；B.N.T.G. 商人会告诉你回响换出路。

配置都在 `LevelMobs.java` 的一张加权表里：每层哪些怪、权重多少一目了然；Level 37 和终点刻意留空（wiki 设定）。

**靠近怪会额外掉理智**：8 格内有笑脸/猎犬/爬行者/野兽，每秒额外 -1~3，并伴随心跳声。

## 怎么进去

**没有"开门"的配方。** 里面也一样：没有一条你自己走出来的路。

- 在**全黑**的地方待着（光照 ≤3、看不见天空）、**持续挤着墙疾跑**、或者**卡在方块里**，都会累积"脱离度"
- 脱离度满了以后，屏幕边缘泛黄、声场变闷、心跳加快，大约 3.5 秒——**拦不住**。然后你人就在 Level 0 了
- **第一次一定会发生**（阈值低）；之后阈值高得多、时机随机，可能几十小时都遇不上第二次
- 掉进虚空也会被接住，不会摔死
- 落点是按 UUID 算的固定位置，同一层每次回来都是老地方，且不会刷在墙里
- 回主世界后有 **5 分钟**的"钉住"时间，不会被立刻再卷进去

管理员/建造者：`/backrooms anchor` 把自己钉在现实里，不再被卷走；`/backrooms level level_0` 可直接过去。

## 怎么出去

出去比进去难得多。

- **现实切割器**：M.E.G. 制式装备，**只在层级里有效**（主世界用会提示"现实太厚"），8 次耐久。用一次在面前撕开一道**现实裂缝**，右键裂缝回主世界
- **后室回响**：任何层级直接回主世界，30 秒冷却。只能从补给箱里捡
- 两者都**没有合成表**——进来时两手空空，就不该有回去的钥匙。来源是 M.E.G. 第 2 号委托、B.N.T.G. 商人（回响换切割器）和补给箱
- 回主世界落在你的重生点（没设床就是世界出生点）

## 层与层之间

- **层级门**：生成在墙体里，1×2，自发光。`deeper` 门进下一层（终点之后回到 Level 0），另一面回上一层。每段墙 4–10% 概率，需要找。
- **`/backrooms`**（OP）：`list` / `level level_37` / `sanity get|set` / `anchor` / `closet`。

## 理智系统

- 0–1000，按层流失（见上表）。光照 ≥10 或手持荧光棒各减 1/秒；蹲着 +1，着火 +2。
- 低于 60% / 30% / 12%：环境音 → 反胃+黑边 → 凝视声+大幅黑边。
- 归零：被"吞"到 100 多格外，理智重置 12%。

## 物品与合成

- **现实切割器**：**没有合成表**。后室里用，撕开一道回主世界的裂缝，8 耐久（M.E.G. 第 2 号委托 / B.N.T.G. 商人）
- **后室回响**：**没有合成表**。层级里直接回主世界，30 秒冷却（补给箱）
- **杏仁水**：水瓶 + 糖 ×2（回 4 血 + 400 理智）
- **荧光棒**：荧石粉 + 玻璃瓶 + 荧光墨囊（一次 2 根）
- **手电筒**：铁锭 + 玻璃 + 荧石粉 + 红石；右键开关，开着时提供夜视并消耗耐久
- **补给箱**（Level 1 生成）：破坏后随机掉落杏仁水/荧光棒/回响/面包/铁锭/腐肉
- 腐烂的肉 → 皮革（熔炉）

## 构建 / 开发

需要 **JDK 17**。

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot"
.\gradlew.bat build
```

产物：`build/libs/thebackrooms-1.3.0.jar`（已 reobf）。

```powershell
.\gradlew.bat runClient
.\gradlew.bat runServer -x downloadAssets
```

### 自动化冒烟测试

```powershell
$env:JAVA_TOOL_OPTIONS = "-Dthebackrooms.selftest=true -Dthebackrooms.selftest.exit=true"
.\gradlew.bat runServer -x downloadAssets
```

依次加载 15 个维度、每层生成 3 个区块、检查调色板/天花板/层级门/生物群系刷新表，再检查 12 种实体能否构造与刷新表。
最近一次：**全部通过**（`SELFTEST OK: 14 levels generated correctly`，0 失败，83 项检查）。

### 构建环境（重要）

1. `gradle/wrapper/gradle-wrapper.properties` 指向本地 `.setup/gradle-8.7-bin.zip`；
   分享工程时改回 `distributionUrl=https\://services.gradle.org/distributions/gradle-8.7-bin.zip`。
2. `local-repo/` 预置 icu4j / fastutil / com.mojang:logging，`build.gradle` 已注册为本地仓库。
3. `gradle.properties` 里的本机代理 `127.0.0.1:29290`，换机器删掉。

## 工程结构

```
src/main/java/com/thebackrooms/
  TheBackrooms.java                入口与事件接线
  common/
    Sanity.java / SanityImpl.java  理智值
    BackroomsCapabilities.java     capability 注册与 NBT
    SanityEvents.java              按层流失、靠近怪物额外流失、幻觉、归零传送
    block/                         24 个方块（层级门、补给箱、各层调色板）
    item/                          切割器、回响、杏仁水、荧光棒、刷怪蛋
    entity/                        12 种实体 + LevelMobs 加权表 + LevelSpawner
  world/
    Levels.java / LevelDef.java    14 层定义与顺序
    LevelChunkGenerator.java       参数化生成器（Codec "thebackrooms:level"）
    LevelShape.java                每层"某坐标是什么方块"
    shapes/                        GridShape / OfficeShape / PoolShape / RunShape / EndShape / Shapes
    LevelTravel.java               层间传送、门、安全落点
    NoclipEvent.java              卡出（被卷进后室）的触发与预警
    HiddenCloset.java             Level 0 里那只关在石砖柜子里的原版僵尸
    BackroomsTravel.java           回主世界（只出不进）
    BackroomsCommands.java         /backrooms
    BackroomsSelfTest.java         无头冒烟测试
  client/                          实体模型与渲染器、HUD 黑边、环境音
  network/                         理智 / 红黄昏 / 卡出预警同步包
src/main/resources/
  data/thebackrooms/dimension*/    14 组维度 JSON
  data/thebackrooms/recipes/       合成表
  assets/thebackrooms/             贴图、模型、中英文语言文件
  logo.png                         模组列表图标（128×128，与 docs/icon.png 同源）
tools/
  gen_textures.py                  全部像素贴图（方块 + 实体 + logo）
  gen_json.py                      全部 blockstate / model / lang / 维度 JSON
  render_map.py                    Level 0 俯视预览
  render_levels.py                 各层调色板总览
  render_mobs.py                   怪物贴图一览
  render_icon.py                   模组图标（单点透视走廊）
```

## 已知限制

- **客户端渲染未实机验证**（本机无显示）。笑脸的平面模型、猎犬/死亡蛾的自定义模型、野兽的放大、发光眼睛层
  都只通过了编译；首次 `runClient` 如有紫黑方块或缺模型，把日志发我。
- 怪物贴图的 UV 是手工对位，可能有个别面错位（尤其猎犬/死亡蛾的自定义模型）。
- 原作的 Clump、Wretch、Partygoers、Death Rat 等尚未实现；目前 12 种实体 + 2 个组织 + 1 条委托线。
- 进入方式是随机的（黑处待久 / 挤墙 / 掉虚空）；想主动测试用 `/backrooms level level_0`，想不被卷走用 `/backrooms anchor`。
- 旧世界在 1.0.4 之前生成的区块里还残留着 `minecraft:plains` 生物群系，所以刷怪逻辑现在有两层：
  出生位置检查直接拒绝 + 每秒扫荡一次，非本模组的生物会被清掉；**唯一例外**是 Level 0 柜子里那只
  带 `thebackrooms_closet_zombie` 标签的僵尸。
- 组织还没有声望/阵营关系，委托奖励是一次性的（每个存档只能各领一遍）。
- Level 37 的水是原版水（会流动），1 格深。

## 许可证

本项目以 **GPL-3.0-only** 发布（GNU General Public License, version 3）。

- 协议全文：[LICENSE](LICENSE)（也随 jar 一起分发，见 `LICENSE`）。
- 所有源文件都带 GPL 版权头；`gradle.properties` 里 `mod_license=GPL-3.0-only`。
- 你可以：自由使用、修改、再分发，包括放进整合包、在服务器上运行、收费分发。
- 你必须：分发修改版或二进制时**提供完整对应源码**、保留版权声明、修改过的文件要注明改动，并且**继续以 GPL-3.0 授权**（不能加额外限制）。
- 这不是法律意见；商用/大改前建议自己确认一遍 GPL-3.0 原文。

## 下一步

1. 客户端实机调试渲染（最需要）；
2. 更多原作实体：Clump、Wretch、Partygoers、Death Rat；
3. 组织任务线（M.E.G. 委托/声望）、专属音效与每层 BGM；
4. 更多层级：Level 27 / 33 / 94 / Level 0.1。
