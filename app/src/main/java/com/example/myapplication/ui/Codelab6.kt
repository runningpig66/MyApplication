package com.example.myapplication.ui

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.utils.PhonePreviews

/**
 * @author runningpig66
 * @date 2026-05-20
 * @time 15:11
 *
 * 16.【视频】derivedStateOf()-——和-remember()-有什么区别？.mp4
 *
 * 关于结合使用带参 remember 与 derivedStateOf 处理对象引用切换及内部状态突变的底层机制分析：
 *
 * 本示例演示了在 Jetpack Compose 中处理复杂可变数据结构（如 SnapshotStateList）时的标准工程范式。
 * 该方案旨在解决数据源对象引用可能发生动态切换，同时对象内部元素也会发生高频突变的复合状态管理场景。
 * 在接口定义层面，通过将参数显式声明为 SnapshotStateList 类型，从类型系统上保证了下发对象具备快照可观察性（Snapshot Observability），
 * 严格避免了组件复用时因传入普通无状态集合而导致内部监听失效的工程隐患。
 *
 * 核心流转一：数据源内部元素突变（执行 onClick 添加元素）
 * 当触发列表元素的添加操作时，系统的状态流转由内部的派生状态（derivedStateOf）主导。
 * 在此过程中，外层的布尔状态 isListA 未发生更改，重组调度器在向下传递参数时，比对发现传入的 SnapshotStateList 内存引用与上一帧完全一致。
 * 由于参数引用未发生变化，外层作用域与子组件的顶层声明作用域在编译期的智能重组判定中被标记为安全，进而被跳过执行（重组日志 0 和 1 不打印）。
 * 然而，声明在子组件内部的 derivedStateOf 由于在闭包中对当前列表执行了 map 遍历，快照系统已建立了对该列表内部状态的读依赖。
 * 当列表元素增加时，derivedStateOf 被标记为失效，并在重组预检阶段重新执行映射计算。
 * 计算完成后，系统对新旧结果进行 Diff 校验，确认产物发生实质性变化后，调度器仅将真正读取了该派生状态的最小局部作用域
 * （即 Scaffold 的内部闭包）标记为失效并触发重组，从而完成了界面的精确刷新（重组日志 2 和 3 打印）。
 *
 * 核心流转二：数据源对象引用切换（执行 onListChange 切换列表）
 * 当触发数据源引用切换时，系统的状态流转由外向内的依赖重建主导。此时，外层状态 isListA 的突变导致顶层函数作用域失效并触发重组（重组日志 0 打印）。
 * 通过条件分支，一个全新的 SnapshotStateList 内存引用被作为参数传递给子组件。子组件接收到新的参数引用，未通过相等性校验，
 * 触发子组件顶层作用域重组（重组日志 1 打印）。在此阶段，组件内部的 remember(list) 机制发挥核心作用：
 * 它比对发现传入的 Key（即列表内存地址）已发生变更，随即宣告旧的缓存失效。系统丢弃了绑定在旧列表上的 derivedStateOf 实例，
 * 并针对新的列表引用重新执行 remember 闭包，创建并挂载了一个全新的 derivedStateOf 实例。
 * 随着底层依赖链的重新构建，重组过程继续向下传播，刷新下方的 UI 作用域（重组日志 2 和 3 打印），完成完整的数据源视图切换。
 *
 * 架构规范总结：
 * 在面对复杂的引用型状态流转时，带参 remember 与 derivedStateOf 的组合实现了严密的职责分离。
 * 带参的 remember 负责监听“对象内存引用”的宏观变化，确保在外部数据源发生替换时，能够及时销毁并重建底层的状态监听链；
 * 而 derivedStateOf 闭包则专注于监听“对象内部元素”的微观突变，负责执行高开销的派生计算，
 * 并通过结果的 Diff 校验拦截无效刷新，将重组范围严格限制在最小的 UI 作用域内。
 * 两者相互配合，既防止了因引用变更导致的旧状态残留，又避免了因内部突变导致的外层级联重组，是实现复杂声明式 UI 性能最优化的标准实践。
 */
@Composable
fun Codelab6() {
    Log.d(TAG, "Recompose Scope Test 0")
    var isListA by remember { mutableStateOf(true) }
    val listA = remember { mutableStateListOf("running", "pig") }
    val listB = remember { mutableStateListOf("tian", "yanyu") }
    val currentList = if (isListA) listA else listB

    ProcessedName(
        currentList,
        onListChange = {
            isListA = !isListA
        },
        onClick = {
            currentList.add("fight!")
        }
    )
}

@Composable
private fun ProcessedName(
    list: SnapshotStateList<String>,
    onListChange: () -> Unit,
    onClick: () -> Unit,
) {
    Log.d(TAG, "Recompose Scope Test 1")
    val processedNameList by remember(list) {
        derivedStateOf { list.map { it.uppercase() } }
    }
    Scaffold { paddingValues ->
        Log.d(TAG, "Recompose Scope Test 2")
        Column(
            modifier = Modifier.padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Log.d(TAG, "Recompose Scope Test 3")
            OutlinedButton(
                onClick = onListChange,
                modifier = Modifier.clip(RectangleShape)
            ) {
                Text(text = "ChangeList")
            }
            for (name in processedNameList) {
                Text(
                    text = name,
                    modifier = Modifier.clickable(onClick = onClick),
                    fontSize = 24.sp
                )
            }
        }
    }
}

@PhonePreviews
@Composable
fun Codelab6Preview() {
    Codelab6()
}
