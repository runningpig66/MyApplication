package com.example.myapplication.ui

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
 * @time 3:36
 *
 * 16.【视频】derivedStateOf()-——和-remember()-有什么区别？.mp4
 *
 * 关于 derivedStateOf 与带参 remember 的底层依赖差异与流转对比说明：
 *
 * 在本示例中，当使用常规的字符串替换（如 name = "pig"）时，processedName1（使用 derivedStateOf）
 * 和 processedName2（使用带参数的 remember）在 UI 表象上均能正确触发重组并更新界面。
 * 然而，这两种方式在 Compose 底层的依赖追踪机制和性能开销上存在本质的架构差异。
 *
 * 这种差异的根源在于 Kotlin 属性委托（by 关键字）的作用域逃逸特性。
 * 对于 processedName1，name 状态的首次读取发生在 derivedStateOf 的闭包内部，
 * 因此全局快照系统记录的依赖链是 MutableState 指向 DerivedState。
 * UI 作用域被成功隔离，只有当派生结果发生实质改变时，UI 才会被标记为失效。
 *
 * 反之，对于 processedName2，name 状态在 remember 的参数列表中被直接读取，
 * 导致其执行上下文直接暴露在了当前的 Composable 函数顶层。
 * 这使得 MutableState 与 UI 作用域产生了直连依赖，一旦源状态发生任何写操作，
 * 无论最终的计算产物是否改变，都会无条件地触发当前 UI 作用域的完整重组。
 *
 * 为了验证这一架构差异，本示例通过将 name 重新赋值为大写的 "RUNNING" 来构造源状态改变但派生结果不变的极端测试场景。
 * 具体的底层快照查表流程、预检拦截机制以及重组日志的输出差异，已详细记录在下方对应变量声明的行内注释中。
 * 这一对比也为后续进一步探索这两种状态管理方案在不同复杂业务场景下的最佳组合使用奠定了理论基础。
 *
 * notes: 附录：Compose 状态读取时机解析——属性委托 (by) 与引用赋值 (=) 的底层差异.md
 */
const val TAG = "Recompose Test"

@Composable
fun Codelab5_2() {
    var name by remember { mutableStateOf("running") }

    /* processedName1 无重组日志 */
    /* 请死死盯住 name.uppercase() 里的这个 name。这是你在这个函数里第一次真正读取 name 的值。
    物理发生地：name 的 getValue() 是在 derivedStateOf 的尾随闭包 { ... } 内部被调用的。
    Compose 引擎的判断：引擎在执行这个闭包时，会敏锐地察觉到：“哦，我现在的执行上下文是在一个 DerivedState 的内部计算任务里。”
    依赖记录：因此，引擎记录的是：MutableState (name) -> DerivedState (processedName1)。
    结论：Codelab5_1 这个大函数（RecomposeScope）成功“甩锅”，它本身并没有直接读取 name，
    读操作被封装在了 DerivedState 的闭包里。所以 name 的改变，不会直接轰炸整个大函数。*/

    //val processedName1 by remember { derivedStateOf { name.uppercase() } }

    /* 场景 B：使用 processedName1 (derivedStateOf) 的流转
    查表触发：快照系统发现 DerivedState 依赖了 name，将其标记为 Dirty。
    惰性预检：重组调度器准备工作时，要求 DerivedState 重新计算。
    内部重算：DerivedState 执行 { "RUN".uppercase() }，算出新结果 "RUN"。
    【核心拦截】：DerivedState 拿新结果 "RUN" 和旧缓存 "RUN" 进行对比。
    判定与阻断：发现新旧计算结果完全相等。DerivedState 恢复 Clean 状态，直接撤销对 Codelab5_1 的失效标记。
    结论：上游状态改变了，但因为中间代理节点判断出最终产物没有变质，Codelab5_1 根本没有发生重组。*/

    //================================//

    /* processedName2 重组日志：Recompose 1 -> Recompose 2 -> Recompose 3 */
    /* 请死死盯住 remember(name) 括号里的这个 name。这也是你第一次真正读取 name 的值。
    物理发生地：name 的 getValue() 是在 remember() 函数的参数列表里被调用的。
    Compose 引擎的判断：在计算这个参数的值时，执行上下文是直接暴露在 Codelab5_1 这个大函数的顶层作用域（RecomposeScope）中的。此时没有任何派生状态闭包把它包裹起来。
    依赖记录：因此，引擎立刻记录：MutableState (name) -> RecomposeScope (Codelab5_1)。
    结论：因为你是直接在大函数的顶层把 name 扒光（解包）成了参数，大函数自己就成了 name 的“直系亲属”。
    只要 name 发生突变，大函数立刻被系统标记失效，触发重组。这就是你看到那一堆 "Recompose" 日志的根本原因。*/

    val processedName2 = remember(name) { name.uppercase() }

    /* 场景 A：使用 processedName2 (带参数的 remember) 的流转
    查表触发：快照系统发现 Codelab5_1 直接读取了 name。
    标记失效：系统直接将 Codelab5_1 的 RecomposeScope 标记为失效（Invalidate）。
    重组执行：Codelab5_1 重新执行。代码走到 remember(name)。
    参数 Diff：remember 拿出新参数 "RUN" 与旧参数 "run" 对比，发现不相等。
    闭包重算：执行 { "RUN".uppercase() }，得到结果 "RUN"。
    UI 挂载：向下执行 Text 组件，传入 "RUN"。
    结论：上游状态改变了，虽然最终显示到屏幕上的字符没变（还是 "RUN"），但 Codelab5_1 发生了一次完整的重组。*/

    Log.d(TAG, "Recompose 1")

    Scaffold { paddingValues ->
        Log.d(TAG, "Recompose 2")
        Column(
            modifier = Modifier.padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Log.d(TAG, "Recompose 3")
            Text(
                text = processedName2,
                fontSize = 24.sp,
                modifier = Modifier
                    .padding(16.dp)
                    .clickable(onClick = {
                        //name = "pig"
                        name = "RUNNING"
                    })
            )
        }
    }
}

@PhonePreviews
@Composable
fun Codelab5_2Preview() {
    MyApplicationTheme {
        Codelab5_2()
    }
}
