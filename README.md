# Carpet AGOP 1.6.0

适用于 Minecraft `1.21.1` 和 Carpet `1.4.147+v240613` 的 Carpet 扩展。

## 规则

### `zombieToDrownedLosesArmor`

开启后，僵尸转化为溺尸时会失去头盔、胸甲、护腿和靴子。被移除的护甲直接消失，不会掉落为物品；主手和副手物品保持原版行为。

```mcfunction
/carpet zombieToDrownedLosesArmor true
```

永久保存到当前世界：

```mcfunction
/carpet setDefault zombieToDrownedLosesArmor true
```

### `piglinSpawnsWithoutArmor`

开启后，猪灵生成时不再随机穿戴金头盔、金胸甲、金护腿和金靴子。金剑和弩保持原版行为；猪灵蛮兵和僵尸猪灵不受影响。猪灵之后仍然可以捡起并穿上护甲。

```mcfunction
/carpet piglinSpawnsWithoutArmor true
```

### `zombifiedPiglinSpawnsWithoutArmor`

开启后，僵尸猪灵生成时不穿戴任何护甲，金剑保持原版行为。

原版 1.21.1 的僵尸猪灵生成时本来就只带金剑，唯一例外是 10 月 31 日有 25% 概率戴南瓜头或南瓜灯，所以这条规则在原版里实际只会去掉万圣节南瓜头。猪灵僵尸化时继承的护甲、僵尸猪灵之后捡到的护甲都不受影响。

```mcfunction
/carpet zombifiedPiglinSpawnsWithoutArmor true
```

### `zombieReinforcementSpawnsWithoutArmor`

开启后，僵尸增援生成的僵尸不穿戴任何护甲，包括万圣节南瓜头。随机的铁剑或铁锹保持原版行为，增援僵尸之后仍然可以捡起护甲穿上。尸壳和溺尸召来的增援同样是普通僵尸，同样生效。

```mcfunction
/carpet zombieReinforcementSpawnsWithoutArmor true
```

### `stackableTridents`

开启后，耐久全满的三叉戟可以堆叠到 64 个。只有附魔、名称等数据完全相同的三叉戟才会叠在一起；受损的三叉戟保持不可堆叠。

手持一叠三叉戟时，投掷只扔出一把；近战或激流只消耗其中一把的耐久，受损的那把会单独放回背包（背包满则掉落）。附魔台只能附魔单个三叉戟，铁砧给整叠附魔与原版堆叠物品一样会显示“过于昂贵”。

服务端安装即可生效；客户端没装本模组时，堆叠操作可能出现短暂的显示回弹，以服务端为准。

```mcfunction
/carpet stackableTridents true
```

### `pigsDontDrown`

开启后，猪不会受到溺水伤害，可以一直待在水下，不需要浮出水面换气。只影响普通的猪，猪灵和僵尸猪灵不受影响。

```mcfunction
/carpet pigsDontDrown true
```

### 伪和平优化 `pseudoPeacefulOptimization`

默认关闭。适用于在弱加载区块内将大量监守者或凋零集中在同一格的伪和平装置。开启后，服务端会复用符合条件的实体统计结果，减少重复的刷怪上限计算和实体追踪遍历。所有实体仍保留在世界中，怪物数量按实际符合条件的实体数统计。

| 操作 | 命令 |
| --- | --- |
| 查看当前状态 | `/carpet pseudoPeacefulOptimization` |
| 临时开启 | `/carpet pseudoPeacefulOptimization true` |
| 临时关闭 | `/carpet pseudoPeacefulOptimization false` |
| 在当前世界永久开启 | `/carpet setDefault pseudoPeacefulOptimization true` |
| 移除当前世界的默认设置 | `/carpet removeDefault pseudoPeacefulOptimization` |

#### 生效条件

- 区块已加载，但其中的实体尚未进入正常模拟状态。
- 同一 16×16×16 区段内必须全是监守者或全是凋零。它们位于同一方块坐标，且均符合原版刷怪统计条件。数量必须严格超过当前维度的动态怪物上限。
- 当前生物群系没有为该实体类型配置生成成本。区段内混入其他实体、玩家靠近使区块进入正常模拟，或其他条件不满足时，恢复常规处理。

本规则不会加载区块。装置所在区块完全卸载后，其中的实体不再占用怪物上限。重新加载时，实体恢复计数前可能短暂出现自然刷怪。

#### 兼容性

仅在独立服务端启用优化，客户端无需为此规则安装模组。请移除独立版 StackCap，避免与 Carpet AGOP 同时加载。

优化路径要求 Lithium `0.15.4+mc1.21.1`。C2ME 为可选模组，当前支持 `0.4.0-alpha.0.29+1.21.1` 的过滤迭代器。缺少匹配的 Lithium 或无法识别实体迭代器时，即使规则显示开启，也会沿用常规遍历。

## 查看规则

`/carpet` 输出底部的分类列表里有 `[AGOP]`，点击它或执行 `/carpet list agop` 可以列出本扩展的全部规则。

## 构建

使用 JDK 21，在项目根目录运行以下命令。

```powershell
.\gradlew.bat clean build
```

构建产物位于 `build/libs/carpet-agop-1.6.0+mc1.21.1.jar`。安装时选用这个文件，跳过带有 `-sources` 后缀的源码包。
