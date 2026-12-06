# MobCapturer · 天工开物维护版

本仓库 fork 自 [SlimefunGuguProject/MobCapturer](https://github.com/SlimefunGuguProject/MobCapturer)（原作者项目：[Slimefun-Addon-Community/MobCapturer](https://github.com/Slimefun-Addon-Community/MobCapturer)），基于上游 `4abc9ee`。`tiangong` 分支是 MiaoMC「天工开物」服务器使用的版本，下方保留上游原有说明。

## 相对上游的改动

### 修复
- **生物蛋原样序列化生物携带的物品，可嵌套、可无限膨胀**：生物蛋把生物携带的所有物品（驴、羊驼的箱子、装备、狐狸叼着的物品等）原样写入自身数据，没有任何过滤或大小上限，因此生物蛋可以装进生物蛋（直接放入，或经由潜影盒），每嵌套一层就重新转义上一层，单个物品的 NBT 可以膨胀到数 MB。持有或看到该物品的玩家会被踢出，玩家数据与区块数据随之膨胀，主线程在序列化与反序列化时卡顿。现在捕捉时若携带物品中包含任意层级的生物蛋，或序列化后超过 262144 个字符，就拒绝捕捉：生物保留，捕捉弹无效。
- **1.21+ 释放时猫的毛色、青蛙的变种、僵尸村民的职业丢失**：反射调用按参数的运行时类精确匹配方法；1.21 起 `Cat.Type`、`Frog.Variant`、`Villager.Profession` 是接口，常量是 CraftBukkit 实现类的实例，精确匹配永远失败，设值被静默跳过，释放后的生物使用随机变种。现在按方法名与参数可赋值性匹配，并按去命名空间后的名称取值。复现：捕捉一只三花猫再释放，得到随机毛色。
- **释放失败时仍然消耗生物蛋**：原代码在 `World#spawn()` 之后立即扣除生物蛋，未应用存档数据，也未检查生成结果。`CreatureSpawnEvent` 被取消（岛屿实体上限、领地规则等）时，生物并未真正加入世界，生物蛋仍被扣除，生物连同其整箱物品一起丢失；应用数据时抛异常（例如其他插件修改属性后血量超过上限、JSON 字段缺失）时，生物蛋已被扣除，原地留下一个没有库存的默认生物。现在只有生物完整恢复后才扣除生物蛋；失败时移除半初始化的实体并保留生物蛋，恢复的血量限制在最大生命值以内。

## 验证
本版未附自动化测试。

## 构建
```sh
./gradlew shadowJar
```
源码兼容级别为 Java 17。依赖坐标沿用上游 `build.gradle.kts`：`com.github.slimefunguguproject:Slimefun4:5c188a3c0a`（compileOnly）。

## 许可证
沿用上游 MIT 许可证，见 LICENSE。

---

> 以下为上游原 README。

# :ghost: MobCapturer 生物捕捉

MobCapturer 是一个 [Slimefun4](https://github.com/TheBusyBiscuit/Slimefun4/) 附属插件。<br>
你必须先安装Slimefun4才能让本插件正常运行。

MobCapturer 向 Slimefun 新增了一把捕捉枪，可以用来捕捉生物。
本插件的灵感来源于模组 [MineFactory Reloaded](https://www.curseforge.com/minecraft/mc-mods/minefactory-reloaded) 中的Safari-Nets。

要捕捉一个生物，你需要制作一把生物捕捉枪，和一些生物捕捉弹。瞄准生物并发射来捕捉该生物。

目前只有一部分生物可以被捕捉。

捕捉的生物会保留它们的属性、药水效果、着火时间、自定义名称、血量，甚至是部分生物的特性(比如羊毛颜色)。

## :floppy_disk: 下载 MobCapturer

[下载 MobCapturer](https://resources.guizhanss.com/plugin/MobCapturer)

## :headphones: Discord 服务器
你可以在 Discord 上找到 Slimefun 社区!
点击下方加入服务器，提出建议、问题或参与其他有关本插件的讨论。

<p align="center">
  <a href="https://discord.gg/slimefun">
    <img src="https://discordapp.com/api/guilds/565557184348422174/widget.png?style=banner3" alt="Discord Invite"/>
  </a>
  <a href="https://discord.gg/SqD3gg5SAU">
    <img src="https://discordapp.com/api/guilds/809178621424041997/widget.png?style=banner3" alt="Discord Invite"/>
  </a>
</p>

## :balance_scale: 开源许可证

本项目以[MIT许可证](/LICENSE)开源。

欢迎提交 Pull Requests!
