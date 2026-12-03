# The Backrooms — 网易版基岩（MC Studio / ModSDK）移植

这个目录是基岩版移植的**起点**，不是成品。Java 版代码在这里完全用不上，能直接复用的是
来自 Java 版的贴图与设计；其余全部是重写。

## 结论先看

| 问题 | 结论 |
|---|---|
| 能不能做自定义维度 | 能。网易 ModSDK 官方支持 `netease_dimension/`，维度 ID 用 `22 ~ 2147483647` |
| 能不能自己写地形生成器 | **不能**。只有三种内置生成器：`generator_noise` / `generator_flat` / `generator_legacy`，没有“按方块布局”的生成器 |
| 那 14 层的迷宫怎么办 | 用脚本生成：`OnScriptTickServer` 里按区块推进，`SetBlockNew` 把算好的方块铺进去（`SetBlockByBlockPalette` 可以后续优化）。布局算法见 `behavior_pack/thebackroomsScripts/common/maze.py`（已从 Java 的 `GridShape` 逐位移植，可离线跑） |
| 自定义特征能不能代替 | 不行。结构特征受 16×255×16 限制，而且**超平坦世界不能生成自定义特征**，我们要的 8 格房间迷宫正好撞上 |
| 实体 | 12 种要全部重做：Blockbench 建 geometry + 动画 + 实体行为 JSON。Java 的代码模型不能转换 |
| 理智 / 卡出 / 委托 | Python 脚本 + 玩家动态属性，重写 |
| HUD 黑边 / 雾 | 基岩没有 shader，只能靠 `fog` 定义 + UI JSON 近似 |

参考：

- [自定义维度配置](https://mc.163.com/newdev/docs/guide/custom-dimension-config.html)
- [自定义特征](https://mc.163.com/newdev/docs/guide/custom-features.html)
- [自定义基础方块](https://mc.163.com/newdev/docs/guide/custom-blocks.html)
- [自定义传送门方块](https://mc.163.com/newdev/docs/guide/custom-portal.html)

## 目录

```
bedrock/
  behavior_pack/
    netease_dimension/
      dm772288000.json ... dm772288013.json   14 个层级维度（ID 772288000 + 顺序）
    netease_blocks/                            26 个方块定义（由 tools/convert_to_bedrock_assets.py 生成）
    thebackroomsScripts/                       ModSDK Python 2：modMain + server/client + common/maze.py
  resource_pack/
    blocks.json                                方块 → 贴图 / 音效
    textures/terrain_texture.json              贴图图集
    textures/blocks/*.png                      从 Java 版复制过来的贴图
    texts/zh_CN.lang, en_US.lang               方块名
```

## 怎么接进 MC Studio

**已经自动部署过一次**：`tools/install_to_mcstudio.py` 会把 `bedrock/` 合并进 MC Studio
最近的一个 AddOn 工程（本机路径 `D:\MCStudioDownload\work\<账号>\Cpp\AddOn\<工程ID>\`），
并且把工程 `studio.json` 里的 `CodeEnable` 打开（原文件备份为 `studio.json.bak`）。

以后改了 `bedrock/` 里的东西，重新跑一次：

```powershell
python tools\install_to_mcstudio.py            # 最新工程
python tools\install_to_mcstudio.py --dry-run  # 只看会复制什么
```

然后 MC Studio → 最近 → 该工程 → **开发测试**（勾选创造/作弊）。

## 目前的玩法（垂直切片）

进游戏后聊天框输入：

```
#br enter    进入 Level 0（维度 772288000），从 y=40 缓降，脚本在下方铺出迷宫
#br leave    回主世界
#br here     在当前后室层级里强制生成身边区块
#br info     打印已生成区块数与待生成队列
```

预期：降落过程中脚下的地毯、墙、天花板、荧光灯逐块出现（每秒 512 个方块），
落地时 5×5 区块的 Level 0 迷宫已经铺好。

## 关键路径（本机实测）

```
D:\MCStudioDownload\work\qcyu552@163.com\Cpp\AddOn\37ddaa2fcb724df389fb899b9f1c0b71\
  behavior_pack_xPrjIL2l\      ← 本目录 bedrock/behavior_pack 合并到这里
    netease_dimension\         14 个 dm<id>.json
    netease_blocks\            26 个方块
    thebackroomsScripts\       ModSDK Python 2 脚本
  resource_pack_nu378z0c\      ← bedrock/resource_pack 合并到这里
    blocks.json / textures\ / texts\
```

脚本周期的约定（照 MC Studio 自带 Demo 抄的）：脚本目录放在行为包根目录，
`modMain.py` 用 `@Mod.Binding` 注册 ServerSystem，路径字符串
`thebackroomsScripts.server.BackroomsServer.Main`。

## 已知风险（第一次跑要盯日志）

1. **维度声明格式**：文档写的是 `netease_dimension/dm<id>.json`（3.10），
   但自带 Demo 用的是旧的 `dimension_config.json`。如果进维度报错/`ChangePlayerDimension` 无效，
   先看 MC Studio 日志，再考虑补一个 `dimension_config.json`。
2. **脚本是否加载**：`studio.json` 的 `CodeEnable` 已置 true；如果编辑器仍不加载脚本，
   在 MC Studio 作品设置里手动勾"代码开发"。
3. **方块放不进去**：多半是区块没加载。`#br here` 会先加 tickingarea，
   如果仍失败，把日志里 `SetBlockNew` 相关行发我。

## 还缺的（下一步）

- 传送门方块进/出（`netease:portal` 组件，自带 Demo 里有现成写法）
- 卡出逻辑：`OnScriptTickServer` 里累积黑暗/挤墙，然后 `ChangePlayerDimension`
- 其它 13 层：`maze.py` 目前只移植了 Level 0；其它层按 `Shapes.java` 的 spec 补
- 实体：12 个 Blockbench 模型 + 行为 JSON，工作量最大
- HUD/理智：客户端系统 + UI JSON

## 维度 ID 对照

| 层级 | 维度 ID |
|---|---|
| level_0 | 772288000 |
| level_1 | 772288001 |
| level_2 | 772288002 |
| level_3 | 772288003 |
| level_4 | 772288004 |
| level_5 | 772288005 |
| level_6 | 772288006 |
| level_7 | 772288007 |
| level_9 | 772288008 |
| level_11 | 772288009 |
| level_37 | 772288010 |
| level_188 | 772288011 |
| level_run | 772288012 |
| level_end | 772288013 |
