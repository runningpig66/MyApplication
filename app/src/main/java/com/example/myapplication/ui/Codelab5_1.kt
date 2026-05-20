package com.example.myapplication.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.utils.PhonePreviews

/**
 * @author runningpig66
 * @date 2026-05-20
 * @time 1:33
 *
 * 16.【视频】derivedStateOf()-——和-remember()-有什么区别？.mp4
 *
 * 1. 关于 derivedStateOf 状态流转与依赖追踪的底层机制说明：
 *
 * 在首次组合阶段，Compose 底层的快照观察者（SnapshotObserver）会在全局哈希表中记录两条核心的读依赖映射。
 * 首先，当 Text 组件读取 processedName 时，系统记录下当前的 RecomposeScope 作用域依赖于该 DerivedState 对象。
 * 引擎在底层的全局哈希表中写入一条映射记录：[DerivedState (processedName) -> RecomposeScope (Codelab5_1)]。
 *
 * 其次，为了计算初始值，derivedStateOf 内部的闭包执行并读取了 name，系统随之记录下 DerivedState 对象依赖于 MutableState 对象 name。
 * 引擎在全局哈希表中追加一条记录：[MutableState (name) -> DerivedState (processedName)]。至此，自下而上的状态依赖责任链构建完毕。
 *
 * 当点击事件触发 name 的值发生突变时，MutableState 会向全局快照系统上报写操作。
 * 系统查询哈希表发现 DerivedState 依赖了 name，便将 DerivedState 内部的缓存状态标记为脏数据（Dirty）。
 * 系统继续查表发现 RecomposeScope 依赖了该 DerivedState，但此时调度器并不会立刻使 UI 发生重组，
 * 而是将该 RecomposeScope 推入待检查队列（Pending Recomposition Check Queue），进入惰性预检阶段。
 *
 * 当重组调度器（Recomposer）准备处理队列时，会强制要求被标记为脏的 DerivedState 重新执行内部闭包。
 * DerivedState 获取 name 的新值完成计算后，会将新结果与旧缓存进行 Diff 对比。
 * 如果新旧结果完全相同，DerivedState 会直接将自身恢复为 Clean 状态，并强行拦截此次重组请求，从而避免无效的 UI 刷新。
 * 如果结果不同，DerivedState 确认状态变更并更新缓存，调度器此时才正式将 RecomposeScope 标记为失效（Invalidate），放行重组流程。
 *
 * 在真正的重组执行阶段，代码跨过无参的 remember 闭包，直接获取已存在的 DerivedState 实例引用。
 * 当 UI 组件再次调用 processedName 获取值时，由于在预检阶段新值已经计算完毕并存入缓存，
 * DerivedState 直接将最新的干净缓存值返回，极其轻量地完成了界面的状态更新。
 *
 * 2. 关于 derivedStateOf 派生状态强制使用 val 关键字的架构设计说明：
 *
 * 从语法表现层面来看，派生状态只能使用 val 是因为 Compose 框架在底层仅为其提供了读权限的 getValue 属性委托扩展函数，
 * 而刻意未提供用于写入的 setValue 扩展函数。这并非功能遗漏，而是为了在编译层面上严格捍卫响应式编程中
 * 单一数据源（Single Source of Truth）与单向数据流（Unidirectional Data Flow）的核心架构法则。
 *
 * 派生状态在整个状态机的依赖图谱中，物理定位是一个纯粹的下游计算节点。它的核心职责是被动接收上游状态的流转波动，
 * 并自动进行闭包加工。如果系统允许使用 var 声明并支持开发者在业务代码中手动对其重新赋值，整个依赖链路将会面临致命的逻辑悖论：
 * 当上游的原始依赖状态再次发生突变时，该派生状态究竟是应该保留开发者刚刚手动赋予的硬编码值，还是应该重新执行计算闭包去覆盖现有值。
 * 这种状态归属权的冲突会彻底摧毁界面的可预测性，导致无法溯源的脏数据。
 *
 * 因此，源码设计通过接口类型的隔离，强制剥夺了派生状态的写权限，确保其变更完全且只能依附于上游数据源的驱动。
 * 在实际工程开发中，如果一个状态需要被直接写入和修改，说明它在业务域中扮演的是独立数据源的角色，必须使用常规的突变状态来声明。
 * 使用 derivedStateOf 建立派生状态则是一种架构契约，显式声明该变量仅仅是其他状态的计算投影。
 */
@Composable
fun Codelab5_1() {
    var name by remember { mutableStateOf("running") }
    val processedName by remember { derivedStateOf { name.uppercase() } }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = processedName,
                fontSize = 24.sp,
                modifier = Modifier
                    .padding(16.dp)
                    .clickable(onClick = {
                        name = "pig"
                    })
            )
        }
    }
}

@PhonePreviews
@Composable
fun Codelab5_1Preview() {
    MyApplicationTheme {
        Codelab5_1()
    }
}
