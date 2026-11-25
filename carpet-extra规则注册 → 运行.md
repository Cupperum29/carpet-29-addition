下面是这个模组"规则注册 → 运行"的完整流程解析。

## 一、整体链路总览

```
fabric.mod.json (entrypoint: main)
        ↓
CarpetExtraServer.onInitialize()            ← Fabric 加载时
        ↓  CarpetServer.manageExtension(...)
Carpet 把本模组登记为一个 CarpetExtension
        ↓
CarpetExtraServer.onGameStarted()           ← 服务器世界启动后
        ↓  CarpetServer.settingsManager.parseSettingsClass(CarpetExtraSettings.class)
反射扫描 @Rule 注解的静态字段 → 生成 CarpetRule → 注册到 /carpet 命令 + 读取存档配置
        ↓
玩家 /carpet <rule> <value> → 反射写回静态字段
        ↓
Mixin 注入的原版方法在运行时读取该静态字段 → 行为生效
```

## 二、注册阶段（三步）

### 1. Fabric 入口 → 挂到 Carpet 上

[fabric.mod.json](file:///D:/work/carpet-extra-master/src/main/resources/fabric.mod.json) 里声明了 `"main": ["carpetextra.CarpetExtraServer"]`，所以 Fabric 会调用它的 `onInitialize()`：

```java
public void onInitialize() { CarpetExtraServer.loadExtension(); }
public static void loadExtension() { CarpetServer.manageExtension(new CarpetExtraServer()); }
```

见 [CarpetExtraServer.java:23-26](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/CarpetExtraServer.java#L23-L26)。这里只是**登记扩展**，此时规则还没被扫描——`CarpetExtraSettings` 里的字段还是 Java 默认值。

### 2. onGameStarted → 真正的规则注册

[CarpetExtraServer.onGameStarted()](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/CarpetExtraServer.java#L33-L39)：

```java
CarpetServer.settingsManager.parseSettingsClass(CarpetExtraSettings.class);
CustomSpawnLists.addExtraSpawnRules();
DispenserEvent.init();
```

`parseSettingsClass` 是 Carpet 提供的核心 API：它用反射遍历 `CarpetExtraSettings` 的所有 `public static` 字段，找出带 `@Rule` 注解的，逐个包装成 `CarpetRule` 对象注册进 `SettingsManager`。这一步同时完成：

- **注册到 `/carpet` 命令**（命令自动生成 `<rule> <value>` 的补全与校验）
- **读取世界存档里的 `carpet.conf`**，把上次保存的值通过反射写回字段
- **绑定 validator**（值不合法则拒绝修改）

### 3. 字段本身就是"规则声明"

[CarpetExtraSettings.java](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/CarpetExtraSettings.java) 里每条规则就是一个静态字段 + 注解：

```java
@Rule(categories = {EXTRA, FEATURE})
public static boolean pistonRedirectsRedstone = false;
```

注解里的三要素决定了规则在命令里的表现：
- `categories`：分类（`EXTRA` 常量定义为 `"extras"`，对应语言文件里的 `carpet.category.extras`）
- `options` + `strict = false`：给出建议值但仍允许任意值
- `validators`：自定义校验器，例如 [validatorScaffoldingDistance](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/CarpetExtraSettings.java#L22-L32) 的 `validate` 返回 `null` 表示"拒绝"，返回新值表示"接受"

翻译名来自 [zh_cn.json](file:///D:/work/carpet-extra-master/src/main/resources/assets/carpet-extra/lang/zh_cn.json) 的 `carpet.rule.<ruleName>.name/.desc`，由 [canHasTranslations](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/CarpetExtraServer.java#L48-L52) 交给 Carpet 显示。

## 三、运行阶段（规则如何"生效"）

关键点：**Mixin 只改字节码，不缓存规则值；规则值始终从静态字段实时读取**。所以 `/carpet` 改完立刻生效，无需重启。

有三种消费方式：

**① Mixin 注入 + 实时读字段（最主要）**

以 [RedstoneWireBlockMixin_pistonRedirectsRedstone.java](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/mixins/RedstoneWireBlockMixin_pistonRedirectsRedstone.java#L18-L28) 为例，在 `connectsTo` 的 HEAD 处拦截：

```java
if (CarpetExtraSettings.pistonRedirectsRedstone) {
    if (state.getBlock() instanceof PistonBlock) {
        cir.setReturnValue(...);   // 取消原版逻辑并返回自定义结果
    }
}
```

同类模式还有：
- [ScaffoldingBlock_scaffoldingDistanceMixin](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/mixins/ScaffoldingBlock_scaffoldingDistanceMixin.java) — 用 `@ModifyConstant` 把硬编码的 `7` 替换成 `CarpetExtraSettings.scaffoldingDistance`
- [SpongeBlockMixin](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/mixins/SpongeBlockMixin.java) — 把 `65`/`6` 换成 `maxSpongeSuck + 1`、`maxSpongeRange - 1`
- [SugarCaneBlock_syncMixin](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/mixins/SugarCaneBlock_syncMixin.java) — 用 `| Block.NOTIFY_LISTENERS` 实现 `blockStateSyncing`
- [PlayerEntityMixin](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/mixins/PlayerEntityMixin.java#L18-L22) — 直接 `@Override` 原版方法，用 `disablePlayerCollision` 短路返回值

所有 mixin 类都在 [carpet-extra.mixins.json](file:///D:/work/carpet-extra-master/src/main/resources/carpet-extra.mixins.json) 的 `mixins` 数组里登记，由 Mixin 在目标类加载时织入——这个时机早于 `onGameStarted`，但因为注入体里只做"读字段"，所以顺序无碍。

**② 事件/回调里的条件判断（Dispenser 子系统）**

这是本模组最复杂的一块，值得单独说明：

1. [DispenserBlock_GetCustomBehaviorMixin](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/mixins/DispenserBlock_GetCustomBehaviorMixin.java) 在 `dispense()` 调用 `getBehaviorForItem` 前 `@Inject` + `cancellable`；
2. 它调用 [getCustomDispenserBehavior](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/dispenser/CarpetExtraDispenserBehaviors.java#L88-L255)，这个方法按顺序判断"物品 + 前方方块/实体"是否匹配某条规则，匹配则返回对应 `DispenserBehavior` 实例；
3. 返回 `null` 则 `ci.cancel()` 不执行，落回原版行为；
4. 执行完后触发 [DispenserEvent.call](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/dispenser/DispenserEvent.java#L18-L26)，向 Scarpet 广播 `extra_dispenser_action` 事件。

注意这里规则判断是**每次发射时实时判断**，因此可以做到"只改变特定场景的行为"，而不是全局替换。

**③ 数据驱动的注册（启动时一次性）**

[CustomSpawnLists.addExtraSpawnRules()](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/helpers/CustomSpawnLists.java#L12-L19) 调用 Carpet 的 `SpawnOverrides.addOverride(() -> CarpetExtraSettings.straySpawningInIgloos, ...)`。注意第一个参数是 **`Supplier`**，不是布尔值——这样 Carpet 在需要生成判定时才去读字段，规则依旧是动态的。

**命令规则的例子**：[PingCommand](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/commands/PingCommand.java#L13-L24) 用 `requires(source -> CarpetExtraSettings.commandPing && source.isExecutedByPlayer())` 把 `commandPing` 做成命令可见性的开关；命令本身在 [registerCommands](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/CarpetExtraServer.java#L42-L46) 里注册。

## 四、持久化

`SettingsManager` 负责把非默认值写入世界存档的 `carpet.conf`（键为 `carpet-extra` 扩展的命名空间），下次服务器启动 `parseSettingsClass` 时读回并反射赋值。所以**字段初始值 = 默认值**，这点很重要——写 `= false` / `= 7` 时必须和文档默认值一致。

## 五、要新增一条规则的最小改动清单

以"加一个 `boolean myRule` 开关"为例：

1. 在 [CarpetExtraSettings.java](file:///D:/work/carpet-extra-master/src/main/java/carpetextra/CarpetExtraSettings.java) 加字段：

```java
@Rule(categories = {EXTRA, FEATURE})
public static boolean myRule = false;
```

2. 在目标原版类上写 Mixin（`@Inject` / `@ModifyConstant` / `@Redirect`），注入体里读 `CarpetExtraSettings.myRule`；
3. 把新 mixin 类名加进 [carpet-extra.mixins.json](file:///D:/work/carpet-extra-master/src/main/resources/carpet-extra.mixins.json) 的 `mixins` 数组；
4. 在 [zh_cn.json](file:///D:/work/carpet-extra-master/src/main/resources/assets/carpet-extra/lang/zh_cn.json)（以及 `en_us.json`、`zh_tw.json`）补 `carpet.rule.myRule.name` 和 `.desc`。

不需要写任何"注册代码"——Carpet 的 `parseSettingsClass` 会自动发现字段。

## 小结

这个模组的架构精髓在于：**用"注解静态字段"充当唯一的规则定义源，注册交给 Carpet 反射完成，执行则交给 Mixin 在运行时实时读取字段**。三者解耦，所以新增规则的成本极低，而规则切换天然是热生效的。唯一需要小心的是 Mixin 里不要做字段缓存（比如在 `static final` 里存一份规则值），否则 `/carpet` 修改就不会立即生效了——这也是为什么 `SpawnOverrides` 那边特意用 `Supplier` 而不是直接传布尔值。