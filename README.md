# Carpet AGOP 1.11.0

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

### `pseudoPeacefulOptimization`

开启后，服务端会批量统计伪和平装置中挤在同一格的监守者或凋零，减少刷怪统计和实体追踪时的重复遍历。所有实体都会保留，符合条件的怪物仍按实际数量计入刷怪上限。默认关闭。

仅在弱加载区块中生效。同一 16×16×16 区段内只能有一种实体，全部是监守者或全部是凋零。它们必须位于同一格，都能计入刷怪上限，且总数超过当前维度的动态怪物上限。若生物群系为该生物设置了生成成本、区段内混入其他实体，或玩家靠近使实体开始正常模拟，服务端会按原有方式处理。

装置所在区块完全卸载后，怪物不再计入上限。重新加载时，可能会在恢复计数前短暂刷怪。

仅在独立服务端生效，客户端无需安装。优化需要 Lithium `0.15.4+mc1.21.1`，可选配 C2ME `0.4.0-alpha.0.29+1.21.1`。开启规则后，若 Lithium 缺失、版本不匹配或无法识别实体迭代器，服务端会沿用原有遍历方式，并在日志中提示一次原因。请勿与独立版 StackCap 同时安装。

```mcfunction
/carpet pseudoPeacefulOptimization true
```

### `stationaryWither`

开启后，凋零不再主动游荡、升空或追赶目标，仍会受到重力和外力影响。凋零出生时的爆炸不会破坏方块，伤害和击退效果保持原版行为。默认关闭。

凋零仍会锁定目标并发射黑色凋零之首。黑头直接命中和爆炸时仍会对实体造成伤害，爆炸不会破坏方块。三个头都不会发射蓝色凋零之首，也不会用黑头替代蓝头。

凋零受伤后仍会按原版规则破坏周围的方块，受 `mobGriefing` 限制。仅在独立服务端生效，客户端无需安装。

```mcfunction
/carpet stationaryWither true
```

### `wardenNoAI`

开启后，监守者不再主动移动、感知振动或锁定目标，也不会进行近战攻击、发动音波攻击、施加黑暗效果或钻地消失。默认关闭。

监守者仍会受到伤害、重力和外力影响。规则不会改写监守者的 `NoAI` 标记。关闭规则后，原本能自主活动的监守者恢复活动，原本禁用了自主行为的监守者保持原状。

区块完全卸载时，监守者会随区块保存，暂时不计入刷怪上限。重新加载后，符合条件的监守者会再次计入上限。

仅在独立服务端生效，客户端无需安装。可单独开启，也可与 `pseudoPeacefulOptimization` 同时使用。

```mcfunction
/carpet wardenNoAI true
```

### `piglinBarteringPlatform`

开启后，以每只成年普通猪灵的脚底为中心，半径 1 格内的成年普通猪灵达到 10 只（含自身）时，这只猪灵只保留交易行为。按三维直线距离计算，距离恰好为 1 格也计入。幼年猪灵、猪灵蛮兵和僵尸猪灵不计入。默认关闭。

即使没有玩家或金锭，满足条件的猪灵也会停止游荡、寻路和攻击。它们仍能捡起脚边的金锭或接受玩家递来的金锭，交易等待时间和掉落表保持原版设置。在平台状态下，猪灵不会主动推挤其他实体，也不会受到实体挤压伤害。站在完整方块上静止时会跳过移动计算。周围数量不足 10 只时自动恢复普通行为。

仅在独立服务端生效，客户端无需安装。

```mcfunction
/carpet piglinBarteringPlatform true
```

### `netherGuardianOptimization`

“暴力优化双维度守卫者”适用于双维度守卫者农场，仅对下界的普通守卫者生效。开启后，它们停止索敌、发射激光、自主寻路和离水扑腾，不再受水流推动，受到近战攻击时也不会用尖刺反伤。

守卫者不再主动推挤周围实体，也不会受到实体挤压伤害。其他实体仍可主动推动它。重力、方块碰撞和传送门保持原版行为。

死亡动画期间，未骑乘且没有乘客的守卫者停止移动，仍按原版时长移除。规则不修改实体的 `NoAI` 标记，关闭后恢复原有处理逻辑。

仅在独立服务端生效，默认关闭。不影响远古守卫者和其他维度的守卫者。

> **风险提示**
> 开启后，下界所有普通守卫者都会受到影响，包括农场外的守卫者。依赖守卫者主动推挤、离水扑腾或水流输送的装置可能堵塞，靠实体挤压处死守卫者的鱼塔会失去这一处死方式。
>
> 如果处死装置停转，守卫者持续进入下界可能导致实体大量堆积，加重服务器卡顿。建议先在存档副本中验证输送和处死流程。发现堆积时，先停止进怪，再执行 `/carpet netherGuardianOptimization false`。关闭后挤压伤害会恢复，密集堆叠的守卫者可能集中死亡。

```mcfunction
/carpet netherGuardianOptimization true
```

### `hopperPickupOptimization`

开启后，漏斗按吸取范围查找掉落物。范围内没有掉落物时跳过后续搜索。普通漏斗的五个槽位都无法接收某件物品时，跳过对这件物品的插入尝试。

保留原有的吸取顺序、冷却时间和红石锁定机制。物品在漏斗冷却期间经过，仍可能未被吸取就流出吸取范围。

仅在安装 Lithium `0.15.4+mc1.21.1` 的独立服务端生效，默认关闭。可单独开启，也可与 `itemEntityPhysicsOptimization` 同时使用。

```mcfunction
/carpet hopperPickupOptimization true
```

### `itemEntityPhysicsOptimization`

开启后，同一游戏刻内经过相同区域的掉落物可以复用水流向量和方块碰撞形状，减少水道输送和物品堆积时的重复计算。周围方块发生变化时会重新计算。

每个掉落物仍独立计算位置、速度和碰撞，保留物品种类、数量、名称和消失时间。规则不额外合并掉落物，不限定坐标或最低堆积数量。

仅在安装 Lithium `0.15.4+mc1.21.1` 的独立服务端生效，默认关闭。可单独开启，也可与 `hopperPickupOptimization` 同时使用。

```mcfunction
/carpet itemEntityPhysicsOptimization true
```

## 查看规则

`/carpet` 输出底部的分类列表里有 `[AGOP]`，点击它或执行 `/carpet list agop` 可以列出本扩展的全部规则。

## 构建

使用 JDK 21，在项目根目录运行以下命令。

```powershell
.\gradlew.bat clean build
```

构建产物位于 `build/libs/carpet-agop-1.11.0+mc1.21.1.jar`。安装时选用这个文件，跳过带有 `-sources` 后缀的源码包。
