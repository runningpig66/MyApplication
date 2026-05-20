## 附录：Compose 状态读取时机解析——属性委托 (by) 与引用赋值 (=) 的底层差异

在 Jetpack Compose 的快照系统（Snapshot System）中，状态的“读取动作发生位置”直接决定了重组作用域（RecomposeScope）的绑定对象。由于 Kotlin 语法糖的掩盖，使用属性委托（`by`）声明的基础状态与使用普通赋值（`=`）声明的复杂集合状态，在作为参数传递时，其底层的物理读取时机存在本质区别。

以下结合具体代码场景进行底层逻辑拆解。

### 场景一：使用属性委托 (by) 声明的基础状态

**代码示例（参考 Codelab 5-2）：**

```kotlin
// 声明阶段：使用 by 关键字
var name by remember { mutableStateOf("running") }

// 调用阶段：将 name 作为参数传入 remember
val processedName2 = remember(name) { name.uppercase() }
```

**底层逻辑剖析：**在 Kotlin 编译器层面，`by` 关键字是一个虚拟属性代理。当在代码中直接写下 `name` 并将其作为参数传递给 `remember(name)` 时，系统并不是传递一个状态对象的引用，而是**隐式且立即调用了底层状态的 `getValue()` 方法**。

将语法糖还原为底层 JVM 代码，等价于：

```kotlin
// 声明底层 State 对象
val name_delegate = remember { mutableStateOf("running") }

// 准备参数时，强行触发了 getValue() 读取操作
val processedName2 = remember( name_delegate.getValue() ) { 
    name_delegate.getValue().uppercase() 
}
```

**流转结论：**因为 `name` 的 `getValue()` 调用物理发生地是在 `remember()` 函数的参数列表（圆括号）中，而该参数的计算执行上下文直接暴露在外层的 Composable 函数顶层作用域中。因此，全局快照系统会在此刻记录下读依赖：`[MutableState (name) -> 外层 RecomposeScope]`。

---

### 场景二：使用引用赋值 (=) 声明的复杂集合状态

**代码示例（参考 Codelab 5-3）：**

```kotlin
// 声明阶段：使用 = 直接保存 SnapshotStateList 的引用
val names = remember { mutableStateListOf("running", "pig") }

// 调用阶段：将 names 作为参数传入 remember
val processedName1 = remember(names) { names.map { it.uppercase() } }
```

**底层逻辑剖析：**此处使用的是 `=` 赋值操作符，`names` 变量持有的直接是一个 `SnapshotStateList` 的内存引用地址（例如 `0x1234`）。
当调用 `remember(names)` 时，在参数准备阶段，仅仅是将这个内存地址作为参数传递进了圆括号中。**传递内存引用的过程，并不会触发对该 List 内部元素的任何访问或读取。** 因此，在执行圆括号内的代码时，快照系统不会记录任何读依赖。

真正的“状态读取”动作，被延后到了 `remember` 的尾随闭包 `{ names.map { ... } }` 内部。只有当 `map` 函数开始实际遍历该列表、触发内部数据的迭代器时，读依赖才会被正式确立并记录。

---

### 核心总结

在进行 Compose 状态依赖分析与性能调优时，需严格区分以下两种参数传递场景：

1. **基本类型状态（`by` 委托）**：如 `String`、`Int` 等。只要其变量名暴露在代码上下文中（无论是作为参数传递还是参与逻辑运算），该瞬间即等同于调用了 `getValue()`，读动作在此刻立即发生并绑定作用域。
2. **复杂集合状态（`=` 赋值引用）**：如 `SnapshotStateList`、`SnapshotStateMap` 等。将其作为参数进行传递仅仅是引用内存地址的流转，**绝对不会**触发状态读取。只有调用如 `.map`、`.filter`、`[0]`、`.size` 等实质性触碰其内部数据的 API 时，读动作才会发生，依赖关系才会被记录。
