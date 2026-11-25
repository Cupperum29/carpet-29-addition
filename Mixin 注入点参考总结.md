# Mixin 注入点参考总结

> 基于 SpongePowered Mixin Wiki 的 [Injection Point Reference](https://github.com/SpongePowered/Mixin/wiki/Injection-Point-Reference) 整理。
>
> 术语说明：`method` 译为“方法”，`instruction` 译为“指令”。

Mixin 的 `@At` 注入点通过 `value` 属性指定，用于精确控制代码插入到目标方法的哪个字节码位置。官方提供了以下 **9 种**注入点。

---

## 1. HEAD
- **全名**：`MethodHead`
- **选项/参数**：无
- **描述**：始终返回指令列表中的**第一条指令**。在方法内选择时，就是该方法的第一条指令；在 `@Slice` 范围内选择时，就是切片的第一条指令。
- **关键点**：**保证只选中 1 条指令**。

---

## 2. RETURN
- **全名**：`BeforeReturn`
- **选项**：`ordinal`（要选择的 RETURN 指令的序号，从 0 开始索引）
- **描述**：选中目标指令列表中所有的 `RETURN` 操作码。如果不指定 `ordinal`，则**所有** `RETURN` 指令都会被选中。
- **关键点**：
  - 如果指定了 `ordinal`，可能一条指令也匹配不到（0 或 1 条）。
  - 如果在 `@Slice` 中使用且未指定 `ordinal`，可能匹配到多条或零条。
  - 与可取消的非 void 注入结合使用时，可通过 `CallbackInfoReturnable.getReturnType()` 获取返回类型。

---

## 3. TAIL
- **全名**：`BeforeFinalReturn`
- **选项/参数**：无
- **描述**：返回目标方法中**最后一个** `RETURN` 操作码。
- **关键点**：最后一个 `RETURN` 操作码**不一定**对应 Java 源码中方法的“底部”，因为条件表达式可能导致字节码顺序与源码顺序差异很大。

---

## 4. INVOKE
- **全名**：`BeforeInvoke`
- **选项**：
  - `target`：要定位的方法调用，需为完整限定名。
  - `ordinal`：匹配调用的序号，省略则选中所有。
- **参数**：`log`（布尔值，在控制台生成详细输出，便于调试）。
- **描述**：在目标指令列表中搜索 `invoke` 指令，返回符合 `target` 条件的指令。
- **关键点**：`ordinal` 是在 **`target` 匹配的结果集内部**进行选择，`target` 总是先于 `ordinal` 应用。

---

## 5. INVOKE_STRING
- **全名**：`BeforeStringInvoke`
- **选项**：`target`、`ordinal`
- **参数**：`ldc`（要匹配的字符串常量）、`log`
- **描述**：`INVOKE` 的特化版本，**仅匹配**接受**单个 String 参数**并**返回 void** 的方法，且该字符串必须是**字面量**。主要用于匹配 `Profiler::startSection` 等方法的特定调用。
- **关键点**：
  - 只能用于匹配参数为 String 字面量的方法调用。
  - `target` 与 `ordinal` 的应用顺序同 `INVOKE`。

---

## 6. INVOKE_ASSIGN
- **全名**：`AfterInvoke`
- **选项**：`target`（必须具有**非 void 返回类型**）、`ordinal`
- **参数**：`log`
- **描述**：类似 `INVOKE`，但**要求目标方法有返回值**。返回的是**调用指令之后**的那条指令；如果调用后紧跟着 `STORE` 指令（例如结果存入局部变量），则返回 `STORE` 指令**之后**的那条指令。
- **关键点**：选择候选指令的方式与 `BeforeInvoke` 完全相同，注意事项也一致。

---

## 7. FIELD
- **全名**：`BeforeFieldAccess`
- **选项**：
  - `target`：要定位的字段访问。
  - `opcode`：要搜索的指令操作码，必须是 `GETSTATIC`、`PUTSTATIC`、`GETFIELD` 或 `PUTFIELD` 之一，省略则匹配所有字段访问。
  - `ordinal`：匹配序号。
- **参数**：`log`
- **描述**：在目标指令列表中搜索字段访问指令（含静态变体），返回符合 `target` 条件的指令。
- **关键点**：`ordinal` 在 `target` 匹配的结果集内部选择，`target` 先于 `ordinal` 应用。

---

## 8. NEW
- **全名**：`BeforeNew`
- **选项**：
  - `target`：要重映射的构造器描述符，可仅含类名或类名+构造器签名。
  - `ordinal`：匹配序号。
- **参数**：`class`（向后兼容的替代参数，与 `target` 功能相同，二者选一）。
- **描述**：搜索 `NEW` 指令。如果 `target` 包含方法签名（返回类型必须为 `void (V)`），则仅返回后面跟着签名匹配的 `INVOKESPECIAL()` 的 `NEW` 指令。
- **关键点**：
  - 返回的始终是 `NEW` 指令本身，**不是** `INVOKESPECIAL`。
  - `ordinal` 同样是在其他参数筛选后的结果集上**最后**应用。

---

## 9. CONSTANT
- **全名**：`BeforeConstant`
- **选项**：`ordinal`
- **参数**：
  - `nullValue`：匹配 `null` 字面量。
  - `intValue` / `floatValue` / `longValue` / `doubleValue`：匹配对应类型的字面量。
  - `stringValue`：匹配 String 字面量。
  - `class`：匹配 Class 字面量。
  - `log`：调试输出。
  - `expandZeroConditions`：详见下文。
- **描述**：搜索目标指令列表中的**字面量（常量）**，返回匹配的指令。
- **关键点**：所有判别参数**互斥**，只能指定**一个**，指定多个会抛出异常。

### 关于 `expandZeroConditions`
Java 编译器会将涉及零的条件表达式（如 `if (x >= 0)`）编译为显式的特殊指令（如 `isGreaterThanOrEqualToZero`）。启用此参数可以将这些特殊指令“展开”回原始的比较形式，从而像匹配普通常量一样匹配条件中的 `0`。

- 指定某种表达式类型会**隐式包含其逆表达式**。
- 启用后，`intValue = 0` 会被隐含，无需显式指定；但若显式指定，则同时也会匹配方法体中显式的 `0` 常量。

---

## 💡 通用规则

除了各注入点自身的特性外，所有注入点都遵循一条统一的**应用顺序**：

1. 先根据 `target`（或其他判别参数）筛选出候选指令集。
2. 再在**该结果集内部**应用 `ordinal` 进行二次选择。

`ordinal` **总是最后**应用。